package com.github.avbox.osc.ui

import android.content.Intent
import android.content.res.Configuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.R
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.event.UiChange
import com.github.avbox.osc.event.UiEvents
import com.github.avbox.osc.bean.AbsXml
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.EpisodeTotals
import com.github.avbox.osc.data.HistoryWriter
import com.github.avbox.osc.data.VodFollow
import com.github.avbox.osc.player.PlaybackService
import com.github.avbox.osc.player.PlaybackSession
import com.github.avbox.osc.sourcedata.PlayUrlOptions
import com.github.avbox.osc.sourcedata.SourceQueries
import com.github.avbox.osc.util.AppContextHolder
import com.github.avbox.osc.api.DetailTmdbLoader
import com.github.avbox.osc.api.TmdbApi
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.TmdbSearchHit
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.util.EpisodeMatcher
import com.github.avbox.osc.util.PlayerTime
import com.github.avbox.osc.util.LanguageManager
import com.github.avbox.osc.util.TitleMatcher
import com.github.avbox.osc.sourcedata.Thunder
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import com.github.avbox.osc.ui.components.toVodInfo

class DetailViewModel : ViewModel(), TmdbPosterCache {

    val tmdbPosterStyleCode: StateFlow<Int> = TmdbImages.configEpoch
        .map { KV.get(KVKeys.TMDB_POSTER_STYLE, 0) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, KV.get(KVKeys.TMDB_POSTER_STYLE, 0))

    override fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedPoster(name, year, altName)

    private fun str(resId: Int, vararg args: Any): String {
        val context = AppContextHolder.context() ?: return ""
        return LanguageManager.localized(context).getString(resId, *args)
    }

    data class SourceChip(
        val key: String,
        val name: String,
        val id: String = "",
        val title: String? = null,
        val pic: String? = null,
        val note: String? = null,
        val year: Int = 0,
        val current: Boolean = false,
    )

    private val _pageState = MutableStateFlow<DetailPageState>(DetailPageState.Loading)
    val pageState = _pageState.asStateFlow()

    data class VodUiSnapshot(val rev: Int, val info: VodInfo)

    private val _vodUi = MutableStateFlow<VodUiSnapshot?>(null)
    val vodUi: StateFlow<VodUiSnapshot?> = _vodUi.asStateFlow()
    private val _fullScreen = MutableStateFlow(false)
    val fullScreen = _fullScreen.asStateFlow()
    private val _playMode = MutableStateFlow(DetailPlayMode.Detail)
    val playMode = _playMode.asStateFlow()
    private val _fullscreenOrigin = MutableStateFlow(DetailPlayMode.Detail)
    val fullscreenOrigin: StateFlow<DetailPlayMode> = _fullscreenOrigin.asStateFlow()
    private val _rotating = MutableStateFlow(false)
    val rotating: StateFlow<Boolean> = _rotating.asStateFlow()
    private var entryRotationFallback: Job? = null
    private val _enteringFullscreen = MutableStateFlow(false)
    val enteringFullscreen = _enteringFullscreen.asStateFlow()
    private val _exitingFullscreen = MutableStateFlow(false)
    val exitingFullscreen = _exitingFullscreen.asStateFlow()
    private val _playSignal = MutableStateFlow(0)
    val playSignal = _playSignal.asStateFlow()
    private val _collected = MutableStateFlow(false)
    val collected = _collected.asStateFlow()
    private val _follow = MutableStateFlow<VodFollow?>(null)
    val follow = _follow.asStateFlow()

    private val tmdb = DetailTmdbLoader(viewModelScope)

    val tmdbDetail = tmdb.detail
    val tmdbLogoPath = tmdb.logoPath
    val tmdbEpisodeMeta = tmdb.episodeMeta
    val tmdbHeroImages = tmdb.heroImages
    val tmdbHeroBackdrops = tmdb.heroBackdrops
    val tmdbPerson = tmdb.person
    val tmdbPosterPath = tmdb.posterPath

    fun seasonHintFor(name: String?, flag: String?): Int? = tmdb.seasonHintFor(name, flag)

    fun ensureTmdbDetail(name: String?, altName: String?, year: Int) {
        tmdb.ensureDetail(name, altName, year)
    }

    fun ensureTmdbLogo(title: String?, altTitle: String?, year: Int) {
        tmdb.ensureLogo(title, altTitle, year)
    }

    fun ensureTmdbEpisodeMeta(
        name: String?,
        altName: String?,
        year: Int,
        episodeCount: Int,
        seasonHint: Int?,
        sourceOrder: List<Int>,
    ) {
        tmdb.ensureEpisodeMeta(name, altName, year, episodeCount, seasonHint, sourceOrder)
    }

    fun ensureTmdbHeroImages(title: String?, altTitle: String?, year: Int) {
        tmdb.ensureHeroImages(title, altTitle, year)
    }

    fun ensureTmdbHeroBackdrops(title: String?, altTitle: String?, year: Int) {
        tmdb.ensureHeroBackdrops(title, altTitle, year)
    }

    fun ensureTmdbPerson(id: Int) {
        tmdb.ensurePerson(id)
    }

    fun ensureTmdbPosterPath(title: String?, altTitle: String?, year: Int) {
        tmdb.ensurePosterPath(title, altTitle, year)
    }
    private val _tmdbManual = MutableStateFlow(TmdbManualUiState())
    val tmdbManual = _tmdbManual.asStateFlow()
    private var tmdbManualJob: Job? = null
    private var tmdbManualSeq = 0

    private fun tmdbManualTitle(): String =
        vodInfo?.name?.takeIf { it.isNotBlank() } ?: vodName

    private fun refreshTmdbManualCurrent() {
        val title = tmdbManualTitle()
        val manual = TmdbPoster.manualMatch(title, vodInfo?.en)
        val current = manual ?: TmdbPoster.cachedMatchHit(title, vodInfo?.year ?: 0, vodInfo?.en)
        _tmdbManual.update {
            it.copy(
                enabled = TmdbImages.isActive(),
                currentId = current?.id ?: 0,
                currentMediaType = current?.mediaType.orEmpty(),
                manual = manual != null,
            )
        }
    }

    fun onTmdbManualOpen() {
        refreshTmdbManualCurrent()
        if (TmdbImages.isActive()) onTmdbManualSearch(tmdbManualTitle())
    }

    fun onTmdbManualSearch(query: String) {
        val trimmed = query.trim()
        refreshTmdbManualCurrent()
        if (!TmdbImages.isActive()) {
            _tmdbManual.update { it.copy(enabled = false, searching = false) }
            return
        }
        if (trimmed.isEmpty()) return
        val seq = ++tmdbManualSeq
        _tmdbManual.update { it.copy(searching = true, failed = false) }
        tmdbManualJob?.cancel()
        tmdbManualJob = viewModelScope.launch {
            val results = TmdbPoster.searchCandidates(trimmed)
            if (seq != tmdbManualSeq) return@launch
            _tmdbManual.update {
                it.copy(
                    searching = false,
                    failed = results == null,
                    searched = true,
                    results = results.orEmpty(),
                )
            }
        }
    }

    fun onTmdbManualApply(hit: TmdbSearchHit) {
        TmdbPoster.setManualMatch(tmdbManualTitle(), hit)
        refreshTmdbManualCurrent()
        TmdbImages.notifyConfigChanged()
    }

    fun onTmdbManualClear() {
        TmdbPoster.clearManualMatch(tmdbManualTitle())
        refreshTmdbManualCurrent()
        TmdbImages.notifyConfigChanged()
    }


    private val _qualityOptions = MutableStateFlow<List<String>>(emptyList())
    val qualityOptions = _qualityOptions.asStateFlow()
    private val _qualitySelected = MutableStateFlow(0)
    val qualitySelected = _qualitySelected.asStateFlow()
    private val _sourceChips = MutableStateFlow<List<SourceChip>>(emptyList())
    val sourceChips = _sourceChips.asStateFlow()
    private val _sourcesSearching = MutableStateFlow(false)
    val sourcesSearching = _sourcesSearching.asStateFlow()
    private val _episodeSheet = MutableStateFlow(false)
    val episodeSheet = _episodeSheet.asStateFlow()
    private val _playerSourceSheet = MutableStateFlow(false)
    val playerSourceSheet = _playerSourceSheet.asStateFlow()
    private val _toastEvent = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private val _finishEvent = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val finishEvent: SharedFlow<Unit> = _finishEvent.asSharedFlow()

    private val playbackCommandChannel = Channel<PlaybackCommand>(Channel.BUFFERED)
    val playbackCommands: Flow<PlaybackCommand> = playbackCommandChannel.receiveAsFlow()

    var vodInfo: VodInfo? = null; private set
    var vodId = ""; private set
    var sourceKey = ""; private set
    var firstsourceKey = ""; private set

