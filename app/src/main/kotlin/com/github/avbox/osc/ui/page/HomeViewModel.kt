package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.R
import com.github.avbox.osc.boot.AppBootstrap
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.api.SortAdjuster
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.bean.AbsSortXml
import com.github.avbox.osc.bean.AbsXml
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.PlaybackProgress
import com.github.avbox.osc.sourcedata.SourceRuntimeState
import com.github.avbox.osc.sourcedata.SourceQueries
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.osc.util.AppContextHolder
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.LanguageManager
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.ui.components.toVodInfo
import com.github.avbox.osc.ui.settings.UiSettingsUi
import com.github.avbox.osc.ui.settings.toUi
import kotlinx.coroutines.withContext

class HomeViewModel : ViewModel(), TmdbPosterCache {

    override fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedPoster(name, year, altName)

    override fun tmdbCachedLogo(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedLogo(name, year, altName)

    override suspend fun tmdbResolveLogo(name: String?, year: Int, altName: String?): String =
        TmdbPoster.resolveLogo(name, year, altName)

    override fun tmdbCachedRating(name: String?, year: Int, altName: String?): Double =
        TmdbPoster.cachedDetail(name, year, altName)?.rating ?: 0.0

    override suspend fun tmdbResolveRating(name: String?, year: Int, altName: String?): Double =
        TmdbPoster.resolveDetail(name, year, altName)?.rating ?: 0.0

    private fun str(resId: Int, vararg args: Any): String {
        val context = AppContextHolder.context() ?: return ""
        return LanguageManager.localized(context).getString(resId, *args)
    }

    data class Rec(val state: HomePartitionState, val videos: List<Movie.Video>)

    /**
     * 继续观看条目（偏差第 6 条）：真实播放记录 + 单集进度
     * 明细。percent/durationMs 来自 PlaybackProgress 落盘
     * （旧记录可能无明细，percent=null）；看到位置与剩余
     * 时长由百分比×时长推导，精度到百分比。
     */
    data class ContinueItem(
        val info: VodInfo,
        val percent: Int?,
        val durationMs: Int,
    ) {
        val positionMs: Int
            get() = if (percent != null && durationMs > 0) {
                (durationMs.toLong() * percent / 100).toInt()
            } else {
                0
            }
        val remainingMs: Int
            get() = if (durationMs > 0) (durationMs - positionMs).coerceAtLeast(0) else 0
    }

    companion object {
        const val HERO_VIDEO_COUNT = 5

        /** 继续观看横滑行展示上限。 */
        const val CONTINUE_WATCHING_LIMIT = 10

        /** 观察记录数（多于展示上限，供滤掉已看完条目）。 */
        const val CONTINUE_OBSERVE_LIMIT = 30

        /**
         * 继续观看派生：已看完（percent>=100）不进继续观看；
         * 无进度明细的记录保留（集数语义仍可续播）；保持
         * 记录原序（最近观看在前），截断到展示上限。
         */
        fun deriveContinueWatching(
            records: List<VodInfo>,
            details: Map<String, PlaybackProgress.ProgressDetail>,
            limit: Int = CONTINUE_WATCHING_LIMIT,
        ): List<ContinueItem> = records
            .map { info ->
                val detail = details[PlaybackProgress.key(info.sourceKey, info.id)]
                ContinueItem(info, detail?.percent, detail?.durationMs ?: 0)
            }
            .filter { (it.percent ?: 0) < 100 }
            .take(limit)
    }

    private val _currentSource = MutableStateFlow<SourceBean?>(null)

    val uiSettings: StateFlow<UiSettingsUi> = UiSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiSettingsStore.current.toUi())

    val currentSource = _currentSource.asStateFlow()
    private val _sources = MutableStateFlow<List<SourceBean>>(emptyList())
    val sources = _sources.asStateFlow()
    private val _subscribeItems = MutableStateFlow<List<SubscribeSource>>(emptyList())
    val subscribeItems = _subscribeItems.asStateFlow()
    private val _activeSubscribeIndex = MutableStateFlow(-1)
    val activeSubscribeIndex = _activeSubscribeIndex.asStateFlow()
    private val _allSorts = MutableStateFlow<List<MovieSort.SortData>>(emptyList())
    val allSorts = _allSorts.asStateFlow()
    private val _sorts = MutableStateFlow<List<MovieSort.SortData>>(emptyList())
    val sorts = _sorts.asStateFlow()
    private val _rec = MutableStateFlow(Rec(HomePartitionState.Loading, emptyList()))
    val rec = _rec.asStateFlow()
    private val _partitions = MutableStateFlow<List<HomePartitionUi>>(emptyList())
    val partitions = _partitions.asStateFlow()

