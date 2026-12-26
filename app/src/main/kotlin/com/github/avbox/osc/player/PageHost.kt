package com.github.avbox.osc.player

import android.content.Context

interface PageHost {

    fun context(): Context

    fun isPageAlive(): Boolean

    fun runOnUi(action: Runnable)

    fun toast(text: CharSequence)

    fun launchLocalSubtitlePicker()

    fun requestNotificationPermission()

    fun showEpisodeSheet()

    fun onPlaybackLinesExhausted(): Boolean

    /** 第 40 条：开播放器内选源面板。 */
    fun showSourceSheet() = Unit

    /** 第 40 条：取消进行中的换源，回退旧源。 */
    fun cancelSourceSwitch() = Unit

    /**
     * 第 40 条：播放终局失败（重试/换线已耗尽、解析终局错误）。
     * 返回 true 表示宿主已处理（如换源失败回退旧源重播），
     * 调用方不再显终局错误 tip。
     */
    fun onPlaybackTerminalError(): Boolean = false
}