    val currentSource: SourceBean? get() = ApiConfig.get().getSource(firstsourceKey)

    private var manualLineSwitchPending = false

    private var manualLineSwitchTargetIndex = -1

    private var vodName = ""
    private var vodPicture = ""
    private var fromCollect = false

    val pendingPicture: String get() = vodPicture

    private val sourceViewModel = SourceQueries.create()
    private val navStack = DetailNavStack()
    private var searchJob: Job? = null
    private var detailBuildToken = 0

    private var detailRequestToken = 0

    private var detailRetryTarget: String? = null
    private var detailRetryJob: Job? = null

    private val fallbackCandidates = ArrayList<Movie.Video>()
    private val candidateKeys = HashSet<String>()
    private val triedKeys = HashSet<String>()
    private val usedSourceKeys = HashSet<String>()
    private val semaphore = Semaphore(SOURCE_SEARCH_CONCURRENCY)
    private val pendingSearchDone = ConcurrentHashMap<String, CompletableDeferred<Unit>>()
    private var fallbackKeepCurrentDetail = false
    private var aggregateEntry = false
    private var targetApplied = false
    private var fallbackLoadingCandidate = false
    private var fallbackActive = false
    private var fallbackAutoSwitch = false
    private var fallbackEpisode: VodInfo.VodSeries? = null
    private var fallbackEpisodeIndex = -1
    private var detailTimeoutScheduled = false
    private var detailTimeoutJob: Job? = null

    private class SwitchSnapshot(
        val vodInfo: VodInfo,
        val vodId: String,
        val sourceKey: String,
        val firstsourceKey: String,
        val vodName: String,
        val vodPicture: String,
        val wasPlaying: Boolean,
    )

    private var switchSnapshot: SwitchSnapshot? = null

    // 第 40 条播放器内换源会话：选定后到新源真正起播
    // （PlaybackStarted）/终局失败/取消之间保留旧源快照，
    // 失败或取消回退旧源原地重播；成功才清快照。
    private enum class PlayerSwitchPhase { LoadingDetail, Replaying }

    private class PlayerSwitchSession(
        val targetName: String,
        val targetSourceKey: String,
        val targetId: String,
        val targetFlag: String?,
        val resumePositionMs: Long,
        val episodeSeries: VodInfo.VodSeries?,
        val episodeIndex: Int,
        val episodeCount: Int,
        val snapshot: SwitchSnapshot,
        var phase: PlayerSwitchPhase,
    )

    private var playerSwitch: PlayerSwitchSession? = null
    private var playerSwitchWatchdog: Job? = null

    private var searchToken = 0
    private var searchTitle = ""

    // 持久快照占位状态：快照已渲染、后台刷新未到时为 true。
    private var detailSnapshotPending = false
    private var detailSnapshotForceRetried = false
    private var pendingFreshDetail: AbsXml? = null
    private var pendingFreshJob: Job? = null
    private var lastSelectionInteractionAt = 0L
    private val snapshotCandidateKeys = HashSet<String>()
    private var switchFromSnapshotCandidate = false

    init {
        viewModelScope.launch {
            sourceViewModel.detailResult.flow.collect { data ->
                if (DetailResponseGuard.isCurrent(detailRequestToken, data?.detailToken)) onDetailResult(data)
            }
        }
        viewModelScope.launch {
            sourceViewModel.searchResult.flow.collect { onSearchResult(it) }
        }
        observeUiEvents()
        observeEngineState()
    }

    private var engineStateJob: Job? = null

    private fun observeEngineState() {
        if (engineStateJob?.isActive == true) return
        engineStateJob = viewModelScope.launch {
            while (isActive) {
                val engine = PlaybackService.peek()
                val controller = engine?.controller()
                if (engine == null || controller == null) {
                    delay(250)
                    continue
                }
                val subscriptions = launch {
                    launch {
                        controller.selection.collect {
                            val playing = controller.vod() ?: return@collect
                            syncPlayingVodInfo(playing)
                        }
                    }
                    launch {
                        controller.quality.collect { result ->
                            val playing = controller.vod() ?: return@collect
                            val info = vodInfo ?: return@collect
                            if (playing.id != info.id || playing.sourceKey != info.sourceKey) return@collect
                            updateQualityOptions(result)
                        }
                    }
                    launch {
                        controller.persistedPlayerCfg.collect { cfg ->
                            val playing = controller.vod() ?: return@collect
                            val info = vodInfo ?: return@collect
                            if (playing.id != info.id || playing.sourceKey != info.sourceKey) return@collect
                            if (cfg != null && info.playerCfg != cfg) {
                                commitVodInfo(info.copy(playerCfg = cfg))
                                insertVod()
                            }
                        }
                    }
                }
                while (isActive && PlaybackService.peek() === engine) delay(500)
                subscriptions.cancel()
            }
        }
    }

    fun initFromIntent(intent: Intent?) {
        if (targetApplied) return
        val target = parseTarget(intent) ?: return
        navStack.push(target)
        applyTarget(target)
    }

    fun pushTargetFromIntent(intent: Intent?) {
        val target = parseTarget(intent) ?: return
        if (!navStack.push(target)) return
        applyTarget(target)
    }

    fun backToPreviousTarget(): Boolean {
        val previous = navStack.pop() ?: return false
        applyTarget(previous)
        return true
    }

    private fun parseTarget(intent: Intent?): DetailNavStack.Target? {
        val bundle = intent?.extras ?: return null
        return DetailNavStack.Target(
            vodId = bundle.getString("id", "").orEmpty(),
            sourceKey = bundle.getString("sourceKey", "").orEmpty(),
            title = bundle.getString("title", "").orEmpty(),
            picture = bundle.getString("picture", "").orEmpty(),
            fromCollect = bundle.getBoolean("collect", false),
            aggregate = bundle.getBoolean("aggregate", false),
        )
    }

    private fun applyTarget(target: DetailNavStack.Target) {
        cancelInFlightContent()
        resetContentState()
        sendCommand(PlaybackCommand.StopForContentSwitch)
        sendCommand(PlaybackCommand.SetEpisodeSheetOpen(false))
        fromCollect = target.fromCollect
        aggregateEntry = target.aggregate
        targetApplied = true
        vodName = target.title
        vodPicture = target.picture
        if (target.aggregate) {
            vodId = ""
            sourceKey = ""
            firstsourceKey = ""
            publishSourceChips()
            _pageState.value = DetailPageState.Loading
            AppLog.i("echo-detail-open aggregate collect=$fromCollect title=$vodName")
            if (vodName.isBlank()) {
                enterEmpty()
            } else {
                startSourceSearch()
                if (!startFallbackIfNeeded(auto = true)) enterEmpty()
            }
            return
        }
        loadDetail(target.vodId, target.sourceKey)
        AppLog.i("echo-detail-open collect=$fromCollect key=$sourceKey id=$vodId")
        if (vodName.isNotEmpty()) startSourceSearch()
    }

    private fun cancelInFlightContent() {
        searchJob?.cancel()
        searchJob = null
        sourceViewModel.cancelSearch()
        pendingSearchDone.values.forEach { it.complete(Unit) }
        pendingSearchDone.clear()
        cancelDetailTimeout()
        searchToken = SEARCH_SEQ.incrementAndGet()
    }

    private fun resetContentState() {
        publishVodInfo(null)
        clearPlayerSwitchSession()
        _playerSourceSheet.value = false
        switchSnapshot = null
        firstsourceKey = ""
        searchTitle = ""
        manualLineSwitchPending = false
        _collected.value = false
        _follow.value = null
        _sourcesSearching.value = false
        _qualityOptions.value = emptyList()
        _qualitySelected.value = 0
        _episodeSheet.value = false
        _pageState.value = DetailPageState.Loading
        fallbackEpisode = null
        fallbackEpisodeIndex = -1
        detailSnapshotPending = false
        detailSnapshotForceRetried = false
        pendingFreshDetail = null
        pendingFreshJob?.cancel()
        pendingFreshJob = null
        snapshotCandidateKeys.clear()
        switchFromSnapshotCandidate = false
        usedSourceKeys.clear()
        detailRetryTarget = null
        resetEngineState(keepChips = false)
    }

