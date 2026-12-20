package com.github.avbox.osc.boot

import android.widget.Toast
import com.github.catvod.Proxy
import com.github.avbox.osc.R
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.api.BootGeneration
import com.github.avbox.osc.player.danmu.DanmakuApi
import com.github.avbox.osc.player.danmu.DanmakuEnv
import com.github.avbox.osc.player.danmu.DanmakuMessage
import com.github.avbox.osc.api.SearchSourcesState
import com.github.avbox.osc.api.ConfigRepository
import com.github.avbox.osc.data.CurrentSubscription
import com.github.avbox.osc.data.PlaybackPorts
import com.github.avbox.osc.io.FileUtils
import com.github.avbox.osc.server.ControlManager
import com.github.avbox.osc.server.ServerQueryPort
import com.github.avbox.osc.server.ServerQueryPorts
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.osc.player.PlaybackService
import com.github.avbox.osc.player.PlayerTextFormat
import com.github.avbox.osc.player.thirdparty.PlayerCatalog
import com.github.avbox.osc.ui.platform.DanmuSource
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.osc.data.settings.DanmuSettingsStore
import com.github.avbox.osc.data.settings.PlaybackSettingsStore
import com.github.avbox.osc.util.KVKeys

import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.MD5
import com.github.avbox.osc.util.Probe
import com.github.avbox.osc.util.AppContextHolder
import com.github.avbox.osc.player.PlaybackDashSlot
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object AppBootstrap {

    sealed interface Boot {
        data object Loading : Boot
        data class Ready(val epoch: Long) : Boot
        data class Error(val msg: String, val epoch: Long = 0L) : Boot
    }

    private val _state = MutableStateFlow<Boot>(Boot.Loading)
    val state: StateFlow<Boot> = _state

    private val subscriptionCidFlow: MutableStateFlow<String> by lazy {
        MutableStateFlow(CurrentSubscription.cid())
    }

    val subscriptionCid: StateFlow<String> get() = subscriptionCidFlow

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val settingsScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bootGeneration = BootGeneration()
    private val initMutex = Mutex()
    private var started = false

    private fun installServerPorts() {
        ServerQueryPorts.ports = object : ServerQueryPort {
            override fun dashData(): String? = PlaybackDashSlot.data

            override fun proxyLocal(params: MutableMap<String, String>): Array<Any?>? =
                ApiConfig.get().proxyLocal(params)
        }
        ControlManager.onProxyPortReady = { Proxy.set(it) }
        val startedPort = ControlManager.get().startedPort()
        if (startedPort > 0) Proxy.set(startedPort)
    }

    private fun installUiPorts() {
        DanmakuApi.env = object : DanmakuEnv {
            override fun enabled(): Boolean = DanmuSettingsStore.current.open

            override fun configApi(): String = ApiConfig.get().getDanmaku()

            override fun message(key: DanmakuMessage): String {
                val resId = when (key) {
                    DanmakuMessage.SEARCH_API_EMPTY -> R.string.danmu_search_api_empty
                    DanmakuMessage.URL_EMPTY -> R.string.danmu_url_empty
                    DanmakuMessage.CONTENT_EMPTY -> R.string.danmu_content_empty
                    DanmakuMessage.SEARCH_FAILED -> R.string.danmu_search_failed
                }
                return AppContextHolder.context()?.getString(resId).orEmpty()
            }
        }
        if (DanmuSettingsStore.current.localEnabled) {
            AppContextHolder.context()?.let { com.github.avbox.osc.danmu.LogVarService.start(it) }
        }
        DanmuSource.search = { word, episode ->
            runCatching { DanmakuApi.searchList(word, episode) }
        }
        DanmuSource.load = { item -> runCatching { DanmakuApi.loadSearchResult(item) } }
        DanmuSource.cancel = { DanmakuApi.cancel() }
        PlaySettingsPort.playerTypes = { PlayerCatalog.all() }
        PlaySettingsPort.playerName = { PlayerCatalog.name(it) }
        PlaySettingsPort.renderName = { PlayerTextFormat.renderName(it) }
        PlaySettingsPort.scaleName = { PlayerTextFormat.scaleName(it) }
        PlaySettingsPort.versionText = {
            com.github.avbox.osc.update.AppUpdater.versionTextFromSettings()
        }
        PlaySettingsPort.checkUpdate = {
            com.github.avbox.osc.update.AppUpdater.checkFromSettings()
        }
    }

    private fun installSettingsEffects() {
        settingsScope.launch {
            PlaybackSettingsStore.state
                .map { it.kernelPrewarm }
                .drop(1)
                .distinctUntilChanged()
                .collect { enabled ->
                    AppContextHolder.context()?.let { PlaybackService.onPrewarmPreferenceChanged(it, enabled) }
                }
        }
    }

    fun start() {
        if (started) return
        started = true
        // 冷启残留：上次跨源临时切换未恢复（打开失败后进程被杀 / 详情页中被杀），
        // 先按快照恢复原订阅再初始化，避免永久停留在目标订阅。
        if (ConfigRepository.restorePendingSnapshot() != null) {
            subscriptionCidFlow.value = CurrentSubscription.cid()
            AppLog.debugI("echo-switch: pending restore on cold start")
        }
        installServerPorts()
        installUiPorts()
        installSettingsEffects()
        val generation = bootGeneration.next()
        scope.launch {
            Probe.trace("boot:bootstrapRepair") { FileUtils.repairBogusNativeLibs() }
            Probe.trace("boot:bootstrapBootGuard") { BootGuard.disableBootLoopingSource() }
            Probe.trace("boot:bootstrapServer") { ControlManager.get().startServer() }
            startInit(forceFresh = false, offline = false, generation = generation)
        }
    }

    fun retry() {
        ApiConfig.get().cancelPendingLoads()
        _state.value = Boot.Loading
        startInit(forceFresh = true, offline = false)
    }

    fun continueOffline() {
        _state.value = Boot.Loading
        startInit(forceFresh = false, offline = true)
    }

    fun onApiUrlChanged(): Long {
        val generation = bootGeneration.next()
        ApiConfig.get().cancelPendingLoads()
        _state.value = Boot.Loading
        AppLog.debugI("echo-switch: request")
        scope.launch {
            val startedAt = System.currentTimeMillis()
            ApiConfig.get().invalidateVodConfig()
            AppLog.debugI("echo-switch: invalidate dt=" + (System.currentTimeMillis() - startedAt) + "ms")
            SearchSourcesState.refresh()
            subscriptionCidFlow.value = CurrentSubscription.cid()
            startInit(forceFresh = true, offline = false, generation = generation)
        }
        return generation
    }

    /** 手动（永久）切换订阅：作废跨源临时切换的待恢复记录，不被退出/冷启恢复覆盖。 */
    fun switchVodSubscription(url: String): Boolean {
        ConfigRepository.clearPendingRestore()
        val followLive = ApiConfig.isLiveFollowVod()
        switchVodSource(url)
        return followLive
    }

    data class TemporarySubscriptionSwitch(val token: String, val generation: Long)

    /**
     * 跨源临时切换：先落盘待恢复快照再切换。返回 token（恢复时校验，防叠加详情/
     * 手动切换后误恢复）与 generation（等 Ready/Error 时只认本次切换的结果，
     * 不吃切换前的旧 Ready）。快照写盘失败返回 null 且不切换。
     */
    fun beginTemporaryVodSwitch(targetCid: String, restoreCid: String): TemporarySubscriptionSwitch? {
        val pending = ConfigRepository.beginPendingRestore(targetCid, restoreCid) ?: return null
        val generation = switchVodSource(targetCid)
        return TemporarySubscriptionSwitch(pending.token, generation)
    }

    fun hasPendingRestore(token: String): Boolean =
        ConfigRepository.pendingRestore()?.token == token

    fun isLatestGeneration(generation: Long): Boolean = bootGeneration.isLatest(generation)

    /**
     * 恢复原订阅（打开失败 / 退出详情）。token 不匹配或无待恢复记录时返回 null 不动作；
     * 成功返回恢复后初始化的 generation，供调用方等 Ready 再继续。
     */
    fun restorePendingSubscription(token: String): Long? {
        val beforeUrl = ConfigRepository.vodUrl()
        val pending = ConfigRepository.restorePendingSnapshot(token) ?: return null
        ApiConfig.get().invalidateLiveConfig()
        if (pending.apiUrl == beforeUrl) {
            // 目标与原订阅同 api_url（线路地址情形），配置未换，只需刷新 cid 投影。
            subscriptionCidFlow.value = CurrentSubscription.cid()
            SearchSourcesState.refresh()
            return bootGeneration.current()
        }
        return onApiUrlChanged()
    }

    private fun switchVodSource(url: String): Long {
        if (ConfigRepository.switchVodSource(url)) {
            ApiConfig.get().invalidateLiveConfig()
            return bootGeneration.current()
        }
        return onApiUrlChanged()
    }

    private fun startInit(forceFresh: Boolean, offline: Boolean, generation: Long = bootGeneration.next()) {
        scope.launch {
            initMutex.withLock {
                if (!offline && !bootGeneration.isLatest(generation)) {
                    return@withLock
                }
                var dataInitOk = offline
                var jarInitOk = offline
                if (!dataInitOk) {
                    val err = awaitLoadConfig(forceFresh)
                    if (err != null) {
                        if (err == "-1") {
                            dataInitOk = true
                            jarInitOk = true
                        } else {
                            if (bootGeneration.isLatest(generation)) {
                                _state.value = Boot.Error(err, generation)
                            }
                            return@withLock
                        }
                    } else {
                        if (!bootGeneration.isLatest(generation)) return@withLock
                        dataInitOk = true
                        if (ApiConfig.get().getSpider().isNullOrEmpty()) jarInitOk = true
                    }
                }
                if (dataInitOk && !jarInitOk) {
                    val err = awaitLoadJar()
                    jarInitOk = true
                    if (!err.isNullOrEmpty() && bootGeneration.isLatest(generation)) toast(err)
                }
                if (dataInitOk && jarInitOk && bootGeneration.isLatest(generation)) {
                    ApiConfig.get().warmSearchSpiders()
                    SearchSourcesState.refresh()
                    _state.value = Boot.Ready(generation)
                    if (!offline && !forceFresh) {
                        scheduleConfigRefresh(generation)
                        scheduleLiveConfigRefresh(generation)
                    }
                }
            }
        }
    }

    private const val CONFIG_CACHE_TTL_MS = 12 * 60 * 60 * 1000L

    private const val CONFIG_REFRESH_DELAY_MS = 4_000L

    private fun scheduleConfigRefresh(generation: Long) {
        scope.launch {
            delay(CONFIG_REFRESH_DELAY_MS)
            if (!bootGeneration.isLatest(generation)) return@launch
            ApiConfig.get().refreshConfigIfChanged { newBody, oldBody ->
                applyRefreshedConfig(newBody, oldBody, generation)
            }
        }
    }

    private fun scheduleLiveConfigRefresh(generation: Long) {
        scope.launch {
            delay(CONFIG_REFRESH_DELAY_MS)
            if (!bootGeneration.isLatest(generation)) return@launch
            ApiConfig.get().refreshLiveConfigIfChanged()
        }
    }

    private fun applyRefreshedConfig(newBody: String, oldBody: String, generation: Long) {
        scope.launch {
            initMutex.withLock {
                if (!bootGeneration.isLatest(generation)) return@withLock
                if (PlaybackPorts.ports?.hasAttachedPage() == true) {
                    AppLog.debugI("echo-config-refresh: deferred")
                    return@withLock
                }
                if (oldBody.isEmpty()) {
                    AppLog.debugI("echo-config-refresh: no baseline")
                    return@withLock
                }
                val apiUrl = KV.get(KVKeys.API_URL, "")
                try {
                    ApiConfig.get().applyRefreshedConfig(apiUrl, newBody)
                } catch (th: Throwable) {
                    AppLog.e("AppBootstrap", th)
                    rollbackConfig(apiUrl, oldBody)
                    return@withLock
                }
                if (!ApiConfig.get().getSpider().isNullOrEmpty()) {
                    val jarErr = try {
                        awaitLoadJar()
                    } catch (th: Throwable) {
                        AppLog.e("AppBootstrap", th)
                        "jar load failed"
                    }
                    if (jarErr != null) {
                        rollbackConfig(apiUrl, oldBody)
                        return@withLock
                    }
                }
                ApiConfig.get().warmSearchSpiders()
                SearchSourcesState.refresh()
                AppLog.debugI("echo-config-refresh: applied")
                _state.value = Boot.Ready(bootGeneration.next())
            }
        }
    }

    private fun rollbackConfig(apiUrl: String, oldBody: String) {
        if (oldBody.isEmpty()) return
        try {
            ApiConfig.get().restoreConfigCache(apiUrl, oldBody)
            ApiConfig.get().applyRefreshedConfig(apiUrl, oldBody)
            AppLog.debugI("echo-config-refresh: rollback")
        } catch (th: Throwable) {
            AppLog.e("AppBootstrap", th)
        }
    }

    private fun useCachedConfig(): Boolean {
        val apiUrl = KV.get(KVKeys.API_URL, "")
        if (!apiUrl.startsWith("http://") && !apiUrl.startsWith("https://")) return false
        val app = AppContextHolder.context() ?: return false
        val cache = File(app.filesDir, requireNotNull(MD5.encode(apiUrl)) { "md5 of api url failed" })
        return cache.exists() &&
            System.currentTimeMillis() - cache.lastModified() < CONFIG_CACHE_TTL_MS
    }

    private suspend fun awaitLoadConfig(forceFresh: Boolean): String? {
        return ApiConfig.get().loadConfig(!forceFresh && useCachedConfig())
    }

    private suspend fun awaitLoadJar(): String? {
        return ApiConfig.get().loadJar(false, ApiConfig.get().getSpider())
    }

    private fun toast(msg: String?) {
        if (msg.isNullOrEmpty()) return
        val context = AppContextHolder.context() ?: return
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
