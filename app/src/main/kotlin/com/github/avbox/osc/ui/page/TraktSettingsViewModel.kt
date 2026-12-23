package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.settings.TraktSettingsStore
import com.github.avbox.osc.ui.platform.PlatformNavigator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal class TraktSettingsViewModel : ViewModel() {

    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<TraktSettingsUiState> = _state.asStateFlow()

    private var connectJob: Job? = null
    private var countdownJob: Job? = null

    init {
        viewModelScope.launch {
            TraktSettingsStore.state.collect { _state.value = snapshot(keepTransient = true) }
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
            userCode = previous.userCode,
            verificationUrl = previous.verificationUrl,
            remainingSeconds = previous.remainingSeconds,
            connecting = previous.connecting,
            syncing = previous.syncing,
            syncMatched = previous.syncMatched,
            syncUnmatched = previous.syncUnmatched,
            error = previous.error,
        )
    }

    val actions = TraktSettingsActions(
        connect = ::connect,
        cancelConnect = ::cancelConnect,
        openVerificationUrl = ::openVerificationUrl,
        disconnect = ::disconnect,
        syncNow = ::syncNow,
        setSyncWatchlist = { TraktSettingsStore.setSyncWatchlist(it) },
        setShowSchedule = { TraktSettingsStore.setShowSchedule(it) },
        setMarkWatched = { TraktSettingsStore.setMarkWatched(it) },
        setRemoveOnUnfollow = { TraktSettingsStore.setRemoveOnUnfollow(it) },
    )

    /** 设备码连接：取码后抽屉大字展示，后台按 interval 轮询至授权/过期/拒绝。 */
    private fun connect() {
        if (connectJob?.isActive == true || !TraktApi.configured) return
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
                remainingSeconds = code.expiresInSeconds,
            )
            startCountdown(code.expiresInSeconds)
            val deadline = System.currentTimeMillis() + code.expiresInSeconds * 1000L
            var result: TraktApi.PollResult = TraktApi.PollResult.Expired
            while (System.currentTimeMillis() < deadline) {
                delay(code.intervalSeconds.coerceAtLeast(1L) * 1000L)
                result = TraktApi.pollDeviceToken(code.deviceCode)
                if (result !is TraktApi.PollResult.Pending) break
            }
            countdownJob?.cancel()
            when (result) {
                is TraktApi.PollResult.Connected -> {
                    _state.value = snapshot()
                    syncNow()
                }
                is TraktApi.PollResult.Expired -> clearCode(TraktConnectError.Expired)
                is TraktApi.PollResult.Denied -> clearCode(TraktConnectError.Denied)
                else -> clearCode(TraktConnectError.Failed)
            }
        }
    }

    private fun startCountdown(expiresInSeconds: Long) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = expiresInSeconds
            while (remaining > 0L) {
                delay(1000L)
                remaining -= 1L
                if (_state.value.userCode.isNotEmpty()) {
                    _state.value = _state.value.copy(remainingSeconds = remaining)
                }
            }
        }
    }

    private fun clearCode(error: TraktConnectError) {
        _state.value = _state.value.copy(
            userCode = "",
            verificationUrl = "",
            remainingSeconds = 0L,
            error = error,
        )
    }

    private fun openVerificationUrl() {
        val url = _state.value.verificationUrl
        if (url.isNotEmpty()) PlatformNavigator.openUrl(url)
    }

    private fun cancelConnect() {
        connectJob?.cancel()
        connectJob = null
        countdownJob?.cancel()
        countdownJob = null
        _state.value = _state.value.copy(
            connecting = false,
            userCode = "",
            verificationUrl = "",
            remainingSeconds = 0L,
        )
    }

    private fun disconnect() {
        cancelConnect()
        viewModelScope.launch {
            TraktApi.disconnect()
            _state.value = snapshot()
        }
    }

    /**
     * 立即同步 = 存量全量回填 + 拉排期：遍历全部本地追更匹配 Trakt、
     * 存 traktId、加入 Watchlist，再拉个人日历。连接成功后自动走同一路径，
     * 解决连接前已追更的剧从未推 Watchlist、无排期的问题。
     * 年份/英文名取观看历史快照（追更表未存），无历史时仅中文名匹配。
     */
    private fun syncNow() {
        if (_state.value.syncing) return
        _state.value = _state.value.copy(syncing = true, error = TraktConnectError.None)
        viewModelScope.launch {
            TraktApi.fetchUsername()
            val follows = AppGraph.followRepository.observeAll().first()
            val refs = follows.map { follow ->
                val history = AppGraph.historyRepository.getVodInfo(
                    follow.sourceKey.orEmpty(), follow.vodId.orEmpty(),
                )
                TraktApi.FollowRef(
                    sourceKey = follow.sourceKey,
                    vodId = follow.vodId,
                    title = follow.name.orEmpty(),
                    altTitle = history?.en.orEmpty(),
                    year = history?.year ?: 0,
                )
            }
            val result = TraktApi.backfillFollows(refs)
            TraktApi.nextEpisodes(force = true)
            _state.value = snapshot().copy(
                syncMatched = result.matched,
                syncUnmatched = result.unmatched,
            )
        }
    }
}