    /**
     * 首页分类选中段（偏差第 4 条）：null=「推荐」段，
     * 非 null=站点分类 id，内容在首页内切换不跳页。
     * 切站点/配置 reload 回「推荐」。
     */
    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    fun selectCategory(sortId: String?) {
        _selectedCategoryId.value = sortId
    }

    private val _continueWatching = MutableStateFlow<List<ContinueItem>>(emptyList())
    val continueWatching = _continueWatching.asStateFlow()

    private val _pageLoading = MutableStateFlow(true)
    val pageLoading = _pageLoading.asStateFlow()
    private val sortsLoaded = MutableStateFlow(false)
    private val bootReady = MutableStateFlow(false)
    private val _pageErrorEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val pageErrorEvents: SharedFlow<String> = _pageErrorEvents.asSharedFlow()

    private val _sortLoadFailed = MutableStateFlow(false)
    val sortLoadFailed = _sortLoadFailed.asStateFlow()
    private var sortRetried = false
    private val listRetried = HashSet<String>()

    private val scope = viewModelScope
    private val sortViewModel = SourceQueries.create()
    private val actionViewModel = SourceQueries.create()
    private val recViewModel = SourceQueries.create()
    private val loaders = HashMap<String, PartitionLoader>()
    private val loadSemaphore = Semaphore(2)
    private var loadGeneration = 0
    private var loadingSourceKey: String? = null
    private var configReloading = false
    private var watchdogJob: Job? = null


    var defaultLiveLaunched = false
        private set

    var lastBackTime = 0L
        private set

    fun markDefaultLiveLaunched() {
        defaultLiveLaunched = true
    }

    fun onBackPressedOnce(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastBackTime < 2000) return true
        lastBackTime = now
        return false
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

    private val _actionMessages = MutableSharedFlow<String>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val actionMessages: SharedFlow<String> = _actionMessages.asSharedFlow()

    init {
        scope.launch { sortViewModel.sortResult.flow.collect { onSortResult(it) } }
        scope.launch { recViewModel.sortResult.flow.collect { onRecResult(it) } }
        scope.launch {
            actionViewModel.actionResult.flow.collect { json ->
                val msg = json?.optString("msg").orEmpty()
                if (msg.isNotEmpty()) _actionMessages.tryEmit(msg)
            }
        }
        scope.launch {
            AppBootstrap.subscriptionCid.drop(1).collect {
                configReloading = true
                reload()
            }
        }
        _sources.value = ApiConfig.get().switchSourceBeanList()
        _currentSource.value = ApiConfig.get().homeSourceBean()
        refreshSubscribes()
        scope.launch {
            AppBootstrap.state.collect {
                bootReady.value = it is AppBootstrap.Boot.Ready
                if (it is AppBootstrap.Boot.Ready) {
                    configReloading = false
                    loadHome()
                }
            }
        }
        scope.launch {
            combine(bootReady, rec, sortsLoaded) { ready, r, loaded ->
                ready && loaded && r.state != HomePartitionState.Loading
            }.collect { ready ->
                if (ready && _pageLoading.value) {
                    _pageLoading.value = false
                }
            }
        }
        observeContinueWatching()
    }

    /**
     * 继续观看数据（偏差第 6 条）：与记录页同源
     * （observeAllVodRecords 跨订阅去重、最近在前）+
     * PlaybackProgress 明细；无痕模式整行隐藏（同记录页
     * 口径）。读库失败降为空行，不拖垮首页。
     */
    private fun observeContinueWatching() {
        scope.launch(Dispatchers.IO) {
            try {
                combine(
                    AppGraph.historyRepository.observeAllVodRecords(CONTINUE_OBSERVE_LIMIT),
                    PlaybackProgress.details,
                    UiSettingsStore.state.map { it.incognito },
                ) { records, details, incognito ->
                    if (incognito) {
                        emptyList()
                    } else {
                        deriveContinueWatching(records, details)
                    }
                }.collect { _continueWatching.value = it }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.e("HomeContinueWatching", e)
                _continueWatching.value = emptyList()
            }
        }
    }

    override fun onCleared() {
        val staleLoaders = ArrayList(loaders.values)
        loaders.clear()
        staleLoaders.forEach { it.release() }
    }