    fun onFullScreenToggleRequested(requested: Boolean, facts: DetailPlaybackFacts): DetailPlayMode {
        if (requested) {
            val reason = DetailFullScreenGate.refusalReason(
                _pageState.value,
                loadingText = { str(R.string.detail_content_not_ready) },
                emptyText = { str(R.string.detail_empty_source) },
            )
            if (reason != null) {
                _toastEvent.tryEmit(reason)
                return _playMode.value
            }
            enterFullscreen()
            return _playMode.value
        }
        if (_fullscreenOrigin.value == DetailPlayMode.Inline) {
            // 从小窗进入的全屏，退出时直接回到小窗版式：不再走「播客滑出屏幕 → 再瞬移
            // 回顶部」的两段式转场，避免转场末尾的二次跳变。
            _fullScreen.value = false
            _enteringFullscreen.value = false
            _exitingFullscreen.value = false
            _rotating.value = DetailPlaybackCommands.exitFullScreenState(facts).second
            Thunder.cancelPendingParse()
            _playMode.value = DetailPlayMode.Inline
            return _playMode.value
        }
        val next = DetailFullScreenSlide.exit(slideState()) ?: return _playMode.value
        applySlideState(next)
        Thunder.cancelPendingParse()
        _rotating.value = DetailPlaybackCommands.exitFullScreenState(facts).second
        _playMode.value = DetailPlayMode.Detail
        return _playMode.value
    }

    fun collapseInline(): Boolean {
        if (_playMode.value != DetailPlayMode.Inline) return false
        _playMode.value = DetailPlayMode.Detail
        _fullscreenOrigin.value = DetailPlayMode.Detail
        _rotating.value = false
        return true
    }

    fun resetPlayMode() {
        _playMode.value = DetailPlayMode.Detail
        _fullscreenOrigin.value = DetailPlayMode.Detail
        _fullScreen.value = false
        _enteringFullscreen.value = false
        _exitingFullscreen.value = false
        _rotating.value = false
    }

    private fun effectiveEntryPreference(): DetailPlayEntryMode {
        val preference = DetailPlayEntryMode.from(UiSettingsStore.current.detailPlayEntryMode)
        if (preference != DetailPlayEntryMode.Inline) return DetailPlayEntryMode.Fullscreen
        val context = AppContextHolder.context() ?: return DetailPlayEntryMode.Fullscreen
        val portrait = context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        return DetailInlineGate.effectivePreference(preference, platformSmallestWidthDp(), portrait)
    }

    fun settleRotation() {
        if (!_rotating.value) return
        _rotating.value = false
    }

    fun bumpRevision() {
        _vodUi.update { it?.copy(rev = it.rev + 1) }
    }

    private fun commitVodInfo(info: VodInfo) {
        vodInfo = info
        _vodUi.update { it?.copy(info = info, rev = it.rev + 1) }
    }

    private fun publishVodInfo(info: VodInfo?) {
        vodInfo = info
        _vodUi.value = info?.let { VodUiSnapshot(0, it) }
    }

    internal fun onPlayRequested(entry: DetailPlaybackEntry) {
        // 换源进行中不接新播放请求（取消钮是出口），防会话竞态。
        if (playerSwitch != null) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        val list = vodInfo?.seriesMap?.get(vodInfo?.playFlag)
        if (list.isNullOrEmpty()) {
            _toastEvent.tryEmit(str(R.string.detail_no_playable_content))
            return
        }
        applyPlaybackEntry(entry)
    }

    internal fun applyPlaybackEntry(entry: DetailPlaybackEntry, resumable: Boolean = false) {
        val plan = DetailPlaybackPolicy.plan(entry, effectiveEntryPreference(), resumable)
        val current = _playMode.value
        when {
            plan.targetMode == DetailPlayMode.Fullscreen && current == DetailPlayMode.Detail -> enterFullscreen()
            plan.targetMode == DetailPlayMode.Inline && current == DetailPlayMode.Detail -> _playMode.value = DetailPlayMode.Inline
        }
        if (plan.startPlayback) _playSignal.value += 1
    }

    private fun enterFullscreen() {
        if (_playMode.value == DetailPlayMode.Fullscreen) return
        _fullscreenOrigin.value = _playMode.value
        val next = DetailFullScreenSlide.enter(slideState())
        if (next != null) applySlideState(next)
        _playMode.value = DetailPlayMode.Fullscreen
    }

    fun onEntrySlideFinished() {
        if (_rotating.value && _fullscreenOrigin.value == DetailPlayMode.Inline) {
            if (entryRotationFallback?.isActive == true) return
            entryRotationFallback = viewModelScope.launch {
                delay(1200)
                if (_enteringFullscreen.value && _rotating.value) {
                    _rotating.value = false
                    val next = DetailFullScreenSlide.entryFinished(slideState()) ?: return@launch
                    applySlideState(next)
                }
            }
            return
        }
        val next = DetailFullScreenSlide.entryFinished(slideState()) ?: return
        applySlideState(next)
    }

    fun markRotationPending(pending: Boolean) {
        _rotating.value = pending
    }

    fun onExitSlideFinished() {
        applySlideState(DetailFullScreenSlide.exitFinished(slideState()))
    }

    fun cancelEntrySlide() {
        val next = DetailFullScreenSlide.cancelEntry(slideState()) ?: return
        applySlideState(next)
        _playMode.value = _fullscreenOrigin.value
    }

    private fun slideState() = DetailFullScreenSlideState(
        fullScreen = _fullScreen.value,
        entering = _enteringFullscreen.value,
        exiting = _exitingFullscreen.value,
    )

    private fun applySlideState(state: DetailFullScreenSlideState) {
        _fullScreen.value = state.fullScreen
        _enteringFullscreen.value = state.entering
        _exitingFullscreen.value = state.exiting
    }

    private fun consumeManualLineSwitch(): Boolean {
        val pending = manualLineSwitchPending
        manualLineSwitchPending = false
        return pending
    }

    fun showEpisodeSheet() {
        lastSelectionInteractionAt = System.currentTimeMillis()
        _episodeSheet.value = true
        sendCommand(PlaybackCommand.SetEpisodeSheetOpen(true))
    }

    fun dismissEpisodeSheet() {
        _episodeSheet.value = false
        sendCommand(PlaybackCommand.SetEpisodeSheetOpen(false))
        applyPendingFreshDetail()
    }

    fun showPlayerSourceSheet() {
        lastSelectionInteractionAt = System.currentTimeMillis()
        _playerSourceSheet.value = true
    }

    fun dismissPlayerSourceSheet() {
        _playerSourceSheet.value = false
    }

    private fun applyPendingFreshDetail() {
        val pending = pendingFreshDetail ?: return
        pendingFreshDetail = null
        pendingFreshJob?.cancel()
        pendingFreshJob = null
        onDetailResult(pending)
    }

    private fun deferFreshDetail(data: AbsXml) {
        pendingFreshDetail = data
        pendingFreshJob?.cancel()
        pendingFreshJob = viewModelScope.launch {
            delay(FRESH_DETAIL_DEFER_MS)
            if (!_episodeSheet.value) applyPendingFreshDetail()
        }
    }

    private fun retryDetailOnce(reason: String): Boolean {
        val key = sourceKey
        val id = vodId
        if (id.isEmpty()) return false
        val target = key + "|" + id
        if (detailRetryTarget == target) return false
        detailRetryTarget = target
        AppLog.i("echo-detail-retry key=$key id=$id reason=$reason")
        detailRetryJob?.cancel()
        detailRetryJob = viewModelScope.launch {
            delay(DETAIL_RETRY_DELAY_MS)
            if (sourceKey == key && vodId == id) loadDetail(id, key, force = true)
        }
        return true
    }

    private fun loadDetail(vid: String, key: String, force: Boolean = false) {
        detailSnapshotPending = false
        pendingFreshDetail = null
        pendingFreshJob?.cancel()
        pendingFreshJob = null
        val requestToken = nextDetailRequestToken()
        vodId = vid.orEmpty()
        sourceKey = key.orEmpty()
        firstsourceKey = sourceKey
        usedSourceKeys.add(firstsourceKey)
        refreshCollectState(sourceKey, vodId)
        if (DetailResponseGuard.isUnloadableTarget(vodId, ApiConfig.get().getSource(sourceKey) == null)) {
            onDetailUnavailable()
            return
        }
        if (force) sourceViewModel.invalidateDetail(sourceKey, vodId)
        _pageState.value = DetailPageState.Loading
        sourceViewModel.getDetail(sourceKey, vodId, false, requestToken)
    }

    private fun nextDetailRequestToken(): Int = ++detailRequestToken

