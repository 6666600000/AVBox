package com.github.avbox.osc.ui.page

import android.os.SystemClock
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.api.TmdbPoster
import com.github.avbox.osc.data.ConfigSyncStore
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.sourcedata.SourceRuntimeState
import com.github.avbox.osc.data.settings.DanmuSettingsStore
import com.github.avbox.osc.data.settings.SearchSettingsStore
import com.github.avbox.osc.data.settings.ThemeSettingsStore
import com.github.avbox.osc.data.settings.TraktSettingsStore
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.osc.io.FileUtils
import com.github.avbox.osc.ui.settings.SearchSettingsUi
import com.github.avbox.osc.ui.settings.UiSettingsActions
import com.github.avbox.osc.ui.settings.UiSettingsUi
import com.github.avbox.osc.ui.settings.toUi
import com.github.avbox.osc.ui.settings.uiSettingsActions
import com.github.avbox.osc.util.VodImages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val CACHE_SIZE_REFRESH_MIN_INTERVAL_MS = 60_000L

data class SettingsState(
    val cacheSizeText: String = "",
    val configCount: Int = 0,
    val configName: String = "",
    val configSyncAtMs: Long = 0L,
    val traktConnected: Boolean = false,
    val themeMode: Int = 0,
    val danmuOpen: Boolean = true,
)

class SettingsViewModel : ViewModel() {
    private var cacheSizeText: String = ""
    private var cacheSizeRefreshedAt = 0L

    private val _state = mutableStateOf(loadState())

    init {
        refresh()
    }

    val state: State<SettingsState> = _state

    val searchSettings: StateFlow<SearchSettingsUi> = SearchSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SearchSettingsStore.current.toUi())

    val uiSettings: StateFlow<UiSettingsUi> = UiSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiSettingsStore.current.toUi())

    val uiActions: UiSettingsActions = uiSettingsActions()

    fun setHistoryNumIndex(index: Int) = SearchSettingsStore.setHistoryNumIndex(index)

    fun refresh() {
        _state.value = loadState()
        refreshCacheSize()
    }

    fun refreshState() {
        _state.value = loadState()
    }

    fun refreshCacheSize() {
        cacheSizeRefreshedAt = SystemClock.elapsedRealtime()
        viewModelScope.launch {
            val text = withContext(Dispatchers.IO) { cacheSizeText() }
            applyCacheSizeText(text)
        }
    }

    fun refreshCacheSizeIfStale() {
        if (SystemClock.elapsedRealtime() - cacheSizeRefreshedAt < CACHE_SIZE_REFRESH_MIN_INTERVAL_MS) return
        refreshCacheSize()
    }

    fun clearCache(onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            val text = withContext(Dispatchers.IO) {
                val spiderJars = FileUtils.spiderJarDir()
                VodImages.resetPicCache()
                VodImages.clearDiskCache()
                FileUtils.clearCache()
                BootGuard.dropJarsUnder(spiderJars.absolutePath)
                TmdbPoster.clearCachedPosters()
                SourceRuntimeState.snapshotCache.clear()
                SourceRuntimeState.clearRuntimeCache()
                cacheSizeText()
            }
            applyCacheSizeText(text)
            onCleared()
        }
    }

    private fun cacheSizeText(): String =
        FileUtils.formatCacheSize(FileUtils.cacheSize())

    private fun applyCacheSizeText(text: String) {
        if (text != cacheSizeText) {
            cacheSizeText = text
            _state.value = _state.value.copy(cacheSizeText = text)
        }
    }

    private fun loadState(): SettingsState {
        // 状态卡摘要（第32条）：activeUrl=KV API_URL 匹配
        // 订阅列表取当前配置名（线路集合配置按集合源匹配，
        // 同配置管理行在用口径）；同步时间查 ConfigSyncStore，
        // 先 activeUrl 后订阅 URL。任一缺失页面回落计数。
        val subscribes = runCatching { vodSubscribes() }.getOrDefault(emptyList())
        val activeUrl = runCatching { KV.get(KVKeys.API_URL, "") }.getOrDefault("")
        val current = subscribes.firstOrNull {
            it.url == activeUrl || HistoryHelper.isApiLineSourceOf(it.url, activeUrl)
        }
        val syncAtMs = runCatching {
            ConfigSyncStore.metaFor(activeUrl)?.syncAtMs
                ?: current?.let { ConfigSyncStore.metaFor(it.url)?.syncAtMs }
                ?: 0L
        }.getOrDefault(0L)
        return SettingsState(
        cacheSizeText = cacheSizeText,
        // 设置页 B 状态副标题/磁贴/摘要卡真实值：订阅配置数
        // （与配置管理页同源 vodSubscribes）、Trakt 连接、
        // 主题模式、弹幕开关；onResume refreshState 刷新。
        configCount = subscribes.size,
        configName = current?.let { configDisplayName(it.name, it.url) }.orEmpty(),
        configSyncAtMs = syncAtMs,
        traktConnected = TraktSettingsStore.current.connected,
        themeMode = ThemeSettingsStore.current.mode,
        danmuOpen = DanmuSettingsStore.current.open,
        )
    }
}
