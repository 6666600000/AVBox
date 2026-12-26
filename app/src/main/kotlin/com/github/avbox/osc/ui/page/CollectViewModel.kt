package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.boot.AppBootstrap
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.CollectRepository
import com.github.avbox.osc.data.VodCollect
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.util.SubscribeList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CollectViewModel(
    private val collect: CollectRepository = AppGraph.collectRepository,
) : ViewModel(), TmdbPosterCache {

    val currentCid: String get() = AppGraph.collectRepository.currentCid()

    private fun VodCollect.toRowModel(): CollectRowModel = CollectRowModel(
        id = id,
        cid = cid,
        vodId = vodId,
        sourceKey = sourceKey,
        name = name,
        pic = pic,
    )

    override fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedPoster(name, year, altName)

    val collectColumns: StateFlow<Int> = UiSettingsStore.state
        .map { it.collectColumns }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiSettingsStore.current.collectColumns)

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()
    private val _items = MutableStateFlow<List<CollectRowModel>>(emptyList())
    val items: StateFlow<List<CollectRowModel>> = _items.asStateFlow()
    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()
    private var observeJob: Job? = null

    private val _unavailableKeys = MutableStateFlow<Set<String>>(emptySet())
    val unavailableKeys: StateFlow<Set<String>> = _unavailableKeys.asStateFlow()

    private val _editMode = MutableStateFlow(false)
    val editMode: StateFlow<Boolean> = _editMode.asStateFlow()
    private val _selected = MutableStateFlow<Set<Int>>(emptySet())
    val selected: StateFlow<Set<Int>> = _selected.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            AppBootstrap.subscriptionCid.drop(1).collect { recomputeUnavailableNow() }
        }
        startObserving()
        viewModelScope.launch {
            AppBootstrap.state.collect { boot ->
                if (boot is AppBootstrap.Boot.Ready) {
                    viewModelScope.launch(Dispatchers.IO) { recomputeUnavailableNow() }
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
                collect.observeAll().collect { list ->
                    _items.value = list.map { it.toRowModel() }
                    recomputeUnavailableNow()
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

    private val _placementAnim = MutableStateFlow(false)
    val placementAnim: StateFlow<Boolean> = _placementAnim.asStateFlow()

    private fun recomputeUnavailableNow() {
        if (AppBootstrap.state.value !is AppBootstrap.Boot.Ready) return
        _unavailableKeys.value = computeUnavailable(_items.value)
    }

    private fun computeUnavailable(list: List<CollectRowModel>): Set<String> {
        val current = collect.currentCid()
        val known = SubscribeList.vodUrls()
        return list.filter { item ->
            val cid = item.cid.orEmpty()
            if (cid.isNotEmpty() && !known.contains(cid)) {
                true
            } else {
                (cid.isEmpty() || cid == current) && ApiConfig.get().getSource(item.sourceKey) == null
            }
        }.mapNotNull { it.sourceKey }.toSet()
    }

    fun enterEdit() {
        _editMode.value = true
    }

    fun exitEdit() {
        _editMode.value = false
        _selected.value = emptySet()
    }

    fun selectAll() {
        _selected.value = _items.value.map { it.id }.toSet()
    }

    fun toggleSelected(id: Int) {
        _selected.value = if (id in _selected.value) _selected.value - id else _selected.value + id
    }

    fun pruneSelection(ids: Set<Int>) {
        val pruned = _selected.value.intersect(ids)
        if (pruned.size != _selected.value.size) _selected.value = pruned
        if (ids.isEmpty()) _editMode.value = false
    }

    /**
     * 单条/多选删除（偏差第 35 条）：收藏行即删（列表经
     * observe 流刷新）+ 删前原始行快照，Snackbar 带撤销；
     * 点撤销写回快照（cid/updateTime 原样），超时即真删
     * 定案（收藏无附属清理）。整段清空不走这里（确认
     * 弹窗已明示无法撤销）。
     */
    fun deleteSelected(list: List<CollectRowModel>, message: String, undoLabel: String) {
        if (list.isEmpty()) return
        _placementAnim.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val snapshot = collect.deleteVodCollectsWithSnapshot(list.map { it.id })
            if (snapshot.isEmpty()) return@launch
            withContext(Dispatchers.Main) {
                AppSnackbar.showUndoable(
                    message = message,
                    undoLabel = undoLabel,
                    onUndo = {
                        _placementAnim.value = true
                        viewModelScope.launch(Dispatchers.IO) {
                            collect.restoreVodCollects(snapshot)
                        }
                    },
                )
            }
        }
    }

    fun deleteAll() {
        viewModelScope.launch(Dispatchers.IO) {
            collect.deleteVodCollectAll()
        }
    }
}