    fun reload() {
        AppLog.i("echo--sort-reload")
        SourceRuntimeState.clearRuntimeCache()
        loadHome()
    }

    fun switchSource(bean: SourceBean) {
        AppLog.i("echo--sort-switch: key=${bean.key}")
        ApiConfig.get().setSourceBean(bean)
        _currentSource.value = bean
        loadHome()
    }

    fun isSubscribeDisabled(item: SubscribeSource): Boolean = BootGuard.isDisabledSource(item.url)

    fun switchSubscribe(item: SubscribeSource) {
        AppBootstrap.switchVodSubscription(item.url)
    }

    fun refreshSubscribes() {
        val items = vodSubscribes()
        val active = KV.get(KVKeys.API_URL, "")
        _subscribeItems.value = items
        _activeSubscribeIndex.value = items.indexOfFirst {
            it.url == active || HistoryHelper.isApiLineSourceOf(it.url, active)
        }
    }

    fun loadHome() {
        _sources.value = ApiConfig.get().switchSourceBeanList()
        refreshSubscribes()
        val home = ApiConfig.get().homeSourceBean()
        loadingSourceKey = if (home.key.isNullOrEmpty()) null else home.key
        AppLog.i("echo--sort-loadHome: key=${loadingSourceKey} name=${home.name} srcCount=${_sources.value.size}")
        _currentSource.value = home
        // 切站点/配置后分类集合已换，选中段回「推荐」。
        _selectedCategoryId.value = null
        _pageLoading.value = true
        sortsLoaded.value = false
        _sortLoadFailed.value = false
        sortRetried = false
        listRetried.clear()
        _rec.value = Rec(HomePartitionState.Loading, emptyList())
        _partitions.value = emptyList()
        val staleLoaders = ArrayList(loaders.values)
        loaders.clear()
        staleLoaders.forEach { it.release() }
        loadGeneration++
        armWatchdog()
        sortViewModel.getSort(loadingSourceKey, true)
    }

    private fun onHomeLoadTimeout() {
        val recLoading = _rec.value.state == HomePartitionState.Loading
        val partitionLoading = _partitions.value.any { it.state == HomePartitionState.Loading }
        if (!recLoading && !partitionLoading) return
        if (recLoading) {
            _rec.value = Rec(HomePartitionState.Error, emptyList())
        }
        if (partitionLoading) {
            _partitions.value = _partitions.value.map { p ->
                if (p.state == HomePartitionState.Loading) p.copy(state = HomePartitionState.Error) else p
            }
        }
        _pageErrorEvents.tryEmit(
            if (recLoading) str(R.string.home_load_failed)
            else str(R.string.home_load_partial_timeout)
        )
        _pageLoading.value = false
    }

    fun retryPartition(partition: HomePartitionUi) {
        if (partition.state != HomePartitionState.Error) return
        listRetried.remove(partition.sort.id)
        _partitions.value = _partitions.value.map {
            if (it.sort.id == partition.sort.id) it.copy(state = HomePartitionState.Loading) else it
        }
        requestPartition(partition, HomePartitionUi.FIRST_PAGE)
    }

    fun retrySort() {
        val key = loadingSourceKey ?: return
        AppLog.i("echo--sort-manual-retry: key=$key")
        _sortLoadFailed.value = false
        sortRetried = true
        _rec.value = Rec(HomePartitionState.Loading, emptyList())
        sortsLoaded.value = false
        _pageLoading.value = true
        armWatchdog()
        sortViewModel.getSort(key, true)
    }