    private fun refreshCollectState(key: String, vid: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val isCollected = try {
                AppGraph.collectRepository.isVodCollect(key, vid)
            } catch (th: Throwable) {
                AppLog.e("DetailViewModel", "collect state read failed: " + th, th)
                return@launch
            }
            val followRecord = try {
                AppGraph.followRepository.find(key, vid)
            } catch (th: Throwable) {
                AppLog.e("DetailViewModel", "follow state read failed: " + th, th)
                return@launch
            }
            withContext(Dispatchers.Main) {
                if (sourceKey != key || vodId != vid) return@withContext
                _collected.value = isCollected
                _follow.value = followRecord
            }
        }
    }

    fun retry() {
        if (aggregateEntry && vodInfo == null && vodName.isNotBlank()) {
            retryAggregate()
            return
        }
        if (vodId.isEmpty()) return
        detailRetryTarget = null
        loadDetail(vodId, sourceKey, force = true)
        if (searchTitle.isNotEmpty() && !_sourcesSearching.value) startSourceSearch()
    }

    private fun onDetailUnavailable() {
        if (fallbackActive) {
            fallbackLoadingCandidate = false
            loadNextFallbackCandidate()
            return
        }
        if (vodName.isNotEmpty() && !_sourcesSearching.value) startSourceSearch()
        val staleSource = ApiConfig.get().getSource(sourceKey) == null
        if (!(staleSource && startFallbackIfNeeded(auto = true))) {
            if (!rollbackManualSwitch()) enterEmpty()
        }
    }

    fun onDetailResult(absXml: AbsXml?) {
        if (absXml != null && !absXml.fromSnapshot && detailSnapshotPending &&
            vodInfo != null && _pageState.value == DetailPageState.Ready &&
            (_episodeSheet.value || System.currentTimeMillis() - lastSelectionInteractionAt < FRESH_DETAIL_DEFER_MS)
        ) {
            deferFreshDetail(absXml)
            return
        }
        if (fallbackActive && !fallbackLoadingCandidate && !detailSnapshotPending) return
        if (absXml != null && !absXml.sourceKey.isNullOrEmpty() && absXml.sourceKey != sourceKey) return
        val videoList = absXml?.movie?.videoList
        val detailToken = ++detailBuildToken
        if (videoList != null && videoList.isNotEmpty()) {
            detailSnapshotPending = absXml.fromSnapshot
            if (!absXml.fromSnapshot) switchFromSnapshotCandidate = false
            val wasFallback = fallbackLoadingCandidate && !absXml.fromSnapshot
            if (fallbackLoadingCandidate) {
                fallbackLoadingCandidate = false
                cancelDetailTimeout()
            }
            if (wasFallback) {
                val fallbackSource = ApiConfig.get().getSource(sourceKey)
                _toastEvent.tryEmit(str(R.string.detail_switch_site, fallbackSource?.name ?: sourceKey))
            }
            if (isSourceErrorMsg(absXml.msg)) {
                if (!rollbackManualSwitch(absXml.msg)) {
                    absXml.msg?.let { _toastEvent.tryEmit(it) }
                    enterEmpty(absXml.msg)
                }
                return
            }
            val detailVideo = videoList[0]
            detailVideo.id = vodId
            if (detailVideo.name.isNullOrEmpty()) detailVideo.name = vodName
            if (detailVideo.name.isNullOrEmpty()) detailVideo.name = "TVBox"
            if (detailVideo.pic.isNullOrEmpty() && vodPicture.isNotEmpty()) {
                detailVideo.pic = vodPicture
            }
            val keep = vodInfo?.takeIf { it.sourceKey == detailVideo.sourceKey }
            val keepFlag = keep?.playFlag
            val keepIndex = keep?.playIndex
            var info = VodInfo.fromVideo(detailVideo)
            info = info.copy(sourceKey = detailVideo.sourceKey)
            sourceKey = detailVideo.sourceKey ?: sourceKey

            val recordKey = sourceKey
            val recordId = vodId
            viewModelScope.launch {
                val record = withContext(Dispatchers.IO) {
                    if (UiSettingsStore.current.incognito) {
                        null
                    } else {
                        AppGraph.historyRepository.getVodInfo(recordKey, recordId)
                            ?: AppGraph.historyRepository.getVodInfoByTitle(info.name)
                    }
                }
                if (detailToken != detailBuildToken || sourceKey != recordKey || vodId != recordId) return@launch
                info = if (record != null) {
                    info.copy(
                        playIndex = maxOf(record.playIndex, 0),
                        playFlag = record.playFlag,
                        playerCfg = record.playerCfg,
                        reverseSort = record.reverseSort,
                    )
                } else {
                    info.copy(playIndex = 0, playFlag = null, playerCfg = "", reverseSort = false)
                }
                if (info.reverseSort) info.reverse()
                if (info.playFlag == null || info.seriesMap?.containsKey(info.playFlag) != true) {
                    info = info.copy(playFlag = info.seriesMap?.keys?.firstOrNull())
                }
                if (keepFlag != null && info.seriesMap?.containsKey(keepFlag) == true) {
                    info = info.copy(
                        playFlag = keepFlag,
                        playIndex = (keepIndex ?: 0).coerceIn(0, (info.seriesMap?.get(keepFlag)?.size ?: 1) - 1),
                    )
                }
                val restored = restoredSelection(info)
                info = info.copy(playFlag = restored.first, playIndex = restored.second)
                val switchSession = playerSwitch
                if (switchSession != null &&
                    switchSession.phase == PlayerSwitchPhase.LoadingDetail
                ) {
                    // 第 40 条：集数按集号严格对齐，新源缺该集
                    // 不切换——回退旧源继续播 + 报错提示，不钳
                    // 到邻集。优先恢复选中的线路，再扫其余线路。
                    var strictFlag: String? = null
                    var strictIndex = -1
                    val flagsToTry = buildList {
                        info.playFlag?.let { add(it) }
                        info.seriesFlags.orEmpty().forEach { flag ->
                            flag.name?.let { name -> if (name !in this) add(name) }
                        }
                    }
                    for (flag in flagsToTry) {
                        val idx = EpisodeMatcher.strictSameEpisodeIndex(
                            switchSession.episodeSeries,
                            switchSession.episodeIndex,
                            switchSession.episodeCount,
                            info.seriesMap?.get(flag),
                        )
                        if (idx >= 0) {
                            strictFlag = flag
                            strictIndex = idx
                            break
                        }
                    }
                    if (strictFlag == null) {
                        rollbackPlayerSwitch(
                            switchSession,
                            str(
                                R.string.player_source_missing_episode,
                                switchSession.targetName,
                                episodeLabel(
                                    switchSession.episodeSeries,
                                    switchSession.episodeIndex,
                                ),
                            ),
                            error = true,
                        )
                        return@launch
                    }
                    info = info.copy(playFlag = strictFlag, playIndex = strictIndex)
                }
                resetEngineState(keepChips = true)
                val playingList = info.seriesMap?.get(info.playFlag)
                if (!playingList.isNullOrEmpty()) {
                    info = info.copy(playIndex = info.playIndex.coerceIn(0, playingList.size - 1))
                }
                publishVodInfo(info)
                if (searchTitle.isEmpty() && !info.name.isNullOrEmpty()) {
                    searchTitle = info.name.orEmpty().trim()
                    startSourceSearch()
                }
                vodName = detailVideo.name ?: vodName
                // 换源会话未起播成功前保留旧源快照供回退。
                if (!playingList.isNullOrEmpty() && playerSwitch == null) {
                    switchSnapshot = null
                }
                _pageState.value = DetailPageState.Ready
                bumpRevision()
                if (playingList.isNullOrEmpty()) {
                    if (retryDetailOnce("no-line")) return@launch
                    AppLog.i("echo-detail-no-line key=$sourceKey id=$vodId name=${info.name}")
                    val emptySession = playerSwitch
                    if (emptySession != null &&
                        emptySession.phase == PlayerSwitchPhase.LoadingDetail
                    ) {
                        rollbackPlayerSwitch(
                            emptySession,
                            str(
                                R.string.player_source_switch_failed,
                                emptySession.targetName,
                            ),
                            error = true,
                        )
                    } else {
                        _toastEvent.tryEmit(str(R.string.detail_no_playable_content))
                    }
                } else if (playerSwitch?.phase == PlayerSwitchPhase.LoadingDetail) {
                    // 第 40 条：新源详情就绪且集号对齐，原地
                    // 重播（进度经 stopForSourceSwitch 的
                    // pending inherit 续上）。
                    playerSwitch?.phase = PlayerSwitchPhase.Replaying
                    applyPlaybackEntry(DetailPlaybackEntry.PlayerSourceSwitch)
                }
            }
        } else {
            if (fallbackLoadingCandidate) {
                if (retryDetailOnce("empty-candidate")) return
                fallbackLoadingCandidate = false
                cancelDetailTimeout()
                loadNextFallbackCandidate()
                return
            }
            handleEmptyDetail(absXml)
        }
    }

    private fun handleEmptyDetail(data: AbsXml?) {
        if (detailSnapshotPending && vodInfo != null) {
            AppLog.i("echo-detail-empty-after-snapshot keep key=$sourceKey id=$vodId")
            return
        }
        if (switchFromSnapshotCandidate) {
            sourceViewModel.invalidateDetail(sourceKey, vodId)
            sourceViewModel.invalidateSearchSnapshot(sourceKey, searchTitle.ifEmpty { vodName })
            switchFromSnapshotCandidate = false
        }
        val msg = data?.msg.orEmpty()
        if (isSourceErrorMsg(msg)) {
            if (rollbackManualSwitch(msg)) return
            if (fallbackToPreviousTarget(msg)) return
            AppLog.i("echo-detail-finish reason=source-msg msg=$msg key=$sourceKey id=$vodId")
            resetEngineState(keepChips = false)
            _toastEvent.tryEmit(msg)
            _finishEvent.tryEmit(Unit)
            return
        }
        if (retryDetailOnce("empty-detail")) return
        if (fallbackActive) {
            fallbackLoadingCandidate = false
            loadNextFallbackCandidate()
        } else {
            AppLog.i("echo-detail-empty key=$sourceKey id=$vodId name=$vodName")
            if (!rollbackManualSwitch()) enterEmpty()
        }
    }

    private fun fallbackToPreviousTarget(reason: String?): Boolean {
        val previous = navStack.pop() ?: return false
        applyTarget(previous)
        if (!reason.isNullOrEmpty()) _toastEvent.tryEmit(reason)
        return true
    }

    fun ensureSourceSearch() {
        if (_sourcesSearching.value) return
        if (_sourceChips.value.size > 1) return
        if (aggregateEntry && vodId.isEmpty() && vodName.isNotBlank()) {
            retryAggregate()
            return
        }
        startSourceSearch()
    }

    private fun retryAggregate() {
        cancelInFlightContent()
        resetEngineState(keepChips = false)
        usedSourceKeys.clear()
        searchTitle = ""
        vodId = ""
        sourceKey = ""
        firstsourceKey = ""
        publishSourceChips()
        _pageState.value = DetailPageState.Loading
        startSourceSearch()
        if (!startFallbackIfNeeded(auto = true)) enterEmpty()
    }

    private fun startSourceSearch() {
        val title = searchTitle.ifEmpty { vodName.trim() }
        if (title.isEmpty()) return
        if (_sourcesSearching.value && searchTitle == title) return
        if (_sourcesSearching.value) {
            searchJob?.cancel()
            sourceViewModel.cancelSearch()
        }
        searchTitle = title
        searchToken = SEARCH_SEQ.incrementAndGet()
        val myToken = searchToken
        val tokenStr = "detail_$myToken"
        val home = ApiConfig.get().homeSourceBean()
        val sources = ApiConfig.get().getSourceBeanList()
            .filter { it.isSearchable() }
            .sortedBy { it.key != home.key }
        _sourcesSearching.value = sources.isNotEmpty()
        if (sources.isEmpty()) return
        searchJob = viewModelScope.launch {
            val finished = withTimeoutOrNull(SOURCE_SEARCH_GLOBAL_TIMEOUT_MS) {
                coroutineScope {
                    sources.map { bean ->
                        async {
                            semaphore.withPermit {
                                val done = CompletableDeferred<Unit>()
                                pendingSearchDone.put(bean.key.orEmpty(), done)?.complete(Unit)
                                try {
                                    val completed = withTimeoutOrNull(SOURCE_SEARCH_TIMEOUT_MS) {
                                        sourceViewModel.getSearch(bean.key, title, tokenStr)
                                        done.await()
                                    }
                                    if (completed == null) sourceViewModel.cancelSearch(bean.key)
                                } finally {
                                    pendingSearchDone.remove(bean.key.orEmpty(), done)
                                }
                            }
                        }
                    }.awaitAll()
                }
            }
            if (finished == null && tokenStr == currentTokenStr()) {
                sourceViewModel.cancelSearch()
            }
            if (tokenStr == currentTokenStr()) {
                _sourcesSearching.value = false
                if (fallbackActive && fallbackAutoSwitch && !fallbackLoadingCandidate) loadNextFallbackCandidate()
            }
        }
    }

    private fun onSearchResult(data: AbsXml?) {
        val info = data ?: return
        if (info.searchToken != currentTokenStr()) return
        pendingSearchDone.remove(info.sourceKey.orEmpty())?.complete(Unit)
        val videos = info.movie?.videoList.orEmpty()
        val matched = videos.filter {
            !it.id.isNullOrEmpty() && TitleMatcher.matches(searchTitle, it.name)
        }
        if (!info.fromSnapshot) {
            // 新鲜结果替换同源快照候选，避免旧 id/旧备注残留成重复站源。
            val staleKeys = snapshotCandidateKeys.filter { it.startsWith(info.sourceKey.orEmpty() + "|") }
            if (staleKeys.isNotEmpty()) {
                synchronized(fallbackCandidates) {
                    fallbackCandidates.removeAll { candidateKey(it) in staleKeys }
                }
                candidateKeys.removeAll(staleKeys.toSet())
                snapshotCandidateKeys.removeAll(staleKeys.toSet())
            }
        }
        val fresh = matched.filter { candidateKeys.add(candidateKey(it)) }
        if (info.fromSnapshot) {
            fresh.forEach { snapshotCandidateKeys.add(candidateKey(it)) }
        }
        if (fresh.isNotEmpty() || !info.fromSnapshot) {
            synchronized(fallbackCandidates) { fallbackCandidates.addAll(fresh) }
            publishSourceChips()
            if (fallbackActive && fallbackAutoSwitch && !fallbackLoadingCandidate) loadNextFallbackCandidate()
        }
    }

    private fun currentTokenStr(): String = "detail_$searchToken"

    private fun publishSourceChips() {
        val candidates = synchronized(fallbackCandidates) { fallbackCandidates.toList() }
        val chips = candidates.map { video ->
            val key = video.sourceKey.orEmpty()
            SourceChip(
                key = key,
                name = ApiConfig.get().getSource(key)?.name ?: key,
                id = video.id.orEmpty(),
                title = video.name,
                pic = video.pic,
                note = video.note,
                year = video.year,
                current = key == sourceKey && video.id.orEmpty() == vodId,
            )
        }
        val withCurrent = if (sourceKey.isNotEmpty() && chips.none { it.current }) {
            val info = vodInfo
            listOf(
                SourceChip(
                    key = sourceKey,
                    name = ApiConfig.get().getSource(sourceKey)?.name ?: sourceKey,
                    id = vodId,
                    title = info?.name ?: vodName,
                    pic = info?.pic ?: vodPicture,
                    note = info?.note,
                    year = info?.year ?: 0,
                    current = true,
                ),
            ) + chips
        } else {
            chips
        }
        _sourceChips.value = withCurrent.sortedByDescending { it.current }
    }

    fun candidateForKey(key: String): Movie.Video? = candidateFor(key, "")

    fun candidateFor(key: String, id: String): Movie.Video? =
        synchronized(fallbackCandidates) {
            if (id.isNotEmpty()) {
                fallbackCandidates.firstOrNull { it.sourceKey == key && it.id.orEmpty() == id }
            } else {
                fallbackCandidates.firstOrNull {
                    it.sourceKey == key && !(it.sourceKey == sourceKey && it.id.orEmpty() == vodId)
                } ?: fallbackCandidates.firstOrNull { it.sourceKey == key }
            }
        }

    fun switchSource(video: Movie.Video, fromPlayer: Boolean = false) {
        if (playerSwitch != null && !fromPlayer) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        switchFromSnapshotCandidate = candidateKey(video) in snapshotCandidateKeys
        stopPlaybackForSwitch()
        captureFallbackEpisode()
        detailRetryTarget = null
        usedSourceKeys.add(video.sourceKey.orEmpty())
        vodName = video.name ?: vodName
        vodPicture = video.pic ?: vodPicture
        resetEngineState(keepChips = true)
        loadDetail(video.id.orEmpty(), video.sourceKey.orEmpty())
    }

    private fun stopPlaybackForSwitch() {
        val info = vodInfo ?: return
        if (switchSnapshot == null) {
            switchSnapshot = SwitchSnapshot(
                info,
                vodId,
                sourceKey,
                firstsourceKey,
                vodName,
                vodPicture,
                wasPlaying = _fullScreen.value,
            )
        }
        sendCommand(PlaybackCommand.StopForSourceSwitch(str(R.string.detail_switching_source)))
    }

    private fun rollbackManualSwitch(reason: String? = null): Boolean {
        val session = playerSwitch
        if (session != null) {
            val message = if (reason.isNullOrEmpty()) {
                str(R.string.player_source_switch_failed, session.targetName)
            } else {
                str(R.string.detail_switch_failed_reason, reason)
            }
            return rollbackPlayerSwitch(session, message, error = true)
        }
        val snapshot = switchSnapshot ?: return false
        if (snapshot.vodInfo.seriesMap?.get(snapshot.vodInfo.playFlag).isNullOrEmpty()) return false
        switchSnapshot = null
        nextDetailRequestToken()
        publishVodInfo(snapshot.vodInfo)
        vodId = snapshot.vodId
        sourceKey = snapshot.sourceKey
        firstsourceKey = snapshot.firstsourceKey
        vodName = snapshot.vodName
        vodPicture = snapshot.vodPicture
        resetEngineState(keepChips = true)
        _toastEvent.tryEmit(
            if (reason.isNullOrEmpty()) {
                str(R.string.detail_switch_failed)
            } else {
                str(R.string.detail_switch_failed_reason, reason)
            },
        )
        _pageState.value = DetailPageState.Ready
        bumpRevision()
        applyPlaybackEntry(DetailPlaybackEntry.SwitchRollback, resumable = snapshot.wasPlaying)
        return true
    }

    private fun enterEmpty(msg: String? = null) {
        clearPlayerSwitchSession()
        sendCommand(PlaybackCommand.ClearSourceSwitchTip)
        AppLog.i("echo-detail-empty-state msg=$msg key=$sourceKey id=$vodId")
        _pageState.value = DetailPageState.Empty(msg)
    }

    fun startFallbackAfterLinesExhausted(): Boolean {
        // 第 40 条：换源重播线路耗尽不走自动换站，回退旧源。
        if (playerSwitch != null) {
            onPlayerSwitchTerminalError()
            return true
        }
        if (detailSnapshotPending && !detailSnapshotForceRetried && vodId.isNotEmpty()) {
            detailSnapshotForceRetried = true
            detailSnapshotPending = false
            AppLog.i("echo-detail-snapshot-play-fail force-refresh key=$sourceKey id=$vodId")
            loadDetail(vodId, sourceKey, force = true)
            return true
        }
        return startFallbackIfNeeded(auto = true, fromLinesExhausted = true)
    }

    private fun startFallbackIfNeeded(auto: Boolean, fromLinesExhausted: Boolean = false): Boolean {
        val currentSource = ApiConfig.get().getSource(sourceKey)
        if (currentSource != null && !currentSource.isChangeable()) return false
        if (fallbackActive) return true
        val title = (if (vodInfo?.name.isNullOrEmpty()) vodName else vodInfo?.name).orEmpty().trim()
        if (title.isEmpty()) return false
        fallbackKeepCurrentDetail = fromLinesExhausted && vodInfo != null && !vodInfo?.seriesMap.isNullOrEmpty()
        captureFallbackEpisode()
        searchTitle = title
        usedSourceKeys.add(sourceKey)
        fallbackActive = true
        fallbackAutoSwitch = auto
        triedKeys.add(candidateKey(sourceKey, vodId))
        loadNextFallbackCandidate()
        return fallbackActive
    }

    private fun loadNextFallbackCandidate() {
        while (true) {
            val video = synchronized(fallbackCandidates) {
                fallbackCandidates.firstOrNull {
                    isAutoSwitchable(it.sourceKey.orEmpty()) &&
                        !usedSourceKeys.contains(it.sourceKey) &&
                        !triedKeys.contains(candidateKey(it)) &&
                        !(it.sourceKey == sourceKey && it.id.orEmpty() == vodId)
                }
            } ?: break
            val cKey = candidateKey(video)
            if (usedSourceKeys.contains(video.sourceKey) || !triedKeys.add(cKey)) continue
            fallbackLoadingCandidate = true
            fallbackActive = true
            fallbackAutoSwitch = true
            usedSourceKeys.add(video.sourceKey.orEmpty())
            vodName = video.name ?: vodName
            vodPicture = video.pic ?: vodPicture
            scheduleDetailTimeout()
            loadDetailInternal(video.id.orEmpty(), video.sourceKey.orEmpty(), detailRequestToken)
            publishSourceChips()
            return
        }
        publishSourceChips()
        if (!_sourcesSearching.value) finishFallbackWithoutResult()
    }

    private fun isAutoSwitchable(key: String): Boolean {
        if (key.isEmpty()) return false
        val source = ApiConfig.get().getSource(key) ?: return false
        return source.isChangeable()
    }

    private fun loadDetailInternal(vid: String, key: String, requestToken: Int) {
        vodId = vid
        sourceKey = key
        firstsourceKey = key
        refreshCollectState(sourceKey, vodId)
        sourceViewModel.getDetail(sourceKey, vodId, true, requestToken)
    }

    private fun finishFallbackWithoutResult() {
        val keep = fallbackKeepCurrentDetail
        resetEngineState(keepChips = true)
        if (!keep && rollbackManualSwitch()) return
        if (!keep && _pageState.value != DetailPageState.Ready) {
            enterEmpty()
        }
    }

    private fun scheduleDetailTimeout() {
        if (detailTimeoutScheduled) return
        detailTimeoutScheduled = true
        detailTimeoutJob = viewModelScope.launch {
            delay(DETAIL_FALLBACK_DETAIL_TIMEOUT_MS)
            detailTimeoutScheduled = false
            if (fallbackLoadingCandidate) {
                fallbackLoadingCandidate = false
                sourceViewModel.cancelDetail()
                loadNextFallbackCandidate()
            }
        }
    }

    private fun cancelDetailTimeout() {
        detailTimeoutScheduled = false
        detailTimeoutJob?.cancel()
        detailTimeoutJob = null
        detailRetryJob?.cancel()
        detailRetryJob = null
    }

    private fun captureFallbackEpisode() {
        val info = vodInfo
        fallbackEpisode = null
        fallbackEpisodeIndex = -1
        detailSnapshotPending = false
        detailSnapshotForceRetried = false
        pendingFreshDetail = null
        pendingFreshJob?.cancel()
        pendingFreshJob = null
        snapshotCandidateKeys.clear()
        switchFromSnapshotCandidate = false
        if (info?.seriesMap == null || info.playFlag.isNullOrEmpty()) return
        val list = info.seriesMap?.get(info.playFlag) ?: return
        if (list.isEmpty()) return
        fallbackEpisodeIndex = info.playIndex.coerceIn(0, list.size - 1)
        fallbackEpisode = list[fallbackEpisodeIndex]
    }

    private fun restoredSelection(info: VodInfo): Pair<String?, Int> {
        val episode = fallbackEpisode
        if (episode == null || fallbackEpisodeIndex < 0 || info.seriesMap == null) {
            return info.playFlag to info.playIndex
        }
        val preferredFlag = info.playFlag
        val preferredList = info.seriesMap?.get(preferredFlag)
        var matched = findMatchingEpisodeIndex(episode, preferredList)
        if (matched >= 0) {
            return preferredFlag to matched
        }
        for (flag in info.seriesFlags.orEmpty()) {
            if (flag.name.isNullOrEmpty() || flag.name == preferredFlag) continue
            matched = findMatchingEpisodeIndex(episode, info.seriesMap?.get(flag.name))
            if (matched >= 0) {
                return flag.name to matched
            }
        }
        if (preferredList != null && preferredList.isNotEmpty()) {
            return preferredFlag to fallbackEpisodeIndex.coerceIn(0, preferredList.size - 1)
        }
        return preferredFlag to info.playIndex
    }

    private fun resetEngineState(keepChips: Boolean) {
        fallbackActive = false
        fallbackAutoSwitch = false
        fallbackKeepCurrentDetail = false
        fallbackLoadingCandidate = false
        detailTimeoutScheduled = false
        cancelDetailTimeout()
        triedKeys.clear()
        if (!keepChips) {
            synchronized(fallbackCandidates) { fallbackCandidates.clear() }
            candidateKeys.clear()
        }
        publishSourceChips()
    }

    fun destroyEngine() {
        playerSwitchWatchdog?.cancel()
        playerSwitch = null
        cancelDetailTimeout()
        sourceViewModel.cancelDetail()
        sourceViewModel.cancelSearch()
        Thunder.cancelPendingParse()
    }

    private fun candidateKey(video: Movie.Video): String =
        (video.sourceKey ?: "") + "|" + (video.id ?: "")

    private fun candidateKey(key: String, id: String): String = "$key|$id"

    fun onEpisodeClick(position: Int) {
        lastSelectionInteractionAt = System.currentTimeMillis()
        val info = vodInfo ?: return
        val list = info.seriesMap?.get(info.playFlag) ?: return
        if (position < 0 || position >= list.size) return
        if (position != manualLineSwitchTargetIndex) manualLineSwitchPending = false
        commitVodInfo(info.copy(playIndex = position))
        onPlayRequested(DetailPlaybackEntry.Episode)
    }

    fun onFlagClick(flagName: String) {
        if (playerSwitch != null) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        lastSelectionInteractionAt = System.currentTimeMillis()
        val info = vodInfo ?: return
        if (info.playFlag == flagName) return
        val oldList = info.seriesMap?.get(info.playFlag)
        val currentIndex = info.playIndex.coerceAtLeast(0)
        val currentSeries = oldList?.getOrNull(currentIndex)
        val newList = info.seriesMap?.get(flagName)
        val newIndex = if (newList != null && newList.isNotEmpty()) {
            findSameEpisodeIndex(currentSeries, newList, currentIndex)
        } else {
            info.playIndex
        }
        manualLineSwitchPending = true
        manualLineSwitchTargetIndex = newIndex
        _qualityOptions.value = emptyList()
        _qualitySelected.value = 0
        commitVodInfo(info.copy(playFlag = flagName, playIndex = newIndex))
    }

    fun toggleReverse() {
        if (playerSwitch != null) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        val info = vodInfo ?: return
        val list = info.seriesMap?.get(info.playFlag) ?: return
        if (list.size <= 1) return
        info.reverse()
        commitVodInfo(info.copy(reverseSort = !info.reverseSort, playIndex = (list.size - 1) - info.playIndex))
    }

    fun toggleCollect() {
        val info = vodInfo ?: return
        val key = sourceKey
        if (_collected.value) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    AppGraph.collectRepository.deleteVodCollect(key, info)
                } catch (th: Throwable) {
                    AppLog.e("DetailViewModel", "collect delete failed: " + th, th)
                }
            }
            _toastEvent.tryEmit(str(R.string.toast_removed_from_collect))
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    AppGraph.collectRepository.insertVodCollect(key, info)
                } catch (th: Throwable) {
                    AppLog.e("DetailViewModel", "collect insert failed: " + th, th)
                }
            }
            _toastEvent.tryEmit(str(R.string.toast_added_to_collect))
        }
        _collected.value = !_collected.value
    }

    fun saveFollow(days: Set<Int>, hour: Int) {
        val info = vodInfo ?: return
        val key = sourceKey
        val vid = vodId
        viewModelScope.launch(Dispatchers.IO) {
            try {
                AppGraph.followRepository.upsert(key, info, days, hour)
                // Trakt 同步（已连接且开关开才动作，内部判断；失败静默不影响本地追更）。
                TraktApi.onFollowSaved(key, info.id, info.name, info.year)
                val record = AppGraph.followRepository.find(key, vid)
                withContext(Dispatchers.Main) { _follow.value = record }
            } catch (th: Throwable) {
                AppLog.e("DetailViewModel", "follow save failed: " + th, th)
            }
        }
        _toastEvent.tryEmit(str(R.string.toast_follow_saved))
    }

    private fun updateQualityOptions(result: org.json.JSONObject?) {
        val options = PlayUrlOptions.names(result?.opt("url"))
        if (options == _qualityOptions.value) return
        _qualityOptions.value = options
        _qualitySelected.value = 0
    }

    fun switchQuality(position: Int) {
        if (playerSwitch != null) return
        sendCommand(PlaybackCommand.SelectQuality(position))
    }

    fun onQualitySelectionAccepted(position: Int) {
        _qualitySelected.value = position
    }

    private fun sendCommand(command: PlaybackCommand) {
        playbackCommandChannel.trySend(command)
    }

    private fun observeUiEvents() {
        viewModelScope.launch {
            UiEvents.changes.collect { change ->
                if (change is UiChange.PlaybackStarted) onPlaybackStarted()
            }
        }
    }

    private fun onPlaybackStarted() {
        // 第 40 条：新源位置真正推进（PlaybackStarted）才算
        // 切换成功，清快照 + 成功 Snackbar 续播点。
        val session = playerSwitch
        if (session != null && session.phase == PlayerSwitchPhase.Replaying) {
            val playing = PlaybackService.peek()?.controller()?.vod()
            if (playing != null && playing.id == session.targetId &&
                playing.sourceKey == session.targetSourceKey
            ) {
                val name = if (session.targetFlag != null) {
                    playing.playFlag ?: session.targetName
                } else {
                    session.targetName
                }
                clearPlayerSwitchSession()
                switchSnapshot = null
                PlatformToast.showSuccess(
                    str(
                        R.string.player_source_switched,
                        name,
                        PlayerTime.stringForTime(session.resumePositionMs.toInt()),
                    ),
                )
            }
        }
        val info = vodInfo ?: return
        val playing = PlaybackService.peek()?.controller()?.vod() ?: return
        if (playing.id != info.id || playing.sourceKey != info.sourceKey) return
        if (playing.playFlag != info.playFlag || playing.playIndex != info.playIndex) return
        val controller = PlaybackService.peek()?.controller() ?: return
        if (!controller.isSameStartedContent()) return
        AppLog.i("echo-history insert on playback-started key=" + sourceKey + "|" + vodId)
        insertVod()
    }

    suspend fun isVideoCollected(video: Movie.Video): Boolean = withContext(Dispatchers.IO) {
        AppGraph.collectRepository.isVodCollect(video.sourceKey, video.id)
    }

    fun toggleVideoCollect(video: Movie.Video, toCollect: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (toCollect) {
                AppGraph.collectRepository.insertVodCollect(video.sourceKey, toVodInfo(video))
            } else {
                AppGraph.collectRepository.deleteVodCollect(video.sourceKey, toVodInfo(video))
            }
        }
    }

    private fun syncPlayingVodInfo(playing: VodInfo) {
        val info = vodInfo ?: return
        if (playing.id != info.id || playing.sourceKey != info.sourceKey) return
        val newFlag = playing.playFlag
        if (newFlag.isNullOrEmpty() || info.seriesMap?.containsKey(newFlag) != true) return
        val newList = info.seriesMap?.get(newFlag) ?: return
        if (newList.isEmpty()) return
        val playingList = playing.seriesMap?.get(newFlag)
        val playingSeries = playingList?.getOrNull(playing.playIndex.coerceIn(0, playingList.size - 1))
        val newIndex = findSameEpisodeIndex(playingSeries, newList, playing.playIndex)
        val cfg = playing.playerCfg ?: info.playerCfg
        commitVodInfo(
            info.copy(
                playFlag = newFlag,
                playIndex = newIndex,
                playerCfg = cfg,
                playNote = playNoteOf(info, newFlag, newIndex),
            ),
        )
        AppLog.i("echo-detail sync -> $newFlag/$newIndex")
    }

    private fun insertVod() {
        val info = vodInfo ?: return
        EpisodeTotals.putFromVod(info)
        HistoryWriter.write(firstsourceKey, info.copy(playNote = playNoteOf(info, info.playFlag, info.playIndex)))
    }

    private fun playNoteOf(info: VodInfo, flag: String?, index: Int): String {
        return try {
            info.seriesMap?.get(flag)?.get(index)?.name ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    fun preparePlaySession(): PlaybackSession? {
        val info = vodInfo ?: return null
        val list = info.seriesMap?.get(info.playFlag) ?: return null
        if (list.isEmpty()) return null
        val preview = info.copy(
            playNote = playNoteOf(info, info.playFlag, info.playIndex),
            seriesFlags = copySeriesFlags(info.seriesFlags),
            seriesMap = copySeriesMap(info.seriesMap),
        )
        return PlaybackSession(preview, sourceKey, consumeManualLineSwitch())
    }

    private fun copySeriesFlags(flags: ArrayList<VodInfo.VodSeriesFlag>?): ArrayList<VodInfo.VodSeriesFlag>? {
        if (flags == null) return null
        val copy = ArrayList<VodInfo.VodSeriesFlag>(flags.size)
        for (flag in flags) {
            copy.add(VodInfo.VodSeriesFlag(flag.name))
        }
        return copy
    }

    private fun copySeriesMap(
        map: LinkedHashMap<String?, MutableList<VodInfo.VodSeries>>?,
    ): LinkedHashMap<String?, MutableList<VodInfo.VodSeries>>? {
        if (map == null) return null
        val copy = LinkedHashMap<String?, MutableList<VodInfo.VodSeries>>()
        for ((flag, list) in map) {
            val items = ArrayList<VodInfo.VodSeries>(list.size)
            for (series in list) {
                items.add(VodInfo.VodSeries(series.name, series.url))
            }
            copy[flag] = items
        }
        return copy
    }

    private fun findSameEpisodeIndex(current: VodInfo.VodSeries?, target: List<VodInfo.VodSeries>, fallback: Int): Int {
        if (target.isEmpty()) return 0
        if (target.size == 1) return 0
        if (current == null || current.name.isNullOrBlank()) {
            return fallback.coerceIn(0, target.size - 1)
        }
        val currentEpisode = extractEpisodeNumber(current.name)
        var matched = -1
        var best = 0
        target.forEachIndexed { i, series ->
            val score = episodeMatchScore(current.name, currentEpisode, series.name)
            if (score > best) {
                best = score
                matched = i
            }
        }
        return if (matched >= 0) matched else fallback.coerceIn(0, target.size - 1)
    }

    private fun findMatchingEpisodeIndex(current: VodInfo.VodSeries?, target: List<VodInfo.VodSeries>?): Int {
        if (target.isNullOrEmpty()) return -1
        if (target.size == 1) return 0
        if (current == null || current.name.isNullOrBlank()) return -1
        val currentEpisode = extractEpisodeNumber(current.name)
        var matched = -1
        var best = 0
        target.forEachIndexed { i, series ->
            val score = episodeMatchScore(current.name, currentEpisode, series.name)
            if (score > best) {
                best = score
                matched = i
            }
        }
        return matched
    }

    private fun episodeMatchScore(currentName: String?, currentEpisode: Int, targetName: String?): Int =
        EpisodeMatcher.episodeMatchScore(currentName, currentEpisode, targetName)

    private fun extractEpisodeNumber(name: String?): Int = EpisodeMatcher.extractEpisodeNumber(name)

    override fun onCleared() {
        destroyEngine()
        super.onCleared()
    }

    // ---- 第 40 条播放器内换源 ----

    private fun capturePositionMs(): Long =
        PlaybackService.peek()?.controller()?.currentPositionMs() ?: 0L

    private fun episodeLabel(series: VodInfo.VodSeries?, index: Int): String =
        series?.name?.takeIf { it.isNotBlank() }
            ?: str(R.string.history_episode_num, index + 1)

    private fun beginPlayerSwitch(session: PlayerSwitchSession) {
        playerSwitch = session
        switchSnapshot = session.snapshot
        sendCommand(PlaybackCommand.SetSourceSwitching(true))
        playerSwitchWatchdog?.cancel()
        // 看门狗：成功信号（位置推进）迟迟不来（如起播后
        // 立刻暂停）时静默清会话，不永久挡选集/播放请求；
        // 正常解析/播放终局失败远早于此走回退。
        playerSwitchWatchdog = viewModelScope.launch {
            delay(PLAYER_SWITCH_WATCHDOG_MS)
            if (playerSwitch === session) {
                AppLog.i("echo-player-switch watchdog clear target=" + session.targetName)
                clearPlayerSwitchSession()
                switchSnapshot = null
            }
        }
    }

    private fun clearPlayerSwitchSession() {
        if (playerSwitch == null) return
        playerSwitch = null
        playerSwitchWatchdog?.cancel()
        playerSwitchWatchdog = null
        sendCommand(PlaybackCommand.SetSourceSwitching(false))
    }

    /**
     * 回退旧源原地重播：恢复快照详情/源标识，作废在途
     * 详情请求与解析，playSignal 重播旧集（进度走旧源
     * 已保存进度，即切换前续播点）。
     */
    private fun rollbackPlayerSwitch(
        session: PlayerSwitchSession,
        message: String?,
        error: Boolean,
    ): Boolean {
        if (playerSwitch !== session) return false
        clearPlayerSwitchSession()
        val snapshot = session.snapshot
        nextDetailRequestToken()
        sourceViewModel.cancelDetail()
        Thunder.cancelPendingParse()
        publishVodInfo(snapshot.vodInfo)
        vodId = snapshot.vodId
        sourceKey = snapshot.sourceKey
        firstsourceKey = snapshot.firstsourceKey
        vodName = snapshot.vodName
        vodPicture = snapshot.vodPicture
        switchSnapshot = null
        resetEngineState(keepChips = true)
        _pageState.value = DetailPageState.Ready
        bumpRevision()
        if (!message.isNullOrEmpty()) {
            if (error) PlatformToast.showError(message) else PlatformToast.show(message)
        }
        applyPlaybackEntry(DetailPlaybackEntry.PlayerSourceSwitch)
        return true
    }

    /** 播放器内切线路：严格集号对齐，缺集报错不切换。 */
    fun playerSwitchFlag(flagName: String) {
        if (playerSwitch != null) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        lastSelectionInteractionAt = System.currentTimeMillis()
        val info = vodInfo ?: return
        if (info.playFlag == flagName) return
        val oldList = info.seriesMap?.get(info.playFlag)
        val currentIndex = info.playIndex.coerceAtLeast(0)
        val currentSeries = oldList?.getOrNull(currentIndex)
        val newIndex = EpisodeMatcher.strictSameEpisodeIndex(
            currentSeries,
            currentIndex,
            oldList?.size ?: 0,
            info.seriesMap?.get(flagName),
        )
        if (newIndex < 0) {
            PlatformToast.showError(
                str(
                    R.string.player_source_missing_episode,
                    flagName,
                    episodeLabel(currentSeries, currentIndex),
                ),
            )
            return
        }
        val snapshot = SwitchSnapshot(
            info, vodId, sourceKey, firstsourceKey, vodName, vodPicture,
            wasPlaying = true,
        )
        beginPlayerSwitch(
            PlayerSwitchSession(
                targetName = flagName,
                targetSourceKey = sourceKey,
                targetId = vodId,
                targetFlag = flagName,
                resumePositionMs = capturePositionMs(),
                episodeSeries = currentSeries,
                episodeIndex = currentIndex,
                episodeCount = oldList?.size ?: 0,
                snapshot = snapshot,
                phase = PlayerSwitchPhase.Replaying,
            ),
        )
        manualLineSwitchPending = true
        manualLineSwitchTargetIndex = newIndex
        _qualityOptions.value = emptyList()
        _qualitySelected.value = 0
        commitVodInfo(info.copy(playFlag = flagName, playIndex = newIndex))
        applyPlaybackEntry(DetailPlaybackEntry.PlayerSourceSwitch)
    }

    /** 播放器内切站源：复用详情换源链（停播/进度继承/详情加载）。 */
    fun playerSwitchSource(key: String, id: String) {
        if (playerSwitch != null) {
            PlatformToast.show(str(R.string.detail_switching_source))
            return
        }
        val video = candidateFor(key, id) ?: return
        val info = vodInfo ?: return
        lastSelectionInteractionAt = System.currentTimeMillis()
        val oldList = info.seriesMap?.get(info.playFlag)
        val currentIndex = info.playIndex.coerceAtLeast(0)
        val snapshot = SwitchSnapshot(
            info, vodId, sourceKey, firstsourceKey, vodName, vodPicture,
            wasPlaying = true,
        )
        beginPlayerSwitch(
            PlayerSwitchSession(
                targetName = ApiConfig.get().getSource(video.sourceKey)?.name
                    ?: video.sourceKey.orEmpty(),
                targetSourceKey = video.sourceKey.orEmpty(),
                targetId = video.id.orEmpty(),
                targetFlag = null,
                resumePositionMs = capturePositionMs(),
                episodeSeries = oldList?.getOrNull(currentIndex),
                episodeIndex = currentIndex,
                episodeCount = oldList?.size ?: 0,
                snapshot = snapshot,
                phase = PlayerSwitchPhase.LoadingDetail,
            ),
        )
        switchSource(video, fromPlayer = true)
    }

    /** 切换中取消：回退旧源继续播。 */
    fun cancelPlayerSourceSwitch() {
        val session = playerSwitch ?: return
        rollbackPlayerSwitch(
            session,
            str(R.string.player_source_switch_cancelled),
            error = false,
        )
    }

    /**
     * 解析/播放终局失败（重试与换线耗尽、解析终局错误）：
     * 换源重播中则回退旧源 + 报错提示，返回 true 已处理。
     */
    fun onPlayerSwitchTerminalError(): Boolean {
        val session = playerSwitch ?: return false
        if (session.phase != PlayerSwitchPhase.Replaying) return false
        return rollbackPlayerSwitch(
            session,
            str(R.string.player_source_switch_failed, session.targetName),
            error = true,
        )
    }

    companion object {
        private val SEARCH_SEQ = java.util.concurrent.atomic.AtomicInteger(0)

        private const val DETAIL_FALLBACK_DETAIL_TIMEOUT_MS = 6000L
        private const val DETAIL_RETRY_DELAY_MS = 700L
        private const val FRESH_DETAIL_DEFER_MS = 1200L
        private const val SOURCE_SEARCH_TIMEOUT_MS = 12_000L
        private const val SOURCE_SEARCH_GLOBAL_TIMEOUT_MS = 35_000L
        // 详情全源搜索并发：原 6 在源多时波次过多（60 源 = 10 波），35s 全局超时
        // 会截断尚未启动的源。12 仍低于搜索页并发下限 16（默认 32），控制与播放的
        // 网络/CPU 争抢；每源只发一次请求，单源站压力不随并发变化。
        private const val SOURCE_SEARCH_CONCURRENCY = 12
        private const val PLAYER_SWITCH_WATCHDOG_MS = 90_000L

        private const val SOURCE_EMPTY_MSG = "数据列表" // i18n: keep(源错误消息判据值,只比较不展示)

        internal fun isSourceErrorMsg(msg: String?): Boolean =
            !msg.isNullOrEmpty() && msg != SOURCE_EMPTY_MSG
    }
}
