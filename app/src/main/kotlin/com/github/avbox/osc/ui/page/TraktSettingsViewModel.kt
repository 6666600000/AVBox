package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.api.awaitDeviceAuthorization
import com.github.avbox.osc.data.settings.TraktSettingsStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class TraktSettingsViewModel : ViewModel() {

    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<TraktSettingsUiState> = _state.asStateFlow()

    private var connectJob: Job? = null

    init {
        viewModelScope.launch {
            TraktSettingsStore.state.collect { _state.value = snapshot(keepTransient = true) }
        }
    }

    private fun snapshot(keepTransient: Boolean = false): TraktSettingsUiState {
        val current = TraktSettingsStore.current
        val previous = if (keepTransient) _state.value else TraktSettingsUiState()
        return TraktSettingsUiState(
            clientId = current.clientId,
            clientSecret = current.clientSecret,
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
            userCode = previous.userCode,
            verificationUrl = previous.verificationUrl,
            connecting = previous.connecting,
            syncing = previous.syncing,
            error = previous.error,
        )
    }

    val actions = TraktSettingsActions(
        setClientId = { TraktSettingsStore.setClientId(it) },
        setClientSecret = { TraktSettingsStore.setClientSecret(it) },
        connect = ::connect,
        cancelConnect = ::cancelConnect,
        disconnect = ::disconnect,
        syncNow = ::syncNow,
        setSyncWatchlist = { TraktSettingsStore.setSyncWatchlist(it) },
        setShowSchedule = { TraktSettingsStore.setShowSchedule(it) },
        setMarkWatched = { TraktSettingsStore.setMarkWatched(it) },
        setRemoveOnUnfollow = { TraktSettingsStore.setRemoveOnUnfollow(it) },
    )

    private fun connect() {
        if (connectJob?.isActive == true) return
        _state.value = _state.value.copy(connecting = true, error = TraktConnectError.None)
        connectJob = viewModelScope.launch {
            val code = TraktApi.requestDeviceCode()
            if (code == null) {
                _state.value = _state.value.copy(
                    connecting = false,
                    error = TraktConnectError.Failed,
                )
                return@launch
            }
            _state.value = _state.value.copy(
                connecting = false,
                userCode = code.userCode,
                verificationUrl = code.verificationUrl,
            )
            when (TraktApi.awaitDeviceAuthorization(code)) {
                is TraktApi.PollResult.Connected -> {
                    _state.value = snapshot()
                    syncNow()
                }
                is TraktApi.PollResult.Expired ->
                    _state.value = _state.value.copy(
                        userCode = "",
                        verificationUrl = "",
                        error = TraktConnectError.Expired,
                    )
                is TraktApi.PollResult.Denied ->
                    _state.value = _state.value.copy(
                        userCode = "",
                        verificationUrl = "",
                        error = TraktConnectError.Denied,
                    )
                else ->
                    _state.value = _state.value.copy(
                        userCode = "",
                        verificationUrl = "",
                        error = TraktConnectError.Failed,
                    )
            }
        }
    }

    private fun cancelConnect() {
        connectJob?.cancel()
        connectJob = null
        _state.value = _state.value.copy(connecting = false, userCode = "", verificationUrl = "")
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