    private fun onSortResult(absXml: AbsSortXml?) {
        val key = loadingSourceKey
        if (key == null) {
            AppLog.i("echo--sort-null-key: srcName=${_currentSource.value?.name} srcCount=${_sources.value.size} absXml=${absXml != null} reloading=$configReloading")
            if (configReloading) return
            _rec.value = Rec(HomePartitionState.Empty, emptyList())
            _partitions.value = emptyList()
            _sorts.value = emptyList()
            _allSorts.value = emptyList()
            sortsLoaded.value = true
            return
        }
        if (absXml?.sourceKey != null && absXml.sourceKey != key) {
            AppLog.i("echo--sort-stale-drop: key=$key absKey=${absXml.sourceKey}")
            return
        }

        if (absXml != null && absXml.loadFailed) {
            if (!sortRetried) {
                sortRetried = true
                AppLog.i("echo--sort-retry: src=$key")
                sortViewModel.getSort(key, true)
                return
            }
            AppLog.i("echo--sort-failed: src=$key")
            _sortLoadFailed.value = true
            _rec.value = Rec(HomePartitionState.Empty, emptyList())
            _partitions.value = emptyList()
            _sorts.value = emptyList()
            _allSorts.value = emptyList()
            sortsLoaded.value = true
            return
        }

        AppLog.i("echo--sort-result: src=$key hasClasses=${absXml?.classes?.sortList != null} sortSize=${absXml?.classes?.sortList?.size}")
        val sortList = absXml?.classes?.sortList
        val adjusted = if (sortList != null) {
            SortAdjuster.adjustSort(key, sortList, true)
        } else {
            SortAdjuster.adjustSort(key, ArrayList(), true)
        }
        _allSorts.value = adjusted

        val recSort = adjusted.firstOrNull { it.id == "my0" }
        if (recSort != null) {
            loadRec(absXml)
        } else {
            _rec.value = Rec(HomePartitionState.Empty, emptyList())
        }

        val visible = adjusted.filter { it.id != "my0" }
        if (visible.isEmpty() && absXml != null && absXml.videoList.isNullOrEmpty()) {
            if (!sortRetried) {
                sortRetried = true
                AppLog.i("echo--sort-empty-retry: src=$key sortSize=${absXml.classes?.sortList?.size}")
                val gen = loadGeneration
                scope.launch {
                    delay(2000)
                    if (loadingSourceKey == key && loadGeneration == gen) {
                        sortViewModel.getSort(key, true)
                    }
                }
                return
            }
            AppLog.i("echo--sort-empty-final: src=$key sortSize=${absXml.classes?.sortList?.size}")
            _sortLoadFailed.value = true
            _rec.value = Rec(HomePartitionState.Empty, emptyList())
            _partitions.value = emptyList()
            _sorts.value = emptyList()
            _allSorts.value = emptyList()
            sortsLoaded.value = true
            return
        }
        _sorts.value = visible
        // 首页固定沉浸（海报样式分段已删）：全部分区直接加载。
        val newPartitions = visible.map { sort ->
            HomePartitionUi(sort, HomePartitionState.Loading, emptyList(), HomePartitionUi.FIRST_PAGE, 0)
        }
        _partitions.value = newPartitions
        AppLog.i("echo--sort-partitions: n=${newPartitions.size}")
        sortsLoaded.value = true
        newPartitions
            .filter { it.state == HomePartitionState.Loading }
            .forEach { p -> requestPartition(p, HomePartitionUi.FIRST_PAGE) }
    }

    private fun loadRec(absXml: AbsSortXml?) {
        val videos = absXml?.videoList ?: emptyList()
        _rec.value = if (videos.isEmpty()) Rec(HomePartitionState.Empty, videos) else Rec(HomePartitionState.Ready, videos)
    }

    private fun onRecResult(absXml: AbsSortXml?) {
        val key = loadingSourceKey ?: return
        if (absXml?.sourceKey != null && absXml.sourceKey != key) return
        loadRec(absXml)
    }

    private class LoaderResult(val stale: Boolean, val absXml: AbsXml?)

    private fun armWatchdog() {
        watchdogJob?.cancel()
        watchdogJob = scope.launch {
            delay(20_000)
            onHomeLoadTimeout()
        }
    }

    private fun requestPartition(current: HomePartitionUi, page: Int) {
        val generation = loadGeneration
        val sourceKey = loadingSourceKey
        val loader = loaders.getOrPut(current.sort.id.orEmpty()) { PartitionLoader(sourceKey, current.sort) }
        scope.launch {
            loadSemaphore.withPermit {
                if (generation != loadGeneration || loader.released || loader.sourceKey != loadingSourceKey) return@withPermit
                armWatchdog()
                val result = suspendCancellableCoroutine<LoaderResult> { cont ->
                    loader.request(page) { r -> if (cont.isActive) cont.resume(r) }
                }
                if (!result.stale) {
                    applyPartitionResult(current.sort.id.orEmpty(), page, result.absXml)
                }
            }
        }
    }

