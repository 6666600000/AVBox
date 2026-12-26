package com.github.avbox.osc.ui.player

import android.os.Looper
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.R
import com.github.avbox.osc.player.danmu.DanmuLoadController
import com.github.avbox.osc.player.state.DanmuSearchSheetState
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.AppMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

data class PlayerTipState(
    val msg: String = "",
    val loading: Boolean = false,
    val err: Boolean = false,
)

internal class PlayContainerOverlays(private val host: PlayContainer) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // 预加载就绪提示是否在显示（Snackbar 无 Toast 句柄，
    // 取消走 AppMessage.cancelCurrent，只在确为本提示时调用，
    // 避免误取消队列里其他消息）。
    private var preloadReadyShowing = false

    fun onTipStateChanged(tip: PlayerTipState) {
        if (host.handler == null) return
        val showing = tip.loading || tip.err
        host.handler?.post {
            if (host.playerController != null) {
                host.playerController.getUiState().applyTip(tip.msg, tip.loading, tip.err)
            }
            if (host.danmuLoadController != null) host.danmuLoadController?.setOverlayHidden(showing)
        }
    }

    fun initDanmu() {
        host.danmuLoadController = DanmuLoadController(host.playerController)
    }

    fun setDanmuViewSettings(reload: Boolean) {
        val controller = host.danmuLoadController ?: return
        controller.applySettings(reload)
    }

    fun applyDanmuSettings(reload: Boolean) {
        setDanmuViewSettings(reload)
    }

    fun checkDanmu(danmu: String?) {
        checkDanmu(danmu, null)
    }

    fun checkDanmu(danmu: String?, callback: DanmuLoadController.LoadCallback?) {
        host.scheduler.onDanmuChecked(danmu)
        val controller = host.danmuLoadController ?: return
        val vod = host.scheduler.vod()
        val series = if (vod == null) null else host.scheduler.currentSeries(vod.playFlag, vod.playIndex)
        controller.check(danmu, vod?.name ?: "", series?.name ?: "", callback)
    }

    fun resetDanmuState() {
        host.danmuLoadController?.reset()
    }

    fun reloadDanmuForPlayback() {
        host.danmuLoadController?.reloadForPlayback()
    }

    fun openDanmuSearchSheet() {
        if (!host.isAttached()) return
        val vod = host.scheduler.vod()
        val series = if (vod == null) null else host.scheduler.currentSeries(vod.playFlag, vod.playIndex)
        val uiState = host.playerController.getUiState()
        uiState.openDanmuSearchSheet(DanmuSearchSheetState(
            series?.name ?: "",
            host.scheduler.vod()?.name ?: "",
        ) { danmu ->
            if (host.isAttached()) {
                checkDanmu(danmu)
            }
        })
    }

    fun setTip(msg: String, loading: Boolean, err: Boolean) {
        if (!host.isAttached()) return
        onTipStateChanged(PlayerTipState(msg, loading, err))
    }

    fun hideTip() {
        onTipStateChanged(PlayerTipState())
    }

    fun hideTipOnUiThread() {
        if (!host.isAttached()) return
        onTipStateChanged(PlayerTipState())
    }

    fun showPreloadReady() {
        val activity = host.attachedActivity
        if (activity == null || !host.isAttached()) return
        // 旧 Toast 版 1s 后重 show 续时；Snackbar Short 时长
        // 已足够，只发一次，hidePreloadReady 时取消。
        cancelPreloadToast()
        preloadReadyShowing = true
        PlatformToast.show(activity.getString(R.string.player_next_episode_ready))
    }

    fun hidePreloadReady() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cancelPreloadToast()
        } else {
            host.attachedActivity?.runOnUiThread {
                cancelPreloadToast()
            }
        }
    }

    fun cancelPreloadToast() {
        if (preloadReadyShowing) {
            preloadReadyShowing = false
            AppMessage.cancelCurrent()
        }
    }

    fun errorWithRetry(err: String, finish: Boolean, playbackError: Boolean = false) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            host.handler?.post { errorWithRetry(err, finish, playbackError) }
            return
        }
        if (host.scheduler.isPlaybackStarted()) {
            host.scheduler.cancelPlayTimeout()
            hideTipOnUiThread()
            if (host.scheduler.retryAfterStartedError()) return
            scope.launch {
                if (host.scheduler.autoRetry()) return@launch
                host.scheduler.stopMusicSessionForFailedPlayback()
                if (!host.isAttached()) return@launch
                // 第 40 条：换源重播终局失败回退旧源，不显错误 tip。
                if (host.pageHostRef?.onPlaybackTerminalError() == true) return@launch
                val text = terminalErrorText(err, playbackError)
                setTip(text, false, true)
                if (finish) {
                    PlatformToast.show(text)
                }
            }
            return
        }
        scope.launch {
            if (!host.scheduler.autoRetry()) {
                host.scheduler.cancelPlayTimeout()
                host.scheduler.stopMusicSessionForFailedPlayback()
                if (!host.isAttached()) return@launch
                // 第 40 条：换源重播终局失败回退旧源，不显错误 tip。
                if (host.pageHostRef?.onPlaybackTerminalError() == true) return@launch
                val text = terminalErrorText(err, playbackError)
                setTip(text, false, true)
                if (finish) {
                    PlatformToast.show(text)
                }
            }
        }
    }

    private fun terminalErrorText(err: String, playbackError: Boolean): String {
        val httpStatus = if (playbackError) host.scheduler.errorHttpStatusForTip() else 0
        val text = when {
            host.scheduler.isSourceStub() -> host.context.getString(R.string.player_source_invalid)
            host.scheduler.isIsoBandwidthStopped() -> host.context.getString(R.string.player_iso_bandwidth_low)
            host.scheduler.isLastErrorExceedsDecodeCapability() -> host.context.getString(
                if (host.scheduler.isLastErrorTenBitFormat()) R.string.player_decode_10bit_tip
                else R.string.player_decode_exceeds_capability,
            )
            httpStatus > 0 -> host.context.getString(R.string.player_error_play_http, httpStatus)
            else -> err
        }
        AppLog.i(
            "echo-player tip: $text | stub=" + host.scheduler.isSourceStub() +
                " bandwidth=" + host.scheduler.isIsoBandwidthStopped() +
                " exceeds=" + host.scheduler.isLastErrorExceedsDecodeCapability() +
                " tenBit=" + host.scheduler.isLastErrorTenBitFormat() +
                " http=" + httpStatus,
        )
        return text
    }
}
