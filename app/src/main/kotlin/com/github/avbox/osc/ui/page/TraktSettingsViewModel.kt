package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.data.settings.TraktSettingsStore
import com.github.avbox.osc.ui.platform.PlatformNavigator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class TraktSettingsViewModel : ViewModel() {

    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<TraktSettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            TraktSettingsStore.state.collect { current ->
                // 深链回调换 token 成功后 connected 翻真，自动退出等待并同步一次。
                val wasWaiting = _state.value.waitingAuth
                _state.value = snapshot(keepTransient = !current.connected)
                if (wasWaiting && current.connected) syncNow()
            }
        }
    }

    private fun snapshot(keepTransient: Boolean = false): TraktSettingsUiState {
        val current = TraktSettingsStore.current
        val previous = if (keepTransient) _state.value else TraktSettingsUiState()
        return TraktSettingsUiState(
            configured = TraktApi.configured,
            connected = current.connected,
            username = current.username,
            lastSyncText = if (current.lastSyncAt > 0L) {
                SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(current.lastSyncAt))
            } else {
                ""
            },
            syncWatchlist = current.syncWatchlist,
            showSchedule = current.showSchedule,
            markWatched = current.markWatched,
            removeOnUnfollow = current.removeOnUnfollow,
            waitingAuth = previous.waitingAuth,
            syncing = previous.syncing,
            error = previous.error,
        )
    }

    val actions = TraktSettingsActions(
        connect = ::connect,
        cancelConnect = ::cancelConnect,
        disconnect = ::disconnect,
        syncNow = ::syncNow,
        setSyncWatchlist = { TraktSettingsStore.setSyncWatchlist(it) },
        setShowSchedule = { TraktSettingsStore.setShowSchedule(it) },
        setMarkWatched = { TraktSettingsStore.setMarkWatched(it) },
        setRemoveOnUnfollow = { TraktSettingsStore.setRemoveOnUnfollow(it) },
    )

    /** PKCE 一键连接：生成授权 URL 打开浏览器，回调由 TraktCallbackActivity 换 token。 */
    private fun connect() {
        val url = TraktApi.buildAuthorizeUrl()
        if (url == null || !PlatformNavigator.openUrl(url)) {
            TraktApi.cancelAuthorization()
            _state.value = _state.value.copy(waitingAuth = false, error = TraktConnectError.Failed)
            return
        }
        _state.value = _state.value.copy(waitingAuth = true, error = TraktConnectError.None)
    }

    private fun cancelConnect() {
        TraktApi.cancelAuthorization()
        _state.value = _state.value.copy(waitingAuth = false)
    }

    private fun disconnect() {
        cancelConnect()
        viewModelScope.launch {
            TraktApi.disconnect()
            _state.value = snapshot()
        }
    }

    private fun syncNow() {
        if (_state.value.syncing) return
        _state.value = _state.value.copy(syncing = true, error = TraktConnectError.None)
        viewModelScope.launch {
            TraktApi.fetchUsername()
            TraktApi.nextEpisodes(force = true)
            _state.value = snapshot()
        }
    }
}