    private fun applyPartitionResult(sortId: String, page: Int, absXml: AbsXml?) {
        if (absXml == null && page == HomePartitionUi.FIRST_PAGE) {
            if (listRetried.add(sortId)) {
                AppLog.i("echo--list-retry: sort=$sortId pg=$page")
                val current = _partitions.value.firstOrNull { it.sort.id == sortId } ?: return
                requestPartition(current, HomePartitionUi.FIRST_PAGE)
            } else {
                AppLog.i("echo--list-failed: sort=$sortId pg=$page")
                _partitions.value = _partitions.value.map { p ->
                    if (p.sort.id == sortId) p.copy(state = HomePartitionState.Error) else p
                }
            }
            return
        }
        val videos = absXml?.movie?.videoList ?: emptyList()
        AppLog.i("echo--list-result: src=${loadingSourceKey} sort=$sortId pg=$page n=${videos.size}")
        val maxPage = absXml?.movie?.pagecount ?: 0
        _partitions.value = _partitions.value.map { p ->
            if (p.sort.id != sortId) {
                p
            } else if (videos.isEmpty() && page == HomePartitionUi.FIRST_PAGE) {
                HomePartitionUi(p.sort, HomePartitionState.Empty, emptyList(), HomePartitionUi.FIRST_PAGE, maxPage)
            } else {
                val merged = if (page == 0) videos else p.videos + videos
                HomePartitionUi(p.sort, HomePartitionState.Ready, merged, page + 1, maxPage)
            }
        }
        fillRecFromPartition()
    }

    private fun fillRecFromPartition() {
        if (_rec.value.videos.isNotEmpty()) return
        val first = _partitions.value.firstOrNull {
            it.state == HomePartitionState.Ready && it.videos.isNotEmpty()
        } ?: return
        _rec.value = Rec(HomePartitionState.Ready, first.videos.take(HERO_VIDEO_COUNT))
    }

    /**
     * 页内二级筛选（偏差第 7 条）：写回分类 filterSelect
     * （与分区页 tune 抽屉同字段，「全部」进分区页带同一
     * 筛选），该分类内容从第一页重载、已续载页丢弃。
     * ListLoader 请求时读 filterSelect，故先写字段再请求。
     */
    fun applyCategoryFilter(sort: MovieSort.SortData, selection: Map<String, String>) {
        sort.filterSelect = HashMap(selection)
        val target = _partitions.value.firstOrNull { it.sort.id == sort.id } ?: return
        val reset = HomePartitionUi(
            target.sort,
            HomePartitionState.Loading,
            emptyList(),
            HomePartitionUi.FIRST_PAGE,
            0,
        )
        _partitions.value = _partitions.value.map {
            if (it.sort.id == sort.id) reset else it
        }
        listRetried.remove(sort.id)
        requestPartition(reset, HomePartitionUi.FIRST_PAGE)
    }

    fun loadMorePartition(partition: HomePartitionUi) {
        if (partition.state != HomePartitionState.Ready || !partition.hasMore) return
        val loader = loaders[partition.sort.id] ?: return
        if (loader.busy) return
        requestPartition(partition, partition.nextPage)
    }

    fun handleAction(video: Movie.Video) {
        actionViewModel.action(video.sourceKey, video.action)
    }

    fun refreshPartitions() {
        val targets = _partitions.value
        _partitions.value = _partitions.value.map { p ->
            if (targets.any { it.sort.id == p.sort.id }) {
                HomePartitionUi(p.sort, HomePartitionState.Loading, emptyList(), HomePartitionUi.FIRST_PAGE, 0)
            } else {
                p
            }
        }
        targets.forEach { p -> requestPartition(p, HomePartitionUi.FIRST_PAGE) }
    }

    private inner class PartitionLoader(val sourceKey: String?, val sort: MovieSort.SortData) {
        private val svm = SourceQueries.create()
        @Volatile
        private var pending: ((LoaderResult) -> Unit)? = null

        @Volatile
        var busy: Boolean = false
            private set

        @Volatile
        var released: Boolean = false
            private set

        private val observeScope = CoroutineScope(
            SupervisorJob(viewModelScope.coroutineContext[Job]) + Dispatchers.Main.immediate
        )

        init {
            observeScope.launch {
                svm.listResult.flow.collect { abs ->
                    val current = pending
                    pending = null
                    busy = false
                    current?.invoke(LoaderResult(stale = false, absXml = abs))
                }
            }
        }

        fun request(page: Int, onDone: (LoaderResult) -> Unit) {
            pending?.invoke(LoaderResult(stale = true, absXml = null))
            pending = onDone
            busy = true
            svm.getList(sourceKey, sort, page)
        }

        fun release() {
            released = true
            pending?.invoke(LoaderResult(stale = true, absXml = null))
            pending = null
            busy = false
            observeScope.cancel()
        }
    }
}
