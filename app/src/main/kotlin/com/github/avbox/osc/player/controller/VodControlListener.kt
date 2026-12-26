package com.github.avbox.osc.player.controller

import com.github.avbox.osc.bean.ParseBean

import org.json.JSONObject

import java.util.HashMap

interface VodControlListener {
    fun playNext(rmProgress: Boolean)

    fun playPre()

    fun prepared()

    fun changeParse(pb: ParseBean)

    fun updatePlayerCfg(
        suppressAutoSwitch: Boolean = false,
        suppressDecodeFallback: Boolean = false,
        mutate: (JSONObject) -> Unit,
    )

    fun replay(replay: Boolean)

    fun onNearEndProgress(positionMs: Long, durationMs: Long)

    fun skipSegment() = Unit

    fun selectSubtitle()

    fun selectAudioTrack()

    fun selectVideoTrack()

    fun showDanmuSetting()

    fun showEpisodes()

    /** 第 40 条：开播放器内选源面板。 */
    fun showSourceSheet() = Unit

    /** 第 40 条：取消进行中的换源，回退旧源。 */
    fun cancelSourceSwitch() = Unit

    fun toggleDanmu(): Boolean

    fun searchDanmuUi(longClick: Boolean)

    fun clickCast()

    fun requestFullscreen() = Unit
}
