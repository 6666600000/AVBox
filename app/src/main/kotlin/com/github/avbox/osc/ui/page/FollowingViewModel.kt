package com.github.avbox.osc.ui.page

import com.github.avbox.osc.boot.AppBootstrap
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.data.settings.TraktSettingsStore
import com.github.avbox.osc.util.VodKeys
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.AppGraph
import com.github.avbox.osc.data.EpisodeTotals
import com.github.avbox.osc.util.FollowDays
import com.github.avbox.osc.data.FollowRepository
import com.github.avbox.osc.data.FollowWatched
import com.github.avbox.osc.data.HistoryRepository
import com.github.avbox.osc.data.PlaybackProgress
import com.github.avbox.osc.data.VodFollow
import com.github.avbox.osc.event.UiChange
import com.github.avbox.osc.event.UiEvents
import com.github.avbox.osc.data.settings.UiSettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal fun VodFollow.toRowModel(): FollowRowModel = FollowRowModel(
    id = id,
    cid = cid,
    sourceKey = sourceKey,
    vodId = vodId,
    name = name,
    pic = pic,
    updateDays = updateDays,
    updateHour = updateHour,
    addedTime = addedTime,
)

internal class FollowingViewModel(
    private val follows: FollowRepository = AppGraph.followRepository,
    private val history: HistoryRepository = AppGraph.historyRepository,
) : ViewModel(), TmdbPosterCache {

    val currentCid: String get() = AppGraph.followRepository.currentCid()

    override fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String? =
        TmdbPoster.cachedPoster(name, year, altName)

    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()
    private val _items = MutableStateFlow<List<FollowEntry>>(emptyList())
    val items = _items.asStateFlow()
    private val _loadError = MutableStateFlow(false)
    val loadError = _loadError.asStateFlow()
    private var observeJobs: List<Job> = emptyList()
    private val entries = MutableStateFlow<List<FollowEntry>>(emptyList())
    private val _episodeTotals = MutableStateFlow<Map<String, Int>>(emptyMap())
    val episodeTotals = _episodeTotals.asStateFlow()
    private val _playedPercents = MutableStateFlow<Map<String, Int>>(emptyMap())
    val playedPercents = _playedPercents.asStateFlow()
    // Trakt 下一集排期（owner=VodKeys -> 排期）；未连接/开关关为空，失败静默。
    private val _traktSchedule = MutableStateFlow<Map<String, TraktScheduleUi>>(emptyMap())
    val traktSchedule = _traktSchedule.asStateFlow()

    private val _today = MutableStateFlow(FollowDays.todayIndex())
    val today = _today.asStateFlow()

    private val _selectedDay = MutableStateFlow<Int?>(null)
    val selectedDay = _selectedDay.asStateFlow()
    private val _editMode = MutableStateFlow(false)
    val editMode = _editMode.asStateFlow()
    private val _selected = MutableStateFlow<Set<Int>>(emptySet())
    val selected = _selected.asStateFlow()

    private val historyTick = MutableStateFlow(0)

    init {
        observeHistoryChanges()
        startObserving()
        viewModelScope.launch(Dispatchers.IO) {
            PlaybackProgress.percents.collect { map ->
                _playedPercents.value = if (UiSettingsStore.current.incognito) emptyMap() else map
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            AppBootstrap.subscriptionCid.drop(1).collect { historyTick.value++ }
        }
        viewModelScope.launch {
            AppBootstrap.state.collect { boot ->
                if (boot is AppBootstrap.Boot.Ready) historyTick.value++
            }
        }
    }

    fun retryLoad() {
        if (_items.value.isEmpty()) _loading.value = true
        startObserving()
    }

    private fun startObserving() {
        observeJobs.forEach { it.cancel() }
        observeJobs = listOf(
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    combine(follows.observeAll(), historyTick) { list, _ -> list }
                        .map { list -> list.map { follow -> FollowEntry(follow.toRowModel(), resolveHistory(follow), emptySet()) } }
                        .collect {
                            entries.value = it
                            if (it.isNotEmpty() && _traktSchedule.value.isEmpty()) loadTraktSchedule()
                            _episodeTotals.value = EpisodeTotals.snapshot()
                            _loadError.value = false
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // 读库失败走真 Error 形态（带重试），不再显示成空/永转。
                    _loadError.value = true
                    _loading.value = false
                }
            },
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    combine(entries, FollowWatched.state) { list, watched ->
                        list.map { entry ->
                            entry.copy(
                                watchedDays = watched[FollowWatched.ownerOf(entry.follow.sourceKey, entry.follow.vodId)].orEmpty(),
                            )
                        }
                    }.collect {
                        _items.value = it
                        _loading.value = false
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _loadError.value = true
                    _loading.value = false
                }
            },
        )
    }

    private fun observeHistoryChanges() {
        viewModelScope.launch {
            UiEvents.changes.collect { change ->
                if (change is UiChange.HistoryChanged) historyTick.value++
            }
        }
    }

    fun refresh() {
        _today.value = FollowDays.todayIndex()
        historyTick.value++
        loadTraktSchedule()
    }

    private fun loadTraktSchedule() {
        if (!TraktSettingsStore.current.connected || !TraktSettingsStore.current.showSchedule) {
            _traktSchedule.value = emptyMap()
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val byTraktId = TraktApi.nextEpisodes()
            if (byTraktId.isEmpty()) return@launch
            val mapped = HashMap<String, TraktScheduleUi>()
            for (entry in _items.value) {
                val follow = entry.follow
                val traktId = TraktSettingsStore.traktIdOf(follow.sourceKey, follow.vodId) ?: continue
                byTraktId[traktId]?.let {
                    mapped[VodKeys.of(follow.sourceKey, follow.vodId)] =
                        TraktScheduleUi(it.season, it.number, it.airsAtMillis)
                }
            }
            _traktSchedule.value = mapped
        }
    }

    private suspend fun resolveHistory(follow: VodFollow): VodInfo? =
        if (UiSettingsStore.current.incognito) {
            null
        } else {
            history.getVodInfo(follow.sourceKey.orEmpty(), follow.vodId.orEmpty())
        }

    fun setWatched(id: Int, watched: Boolean) {
        val entry = _items.value.firstOrNull { it.follow.id == id } ?: return
        val days = targetDays(entry)
        if (days.isEmpty()) return
        val owner = FollowWatched.ownerOf(entry.follow.sourceKey, entry.follow.vodId)
        val updated = if (watched) entry.watchedDays + days else entry.watchedDays - days
        _items.value = _items.value.map { if (it.follow.id == id) it.copy(watchedDays = updated) else it }
        viewModelScope.launch(Dispatchers.IO) {
            val week = FollowWatched.weekStart()
            if (watched) {
                FollowWatched.mark(owner, days, week)
                // Trakt 看完标记（开关默认关，内部判断）。
                TraktApi.onFollowWatched(entry.follow.sourceKey, entry.follow.vodId)
            } else {
                FollowWatched.clear(owner, days, week)
            }
        }
    }

    private fun targetDays(entry: FollowEntry): Set<Int> =
        _selectedDay.value?.let { setOf(it) } ?: FollowDays.decode(entry.follow.updateDays)

    fun selectDay(day: Int?) {
        _selectedDay.value = day
    }

    fun enterEdit(id: Int? = null) {
        _editMode.value = true
        _selected.value = if (id == null) emptySet() else setOf(id)
    }

    fun exitEdit() {
        _editMode.value = false
        _selected.value = emptySet()
    }

    fun selectAll() {
        _selected.value = _items.value.map { it.follow.id }.toSet()
    }

    fun toggleSelected(id: Int) {
        _selected.value = if (id in _selected.value) _selected.value - id else _selected.value + id
    }

    fun pruneSelection(ids: Set<Int>) {
        val pruned = _selected.value.intersect(ids)
        if (pruned.size != _selected.value.size) _selected.value = pruned
        if (ids.isEmpty()) _editMode.value = false
    }

    fun deleteSelected() {
        val ids = _selected.value.toList()
        if (ids.isEmpty()) return
        val removed = _items.value.filter { it.follow.id in ids }.map { it.follow }
        exitEdit()
        viewModelScope.launch(Dispatchers.IO) {
            follows.deleteSelected(ids)
            removed.forEach { TraktApi.onFollowRemoved(it.sourceKey, it.vodId) }
        }
    }

    fun delete(id: Int) {
        val removed = _items.value.firstOrNull { it.follow.id == id }?.follow
        viewModelScope.launch(Dispatchers.IO) {
            follows.deleteSelected(listOf(id))
            removed?.let { TraktApi.onFollowRemoved(it.sourceKey, it.vodId) }
        }
    }

    fun clearAll() {
        viewModelScope.launch(Dispatchers.IO) {
            val all = follows.observeAll().first()
            val ids = all.map { it.id }
            if (ids.isNotEmpty()) {
                follows.deleteSelected(ids)
                all.forEach { TraktApi.onFollowRemoved(it.sourceKey, it.vodId) }
            }
        }
    }
}
