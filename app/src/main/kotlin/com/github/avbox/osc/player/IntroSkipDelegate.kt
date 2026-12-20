package com.github.avbox.osc.player

import com.github.avbox.osc.R
import com.github.avbox.osc.api.IntroSkipApi
import com.github.avbox.osc.api.TmdbApi
import com.github.avbox.osc.bean.IntroSkipSegments
import com.github.avbox.osc.bean.IntroSkipSnapshot
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.bean.SkipSegmentUi
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.settings.PlaybackSettingsStore
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.EpisodeMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private var lastPositionMs: Long = 0L

    private var lastDurationMs: Long = 0L

    private val _snapshot = MutableStateFlow(IntroSkipSnapshot())

    val snapshot: StateFlow<IntroSkipSnapshot> = _snapshot.asStateFlow()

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
        publish()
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
            publish()
            if (resolved != null && !resolved.isEmpty) {
                val settings = PlaybackSettingsStore.current
                if (settings.autoSkipNotify && settings.autoSkipIntro && settings.autoSkipOutro) {
                    host.view()?.toast(dataToast(resolved))
                }
            }
            if (resolved != null) {
                AppLog.i(
                    "echo-intro-skip ready source=${resolved.source}" +
                        " intro=${resolved.intro} outro=${resolved.outro}",
                )
            }
        }
    }

    fun onProgress(positionMs: Long, durationMs: Long) {
        lastPositionMs = positionMs
        lastDurationMs = durationMs
        publish()
    }

    fun skipManually() {
        val current = segments ?: return
        val kind = _snapshot.value.activeKind ?: _snapshot.value.nextKind ?: return
        when (kind) {
            SkipSegmentKind.INTRO -> {
                val end = current.intro?.endMs ?: return
                introApplied = true
                publish()
                seekTo(end)
                host.view()?.toast(PlaybackController.str(R.string.player_skip_intro_done))
            }
            SkipSegmentKind.OUTRO -> {
                val segment = current.outro
                if (segment == null) {
                    if (current.outroTailMs == null) return
                    outroApplied = true
                    publish()
                    host.advanceToNextEpisode()
                    host.view()?.toast(PlaybackController.str(R.string.player_skip_outro_done))
                    return
                }
                outroApplied = true
                publish()
                val end = segment.endMs
                if (end != null && lastDurationMs > 0 && end < lastDurationMs - 10_000L) {
                    seekTo(end)
                } else {
                    host.advanceToNextEpisode()
                }
                host.view()?.toast(PlaybackController.str(R.string.player_skip_outro_done))
            }
        }
    }

    fun reset() {
        resolveJob?.cancel()
        resolveJob = null
        contentKey = null
        segments = null
        introApplied = false
        outroApplied = false
        lastPositionMs = 0L
        lastDurationMs = 0L
        publish()
    }

    private fun publish() {
        val current = segments
        val list = mutableListOf<SkipSegmentUi>()
        current?.intro?.let { segment ->
            val end = segment.endMs
            if (end != null && end > 0) {
                list += SkipSegmentUi(
                    SkipSegmentKind.INTRO,
                    segment.startMs ?: 0L,
                    end,
                    introApplied,
                )
            }
        }
        current?.outro?.let { segment ->
            val start = segment.startMs
            if (start != null && start > 0) {
                list += SkipSegmentUi(
                    SkipSegmentKind.OUTRO,
                    start,
                    segment.endMs ?: lastDurationMs,
                    outroApplied,
                )
            }
        }
        val outroTail = current?.outroTailMs
        if (current?.outro == null && outroTail != null && lastDurationMs > outroTail) {
            list += SkipSegmentUi(
                SkipSegmentKind.OUTRO,
                lastDurationMs - outroTail,
                lastDurationMs,
                outroApplied,
            )
        }
        val cfg = host.playerCfg()
        val manualIntro = (cfg?.optInt("st", 0) ?: 0) > 0
        val manualOutro = (cfg?.optInt("et", 0) ?: 0) > 0
        fun blocked(kind: SkipSegmentKind): Boolean =
            if (kind == SkipSegmentKind.INTRO) manualIntro else manualOutro
        val active = list.firstOrNull {
            !it.done && !blocked(it.kind) && lastPositionMs >= it.startMs && lastPositionMs < it.endMs
        }?.kind
        val next = list.firstOrNull { !it.done && !blocked(it.kind) && it.endMs > lastPositionMs }?.kind
        val settings = PlaybackSettingsStore.current
        val snapshot = IntroSkipSnapshot(
            list,
            active,
            next,
            enabled = settings.autoSkipIntro && settings.autoSkipOutro,
            notify = settings.autoSkipNotify,
            contentKey = contentKey.orEmpty(),
        )
        if (_snapshot.value != snapshot) _snapshot.value = snapshot
    }

    private fun dataToast(resolved: IntroSkipSegments): String {
        val parts = mutableListOf<String>()
        resolved.intro?.endMs?.let { end ->
            parts += PlaybackController.str(
                R.string.player_skip_data_intro,
                clock(resolved.intro?.startMs ?: 0L),
                clock(end),
            )
        }
        resolved.outro?.startMs?.let { start ->
            parts += PlaybackController.str(R.string.player_skip_data_outro, clock(start))
        }
        return PlaybackController.str(
            R.string.player_skip_data_ready,
            parts.joinToString(" · "),
        )
    }

    private fun clock(ms: Long): String {
        val total = (ms / 1000).coerceAtLeast(0)
        return "%02d:%02d".format(total / 60, total % 60)
    }

    private fun seekTo(positionMs: Long) {
        val bridge = host.view() ?: return
        bridge.runOnUi {
            bridge.mediaPlayer()?.seekTo(positionMs)
        }
    }
}
