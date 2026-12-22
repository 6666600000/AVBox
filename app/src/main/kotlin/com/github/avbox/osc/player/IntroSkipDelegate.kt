package com.github.avbox.osc.player

import com.github.avbox.osc.R
import com.github.avbox.osc.api.IntroSkipApi
import com.github.avbox.osc.api.TmdbApi
import com.github.avbox.osc.bean.IntroSkipRules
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
                    dataToast(resolved)?.let { host.view()?.toast(it) }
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
        // 只对当前所在段执行：nextKind 回退会在片头段外误切集（自查 Top10 #7 附带项）。
        val kind = _snapshot.value.activeKind ?: return
        // 手动 st/et 优先：publish 已挡 active，这里再挡一次防 cfg 变更后快照过期。
        val cfg = host.playerCfg()
        val manualBlocked = when (kind) {
            SkipSegmentKind.INTRO -> (cfg?.optInt("st", 0) ?: 0) > 0
            SkipSegmentKind.OUTRO -> (cfg?.optInt("et", 0) ?: 0) > 0
        }
        if (manualBlocked) return
        when (kind) {
            SkipSegmentKind.INTRO -> {
                // 护栏：异常段（超长/倒置/超界）或已不在段内，丢弃不跳。
                val target = IntroSkipRules.introSeekTarget(
                    lastPositionMs,
                    lastDurationMs,
                    current.intro,
                ) ?: return
                introApplied = true
                publish()
                seekTo(target)
                host.view()?.toast(PlaybackController.str(R.string.player_skip_intro_done))
            }
            SkipSegmentKind.OUTRO -> {
                val segment = current.outro
                if (segment == null) {
                    // 邻集借用尾长：相对上限（≤时长 25% 且起点 ≥60%）不过则不切集。
                    val start = IntroSkipRules.outroTailStartMs(
                        lastDurationMs,
                        current.outroTailMs,
                    ) ?: return
                    if (lastPositionMs < start) return
                    outroApplied = true
                    publish()
                    host.advanceToNextEpisode()
                    host.view()?.toast(PlaybackController.str(R.string.player_skip_outro_done))
                    return
                }
                // 有彩蛋（段尾距片尾 ≥10s）只 seek 过片尾段；否则切下一集；
                // 两者都不成立（异常段/已过段尾）则不跳、不标已应用。
                val seekTarget = IntroSkipRules.outroSeekTarget(
                    lastPositionMs,
                    lastDurationMs,
                    segment,
                )
                val advance = seekTarget == null && IntroSkipRules.outroShouldAdvance(
                    lastPositionMs,
                    lastDurationMs,
                    segment,
                )
                if (seekTarget == null && !advance) return
                outroApplied = true
                publish()
                if (seekTarget != null) {
                    seekTo(seekTarget)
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
        // 护栏（自查 Top10 #7）：只发布通过 IntroSkipRules 合理性校验的段，
        // 超长/倒置/超界段丢弃——不画刻度、不弹胶囊、更不自动跳。
        IntroSkipRules.plausibleIntro(current?.intro, lastDurationMs)?.let { segment ->
            val end = segment.endMs
            if (end != null) {
                list += SkipSegmentUi(
                    SkipSegmentKind.INTRO,
                    segment.startMs ?: 0L,
                    end,
                    introApplied,
                    estimated = current?.introEstimated ?: false,
                )
            }
        }
        // 片尾段需要时长才能判超界/相对位置，时长未到先不发布，progress 到达后重发。
        if (lastDurationMs > 0) {
            IntroSkipRules.plausibleOutro(current?.outro, lastDurationMs)?.let { segment ->
                val start = segment.startMs
                if (start != null) {
                    list += SkipSegmentUi(
                        SkipSegmentKind.OUTRO,
                        start,
                        // 段尾超界已由护栏钳到集末，这里再钳一次防时长变化。
                        minOf(segment.endMs ?: lastDurationMs, lastDurationMs),
                        outroApplied,
                        estimated = current?.outroEstimated ?: false,
                    )
                }
            }
            if (current?.outro == null) {
                // 邻集借用尾长相对上限：≤时长 25% 且起点 ≥60%，不过则整段丢弃。
                IntroSkipRules.outroTailStartMs(lastDurationMs, current?.outroTailMs)
                    ?.let { start ->
                        list += SkipSegmentUi(
                            SkipSegmentKind.OUTRO,
                            start,
                            lastDurationMs,
                            outroApplied,
                            estimated = true,
                        )
                    }
            }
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

    private fun dataToast(resolved: IntroSkipSegments): String? {
        // 只报通过护栏的段：异常段已被 publish 丢弃，提示「数据就绪」只会误导。
        val parts = mutableListOf<String>()
        IntroSkipRules.plausibleIntro(resolved.intro, lastDurationMs)?.let { segment ->
            val end = segment.endMs ?: return@let
            parts += PlaybackController.str(
                R.string.player_skip_data_intro,
                clock(segment.startMs ?: 0L),
                clock(end),
            ) + estimatedSuffix(resolved.introEstimated)
        }
        IntroSkipRules.plausibleOutro(resolved.outro, lastDurationMs)?.let { segment ->
            val start = segment.startMs ?: return@let
            parts += PlaybackController.str(R.string.player_skip_data_outro, clock(start)) +
                estimatedSuffix(resolved.outroEstimated)
        }
        if (resolved.outro == null) {
            IntroSkipRules.outroTailStartMs(lastDurationMs, resolved.outroTailMs)
                ?.let { start ->
                    parts += PlaybackController.str(
                        R.string.player_skip_data_outro,
                        clock(start),
                    ) + estimatedSuffix(true)
                }
        }
        if (parts.isEmpty()) return null
        return PlaybackController.str(
            R.string.player_skip_data_ready,
            parts.joinToString(" · "),
        )
    }

    private fun estimatedSuffix(estimated: Boolean): String =
        if (estimated) PlaybackController.str(R.string.player_skip_data_estimated) else ""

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
