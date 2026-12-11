package com.github.avbox.osc.player

import com.github.avbox.osc.R
import com.github.avbox.osc.api.IntroSkipApi
import com.github.avbox.osc.api.TmdbApi
import com.github.avbox.osc.bean.IntroSkipSegments
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.settings.PlaybackSettingsStore
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.EpisodeMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

class IntroSkipDelegate(private val host: Host) {

    interface Host {
        fun vod(): VodInfo?

        fun playerCfg(): JSONObject?

        fun view(): PlaybackViewBridge?

        fun advanceToNextEpisode()
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var resolveJob: Job? = null

    private var contentKey: String? = null

    private var segments: IntroSkipSegments? = null

    private var introApplied: Boolean = false

    private var outroApplied: Boolean = false

    fun onContentChanged() {
        val vod = host.vod()
        val series = vod?.seriesMap?.get(vod.playFlag)
        if (vod == null || series.isNullOrEmpty() || vod.name.isNullOrBlank()) {
            reset()
            return
        }
        val key = listOf(
            vod.name,
            vod.year,
            vod.playIndex,
            series.size,
            series.getOrNull(vod.playIndex)?.name,
        ).joinToString("|")
        if (key == contentKey) return
        contentKey = key
        segments = null
        introApplied = false
        outroApplied = false
        resolveJob?.cancel()
        val settings = PlaybackSettingsStore.current
        if (!settings.autoSkipIntro && !settings.autoSkipOutro) return
        val episodeNumbers = series.map { EpisodeMatcher.extractEpisodeNumber(it.name) }
        val seasonHint = TmdbApi.parseSeasonHint(vod.name) ?: TmdbApi.parseSeasonHint(vod.playFlag)
        resolveJob = scope.launch {
            val resolved = try {
                IntroSkipApi.resolve(
                    name = vod.name,
                    altName = vod.en,
                    year = vod.year,
                    episodeCount = series.size,
                    playIndex = vod.playIndex,
                    episodeNumbers = episodeNumbers,
                    seasonHint = seasonHint,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.e("IntroSkipDelegate", e)
                null
            }
            if (contentKey != key) return@launch
            segments = resolved
            if (resolved != null) {
                AppLog.i(
                    "echo-intro-skip ready source=${resolved.source}" +
                        " intro=${resolved.intro} outro=${resolved.outro}",
                )
            }
        }
    }

    fun onProgress(positionMs: Long, durationMs: Long) {
        val current = segments ?: return
        val settings = PlaybackSettingsStore.current
        val cfg = host.playerCfg()
        if (settings.autoSkipIntro && !introApplied && (cfg?.optInt("st", 0) ?: 0) <= 0) {
            val target = IntroSkipRules.introSeekTarget(positionMs, durationMs, current.intro)
            if (target != null) {
                introApplied = true
                seekTo(target)
                host.view()?.toast(PlaybackController.str(R.string.player_skip_intro_done))
                return
            }
        }
        if (!settings.autoSkipOutro || outroApplied || (cfg?.optInt("et", 0) ?: 0) > 0) return
        val seekTarget = IntroSkipRules.outroSeekTarget(positionMs, durationMs, current.outro)
        if (seekTarget != null) {
            outroApplied = true
            seekTo(seekTarget)
            host.view()?.toast(PlaybackController.str(R.string.player_skip_outro_done))
            return
        }
        if (IntroSkipRules.outroShouldAdvance(positionMs, durationMs, current.outro)) {
            outroApplied = true
            host.view()?.toast(PlaybackController.str(R.string.player_skip_outro_done))
            host.advanceToNextEpisode()
        }
    }

    fun reset() {
        resolveJob?.cancel()
        resolveJob = null
        contentKey = null
        segments = null
        introApplied = false
        outroApplied = false
    }

    private fun seekTo(positionMs: Long) {
        val bridge = host.view() ?: return
        bridge.runOnUi {
            bridge.mediaPlayer()?.seekTo(positionMs)
        }
    }
}
