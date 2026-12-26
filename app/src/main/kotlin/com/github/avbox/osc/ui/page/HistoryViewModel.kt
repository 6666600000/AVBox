package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.boot.AppBootstrap
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.event.UiChange
import com.github.avbox.osc.event.UiEvents
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.EpisodeTotals
import com.github.avbox.osc.data.HistoryRepository
import com.github.avbox.osc.data.PlaybackProgress
import com.github.avbox.osc.data.WatchProgressStore
import com.github.avbox.osc.data.settings.SearchSettingsStore
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.SubscribeList
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.util.TrackMemory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(
    private val history: HistoryRepository = AppGraph.historyRepository,
) : ViewModel(), TmdbPosterCache {

    override fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedPoster(name, year, altName)

    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()
    private val _items = MutableStateFlow<List<VodInfo>>(emptyList())
    val items = _items.asStateFlow()
    private val _loadError = MutableStateFlow(false)
    val loadError = _loadError.asStateFlow()
    private var observeJob: Job? = null
    private val _episodeTotals = MutableStateFlow<Map<String, Int>>(emptyMap())
    val episodeTotals = _episodeTotals.asStateFlow()
    private val _playedPercents = MutableStateFlow<Map<String, Int>>(emptyMap())
    val playedPercents = _playedPercents.asStateFlow()

    private val _incognito = MutableStateFlow(UiSettingsStore.current.incognito)
    val incognito = _incognito.asStateFlow()

    init {
        observeUiEvents()
        startObserving()
        viewModelScope.launch {
            PlaybackProgress.percents.collect { map ->
                _playedPercents.value = if (UiSettingsStore.current.incognito) emptyMap() else map
            }
        }
        viewModelScope.launch {
            AppBootstrap.state.collect { boot ->
                if (boot is AppBootstrap.Boot.Ready) {
                    _episodeTotals.value = EpisodeTotals.snapshot()
                    resolveSourceNames()
                }
            }
        }
    }

    fun retryLoad() {
        if (_items.value.isEmpty()) _loading.value = true
        startObserving()
    }

    private fun startObserving() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                combine(
                    SearchSettingsStore.state.map { HistoryHelper.getHisNum(it.historyNumIndex) }
                        .distinctUntilChanged()
                        .flatMapLatest { limit -> history.observeAllVodRecords(limit) },
                    UiSettingsStore.state.map { it.incognito }.distinctUntilChanged(),
                ) { list, hidden -> list to hidden }
                    .collect { (list, hidden) ->
                        _incognito.value = hidden
                        _items.value = if (hidden) emptyList() else list
                        _episodeTotals.value = if (hidden) emptyMap() else EpisodeTotals.snapshot()
                        resolveSourceNames()
                        _loadError.value = false
                        _loading.value = false
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 读库失败走真 Error 形态（带重试），不再显示成空/永转。
                _loadError.value = true
                _loading.value = false
            }
        }
    }

    private val _scrollSignal = MutableStateFlow(0)
    val scrollSignal = _scrollSignal.asStateFlow()

    private val _placementAnim = MutableStateFlow(false)
    val placementAnim = _placementAnim.asStateFlow()

    private fun observeUiEvents() {
        viewModelScope.launch {
            UiEvents.changes.collect { change ->
                if (change !is UiChange.HistoryChanged) return@collect
                _placementAnim.value = false
                _scrollSignal.value++
                viewModelScope.launch(Dispatchers.IO) {
                    history.sweepDuplicates()
                }
            }
        }
    }

    private var resolveJob: Job? = null

    fun resolveSourceNames() {
        resolveJob?.cancel()
        resolveJob = viewModelScope.launch(Dispatchers.IO) {
            val list = _items.value
            if (list.isEmpty()) return@launch
            if (AppBootstrap.state.value !is AppBootstrap.Boot.Ready) return@launch
            val cache = KV.get(KVKeys.SOURCE_NAME_CACHE, HashMap<String, String>())
            var cacheChanged = false
            var listChanged = false
            val resolvedItems = list.mapIndexed { position, info ->
                val key = info.sourceKey
                val bean = if (key.isNullOrEmpty()) null else ApiConfig.get().getSource(key)
                val resolved = if (key.isNullOrEmpty()) {
                    ""
                } else {
                    val current = bean?.name
                    if (!current.isNullOrEmpty()) {
                        if (cache[key] != current) {
                            cache[key] = current
                            cacheChanged = true
                        }
                        current
                    } else {
                        cache[key] ?: key
                    }
                }
                val crossSource = !info.cid.isNullOrEmpty() &&
                    info.cid != AppGraph.collectRepository.currentCid()
                val subscriptionName = if (crossSource) SubscribeList.nameOf(info.cid) else ""
                val displayName = if (subscriptionName.isNotEmpty() && resolved.isNotEmpty()) {
                    subscriptionName + " · " + resolved
                } else {
                    subscriptionName.ifEmpty { resolved }
                }
                val unavailable = !key.isNullOrEmpty() && bean == null &&
                    !(crossSource && SubscribeList.vodUrls().contains(info.cid))
                if (info.sourceName == displayName && info.sourceUnavailable == unavailable) {
                    info
                } else {
                    listChanged = true
                    info.copy(sourceName = displayName, sourceUnavailable = unavailable)
                }
            }
            if (cacheChanged) KV.put(KVKeys.SOURCE_NAME_CACHE, cache)
            if (listChanged) _items.value = resolvedItems.toList()
        }
    }

    private val _editMode = MutableStateFlow(false)
    val editMode: StateFlow<Boolean> = _editMode.asStateFlow()
    private val _selected = MutableStateFlow<Set<String>>(emptySet())
    val selected: StateFlow<Set<String>> = _selected.asStateFlow()

    fun enterEdit() {
        _editMode.value = true
    }

    fun exitEdit() {
        _editMode.value = false
        _selected.value = emptySet()
    }

    fun selectAll() {
        _selected.value = _items.value.map { historyKey(it) }.toSet()
    }

    fun toggleSelected(key: String) {
        _selected.value = if (key in _selected.value) _selected.value - key else _selected.value + key
    }

    fun pruneSelection(keys: Set<String>) {
        val pruned = _selected.value.intersect(keys)
        if (pruned.size != _selected.value.size) _selected.value = pruned
        if (keys.isEmpty()) _editMode.value = false
    }

    /**
     * 单条/多选删除（偏差第 35 条）：记录行即删（列表经
     * observe 流刷新）+ 删前原始行快照，Snackbar 带撤销；
     * 点撤销写回快照（排序/日期分组原样），超时/横滑
     * 才清附属数据（观看进度/音轨字幕记忆）——撤销窗口
     * 内附属数据未动，恢复无损。整段清空不走这里
     * （确认弹窗已明示无法撤销）。
     */
    fun deleteSelected(list: List<VodInfo>, message: String, undoLabel: String) {
        if (list.isEmpty()) return
        _placementAnim.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val snapshot = history.deleteVodRecordsWithSnapshot(list)
            if (snapshot.isEmpty()) return@launch
            withContext(Dispatchers.Main) {
                AppSnackbar.showUndoable(
                    message = message,
                    undoLabel = undoLabel,
                    onUndo = {
                        _placementAnim.value = true
                        viewModelScope.launch(Dispatchers.IO) {
                            history.restoreVodRecords(snapshot)
                        }
                    },
                    onCommit = {
                        viewModelScope.launch(Dispatchers.IO) {
                            list.forEach { item ->
                                WatchProgressStore.clearOwner(
                                    WatchProgressStore.ownerOf(item),
                                )
                                TrackMemory.delete(
                                    TrackMemory.contentKey(item.sourceKey, item.id),
                                )
                            }
                        }
                    },
                )
            }
        }
    }

    fun deleteAll() {
        _placementAnim.value = false
        viewModelScope.launch(Dispatchers.IO) {
            history.deleteVodRecordAll()
            WatchProgressStore.clearAll()
            TrackMemory.deleteAll()
        }
    }

    companion object {
        fun key(item: VodInfo): String = historyKey(item)
    }
}
