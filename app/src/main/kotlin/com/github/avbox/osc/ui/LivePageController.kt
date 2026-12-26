package com.github.avbox.osc.ui

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import com.github.avbox.osc.ui.platform.PlatformToast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.github.avbox.osc.R
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.ui.base.BaseActivity
import com.github.avbox.osc.bean.EpgInfo
import com.github.avbox.osc.bean.LiveChannelItem
import com.github.avbox.osc.bean.LiveSettingGroup
import com.github.avbox.osc.data.settings.LiveSettingsStore
import com.github.avbox.osc.data.settings.ThemeSettingsStore
import com.github.avbox.osc.player.KernelDecision
import com.github.avbox.osc.player.KernelReusePolicy
import com.github.avbox.osc.player.LivePlayerManager
import com.github.avbox.osc.player.PlayerKernelView
import com.github.avbox.osc.player.PlaybackService
import com.github.avbox.osc.player.controller.ComposeLiveController
import com.github.avbox.osc.player.engine.MediaSources
import com.github.avbox.osc.player.core.PlayState
import com.github.avbox.osc.ui.theme.SystemDarkState
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.KV
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 直播宿主控制器：原 LivePlayActivity 全部播放/频道/EPG/设置
 * 逻辑抽出，独立 Activity 与 pager 内嵌页共用同一实现。
 * embedded=true 时退出走 [onExit]（回首页 tab）而非 finish，
 * 非全屏系统栏外观恢复宿主主题口径（Main 同款明暗）；
 * 全屏隐藏系统栏直接走 insets（MainActivity.hideSysBar 为空实现，
 * 不能依赖宿主覆写）。
 */
internal class LivePageController(
    private val activity: BaseActivity,
    val vm: LivePlayViewModel,
    private val embedded: Boolean,
    private val onExit: () -> Unit,
) {

    companion object {
        private const val TAG = "LivePageController"
        private const val SYSBAR_APPEARANCE_REASSERT_DELAY_MS = 400L
        private const val CONNECT_TIMEOUT_SWITCH_DELAY = 3500L
        private val FORMAT_DATE1 = SimpleDateFormat("MM-dd", Locale.getDefault())
    }


    private val fullScreen: Boolean get() = vm.state.value.frame.fullScreen
    private val currentChannelGroupIndex: Int get() = vm.state.value.channelList.playingGroupIndex
    private val currentLiveChannelIndex: Int get() = vm.state.value.channelList.playingChannelIndex
    private val currentLiveChannelItem: LiveChannelItem? get() = vm.state.value.channelList.playingChannel
    private val selectedChannelGroupIndex: Int get() = vm.state.value.channelList.tappedGroupIndex
    private var kernelView: PlayerKernelView? = null
    private var liveController: ComposeLiveController? = null
    private val handler = Handler(Looper.getMainLooper())
    @Volatile
    private var sourceSwitchJob: Job? = null
    private val livePlayerManager = LivePlayerManager()
    private var exitingLivePlay = false
    private var nowday = Date()

    private val epgController = LiveEpgController(object : LiveEpgController.Host {
        override fun currentChannel(): LiveChannelItem? = currentLiveChannelItem

        override fun currentChannelHasLogo(): Boolean = !vm.state.value.epg.logoUrl.isNullOrEmpty()

        override fun onEpgListChanged(list: ArrayList<EpgInfo>) {
            vm.setEpgList(list)
        }

        override fun onEpgSettled() {
            overlay.updateChannelInfoUi()
        }
    })

    private val liveHost = object :
        LiveOverlayController.Host,
        LiveCatchupController.Host,
        LiveChannelSourceLoader.Host {

        override fun text(resId: Int, vararg args: Any): String = activity.getString(resId, *args)

        override fun videoView(): PlayerKernelView? = kernelView

        override fun cachedEpg(channelName: String): List<EpgInfo>? = epgController.cachedEpg(channelName)

        override fun releasePlayerKernel() {
            this@LivePageController.releasePlayerKernel()
        }

        override fun liveChannelHeader(): HashMap<String, String>? = this@LivePageController.liveChannelHeader()

        override fun updateLogoUrl(url: String?) {
            vm.updateLogoUrl(url)
        }

        override fun loadEpgAfterChannelStarted() {
            epgController.loadAfterChannelStarted()
        }

        override fun initPlayer(view: PlayerKernelView) {
            livePlayerManager.init(view)
        }

        override fun initCatchup() {
            catchupController.initLiveObj()
        }

        override fun cancelEpgPending() {
            epgController.cancelPending()
        }

        override fun cancelSourceSwitch() = cancelSourceSwitchCountdown()

        override fun isNeedInputPassword(groupIndex: Int): Boolean = this@LivePageController.isNeedInputPassword(groupIndex)

        override fun selectChannelGroup(groupIndex: Int, liveChannelIndex: Int) {
            this@LivePageController.selectChannelGroup(groupIndex, liveChannelIndex)
        }

        override fun initLiveSettingGroupList() {
            this@LivePageController.initLiveSettingGroupList()
        }

        override fun onSettingsInputsChanged() {
            this@LivePageController.onSettingsInputsChanged()
        }

        override fun toast(msg: String) {
            PlatformToast.show(msg)
        }
    }

    internal lateinit var overlay: LiveOverlayController

    internal lateinit var catchupController: LiveCatchupController

    internal lateinit var channelSourceLoader: LiveChannelSourceLoader

    private var started = false
    private var pageActive = false

    /** 首次进入直播页才启动（频道加载+内核），避免 pager 预组合时后台播直播。 */
    fun start() {
        if (started) return
        started = true
        applyStatusBarAppearance()
        vm.attachSettingsSource(settingSource)
        overlay = LiveOverlayController(vm, liveHost, handler, activity.lifecycleScope)
        catchupController = LiveCatchupController(vm, liveHost, overlay)
        channelSourceLoader = LiveChannelSourceLoader(vm, liveHost, overlay)
        syncLandscapeNow()
        epgController.reloadAddress()
        nowday = Date()
        epgController.epgDayPresented = FORMAT_DATE1.format(nowday)
        initVideoView()
        channelSourceLoader.initLiveChannelList()
        initLiveSettingGroupList()
    }

    /** pager 页激活/离开：离开暂停（不释放，下次回来续播），回来走 takeover 恢复。 */
    fun setPageActive(active: Boolean) {
        if (pageActive == active) return
        pageActive = active
        if (active) {
            start()
            onResume()
        } else if (started) {
            kernelView?.pause()
            if (fullScreen) applyFullscreen(false)
        }
    }

    /** 返回键：抽屉/全屏/回看逐层退，根层走 onExit（Activity finish / pager 回首页）。 */
    fun handleBack() {
        when {
            vm.state.value.epg.sheetVisible -> vm.hideEpgSheet()
            vm.state.value.settings.sheetVisible -> vm.hideSettingsSheet()
            fullScreen -> applyFullscreen(false)
            vm.state.value.timeshift.isBackState -> catchupController.backToLiveFromEpg()
            else -> {
                exitingLivePlay = true
                onExit()
            }
        }
    }

    fun onResume() {
        if (!started) return
        applyStatusBarAppearance()
        exitingLivePlay = false
        val takenOverByVod = PlaybackService.peek()?.enterLiveState() ?: false
        rebindLiveControllerIfNeeded()
        if (takenOverByVod) {
            replayCurrentChannelAfterTakeover()
        } else {
            kernelView?.resume()
        }
    }

    fun onPause() {
        if (!exitingLivePlay) kernelView?.pause()
    }

    fun destroy() {
        if (!started) return
        overlay.hideSwitchChannelSnapshot()
        PlaybackService.peek()?.exitLive()
        kernelView = null
        handler.removeCallbacksAndMessages(null)
        epgController.cancelAll()
        channelSourceLoader.cancelAll()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(
            activity.window,
            activity.window.decorView,
        )
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun initVideoView() {
        val controller = ComposeLiveController(activity)
        controller.listener = liveControlListener
        liveController = controller
        val view = PlaybackService.engine(activity).also { it.enterLive() }.player()
        view.setVideoController(controller)
        view.setProgressSink(null)
        kernelView = view
    }

    private fun rebindLiveControllerIfNeeded() {
        val view = kernelView ?: return
        val controller = liveController ?: return
        if (view.videoController !== controller) {
            view.setVideoController(controller)
            AppLog.i("echo-p4 re-bind live controller")
        }
    }

    private fun replayCurrentChannelAfterTakeover() {
        val item = currentLiveChannelItem ?: return
        val videoView = kernelView ?: return
        vm.setLookBackIndex(-1)
        vm.setShiyi(false)
        vm.setTimeshiftBack(false)
        vm.setOverlayVisible(false)
        overlay.stopTimeshiftTicker()
        overlay.hideSwitchChannelSnapshot()
        videoView.setUrl(item.urlAt(vm.currentSourceIndex()), liveChannelHeader())
        videoView.start()
        overlay.showResolutionAfterChannelSwitch()
        catchupController.loadEpgAfterChannelStarted()
    }

    internal fun releasePlayerKernel() {
        val eng = PlaybackService.peek()
        if (eng != null && !eng.isReleased()) eng.releasePlayer()
        else kernelView?.release()
    }

    private val liveControlListener = object : ComposeLiveController.LiveControlListener {
        override fun onSingleTap(): Boolean {
            if (fullScreen) {
                if (vm.toggleOverlay()) overlay.scheduleOverlayHide()
            } else {
                applyFullscreen(true)
            }
            return true
        }

        override fun onLongPress() {
            if (vm.state.value.timeshift.isBackState) {
                vm.setOverlayVisible(true)
                overlay.scheduleOverlayHide()
            } else {
                openSettingsSheet()
            }
        }

        override fun onPlayStateChanged(playState: PlayState) {
            vm.onPlayStateChanged(playState)
            handleAutoSourceSwitch(playState)
        }

        override fun onHorizontalFling(direction: Int) {
            if (direction > 0) playNext() else playPrevious()
        }

        override fun onGesturePercent(isBrightness: Boolean, percent: Int) {
            overlay.showGestureHint(isBrightness, percent)
        }
    }

    private fun handleAutoSourceSwitch(state: PlayState) {
        cancelSourceSwitchCountdown()
        when (state) {
            PlayState.IDLE, PlayState.PAUSED -> {}
            PlayState.PREPARED, PlayState.BUFFERED, PlayState.PLAYING -> {
                overlay.onPlaybackStarted()
                vm.resetSourceSwitchAttempts()
            }
            PlayState.ERROR, PlayState.COMPLETED -> {
                overlay.hideSwitchChannelSnapshot()
                startSourceSwitchCountdown(CONNECT_TIMEOUT_SWITCH_DELAY)
            }
            PlayState.PREPARING, PlayState.BUFFERING -> {
                startSourceSwitchCountdown(ApiConfig.get().liveConnectTimeoutSeconds * 1000L)
            }
            else -> AppLog.i("echo-Unexpected live_play state: $state")
        }
    }

    fun applyFullscreen(full: Boolean) {
        if (fullScreen == full) return
        vm.setRotating(full != (activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE))
        vm.setFullscreen(full)
        activity.requestedOrientation = if (full) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            activity.orientationPolicyValue()
        }
        if (full) {
            vm.setOverlayVisible(true)
            overlay.scheduleOverlayHide()
            hideSystemBars()
        } else {
            vm.setOverlayVisible(false)
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            controller.show(WindowInsetsCompat.Type.navigationBars())
            activity.applyHideStatusBarPref()
            applyStatusBarAppearance()
            activity.window.decorView.postDelayed({
                if (!activity.isFinishing && !activity.isDestroyed) applyStatusBarAppearance()
            }, SYSBAR_APPEARANCE_REASSERT_DELAY_MS)
        }
    }

    private fun applyStatusBarAppearance() {
        if (embedded && !fullScreen) {
            val light = !ThemeSettingsStore.current.isDark(SystemDarkState.isDark)
            WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .apply {
                    isAppearanceLightStatusBars = light
                    isAppearanceLightNavigationBars = light
                }
            return
        }
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = !ThemeSettingsStore.current.isDark(SystemDarkState.isDark)
        }
    }

    fun onConfigurationChanged() {
        vm.setRotating(false)
        syncLandscapeNow()
        applyStatusBarAppearance()
    }

    fun isFullBox(): Boolean = vm.state.value.frame.isFullBox

    private fun syncLandscapeNow() {
        val landNow = activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        vm.setLandscapeNow(landNow)
    }

    private fun playChannel(channelGroupIndex: Int, liveChannelIndex: Int, changeSource: Boolean): Boolean {
        if ((channelGroupIndex == currentChannelGroupIndex && liveChannelIndex == currentLiveChannelIndex && !changeSource)
            || (changeSource && currentLiveChannelItem?.sourceNum == 1)
        ) {
            return true
        }
        val groupChannels = channelSourceLoader.getLiveChannels(channelGroupIndex)
        if (groupChannels == null || groupChannels.isEmpty() || liveChannelIndex < 0 || liveChannelIndex >= groupChannels.size) {
            return false
        }
        val showPreviousFrame = currentLiveChannelItem != null && kernelView?.isPlaying == true
        val previousLivePlayerType = livePlayerManager.livePlayerType
        if (!changeSource) {
            vm.setPlayingGroupIndex(channelGroupIndex)
            vm.setPlayingChannelIndex(liveChannelIndex)
            vm.setPlayingChannel(channelSourceLoader.getLiveChannels(currentChannelGroupIndex)?.get(currentLiveChannelIndex))
            vm.updateSourceIndex(vm.consumePendingSourceIndex())
            KV.put(KVKeys.LIVE_CHANNEL, currentLiveChannelItem?.channelName ?: "")
            requestChannelScroll()
        }
        vm.setEpgChannelName(currentLiveChannelItem?.channelName.orEmpty())
        onSettingsInputsChanged()
        vm.setLookBackIndex(-1)
        vm.setShiyi(false)
        vm.setTimeshiftBack(false)
        vm.setOverlayVisible(false)
        overlay.stopTimeshiftTicker()
        val item = currentLiveChannelItem ?: return false
        item.include_back = canCurrentChannelCatchup()
        vm.setCanCatchup(item.include_back)
        overlay.updateChannelInfoUi()
        val videoView = kernelView
        if (videoView != null) {
            val rebuildKernel = videoView.consumeKernelRebuildRequired()
            val reusePlayer = KernelReusePolicy.decide(videoView.mediaPlayer != null, rebuildKernel, false,
                    canReusePlayer(previousLivePlayerType)) == KernelDecision.REUSE
            val keepExoFrame = reusePlayer
            if (showPreviousFrame && !keepExoFrame) {
                overlay.showSwitchChannelSnapshot()
            } else {
                overlay.hideSwitchChannelSnapshot()
            }
            val liveUrl = item.urlAt(vm.currentSourceIndex())
            if (reusePlayer) {
                videoView.setUrl(liveUrl, liveChannelHeader())
                videoView.replay(true)
            } else {
                releasePlayerKernel()
                videoView.setUrl(liveUrl, liveChannelHeader())
                videoView.start()
            }
            overlay.showResolutionAfterChannelSwitch()
        }
        catchupController.loadEpgAfterChannelStarted()
        return true
    }

    private fun canReusePlayer(previousLivePlayerType: Int): Boolean {
        val videoView = kernelView ?: return false
        return videoView.playState != PlayState.IDLE &&
                previousLivePlayerType == livePlayerManager.livePlayerType
    }

    private fun playNext() {
        if (!isCurrentLiveChannelValid()) return
        val next = nextChannel(1)
        playChannel(next[0], next[1], false)
    }

    private fun playPrevious() {
        if (!isCurrentLiveChannelValid()) return
        val next = nextChannel(-1)
        playChannel(next[0], next[1], false)
    }

    private fun playNextSource() {
        if (!isCurrentLiveChannelValid()) return
        val item = currentLiveChannelItem ?: return
        val num = item.sourceNum
        val next = if (num > 0) (vm.currentSourceIndex() + 1) % num else vm.currentSourceIndex() + 1
        vm.updateSourceIndex(next)
        playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true)
    }

    private fun startSourceSwitchCountdown(delayMs: Long) {
        sourceSwitchJob?.cancel()
        sourceSwitchJob = activity.lifecycleScope.launch {
            delay(delayMs)
            val attempts = vm.bumpSourceSwitchAttempts()
            if (currentLiveChannelItem?.sourceNum == attempts) {
                vm.resetSourceSwitchAttempts()
                val next = nextChannel(if (LiveSettingsStore.current.channelReverse) -1 else 1)
                playChannel(next[0], next[1], false)
            } else {
                playNextSource()
            }
        }
    }

    private fun cancelSourceSwitchCountdown() {
        sourceSwitchJob?.cancel()
        sourceSwitchJob = null
    }

    private fun nextChannel(direction: Int): IntArray {
        return LiveChannelNavigator.nextPosition(
            groups = vm.channelGroups(),
            currentGroupIndex = currentChannelGroupIndex,
            currentChannelIndex = currentLiveChannelIndex,
            direction = direction,
            crossGroup = LiveSettingsStore.current.crossGroup,
            channelsOf = { groupIndex -> channelSourceLoader.getLiveChannels(groupIndex) },
        )
    }

    private fun isCurrentLiveChannelValid(): Boolean {
        if (currentLiveChannelItem == null) {
            PlatformToast.show(activity.getString(R.string.live_please_select_channel))
            return false
        }
        return true
    }

    internal fun selectChannelGroup(groupIndex: Int, liveChannelIndex: Int) {
        vm.setTappedGroupIndex(groupIndex)
        if (isNeedInputPassword(groupIndex)) {
            showPasswordDialog(groupIndex, liveChannelIndex)
            return
        }
        if (liveChannelIndex > -1) {
            loadChannelGroupDataAndPlay(groupIndex, liveChannelIndex)
        } else {
            expandChannelGroup(groupIndex)
        }
    }

    // 分类单选筛选：null=全部（展开全部未锁定组），
    // 单组=只展开该组；锁定组先密码，切组不打断播放。
    fun selectGroupFilter(groupIndex: Int?) {
        if (groupIndex == null) {
            val unlocked = vm.channelGroups()
                .filter { !vm.state.value.channelList.lockedGroups.contains(it.groupIndex) }
                .map { it.groupIndex }
                .toSet()
            vm.setExpandedGroups(unlocked)
            return
        }
        if (isNeedInputPassword(groupIndex)) {
            showPasswordDialog(groupIndex, -1)
            return
        }
        vm.setExpandedGroups(setOf(groupIndex))
    }

    fun toggleChannelGroup(groupIndex: Int) {
        if (isChannelGroupExpanded(groupIndex)) {
            collapseChannelGroup(groupIndex)
            return
        }
        if (isNeedInputPassword(groupIndex)) {
            showPasswordDialog(groupIndex, -1)
            return
        }
        expandChannelGroup(groupIndex)
    }

    internal fun isChannelGroupExpanded(groupIndex: Int): Boolean =
        vm.state.value.channelList.expandedGroups.contains(groupIndex)

    internal fun expandChannelGroup(groupIndex: Int) {
        if (isChannelGroupExpanded(groupIndex)) return
        vm.expandChannelGroup(groupIndex)
    }

    private fun collapseChannelGroup(groupIndex: Int) {
        vm.collapseChannelGroup(groupIndex)
    }

    private fun requestChannelScroll() {
        vm.requestChannelScroll()
    }

    fun selectChannel(groupIndex: Int, position: Int) {
        vm.setTappedGroupIndex(groupIndex)
        clickLiveChannel(position)
    }

    private fun clickLiveChannel(position: Int) {
        playChannel(selectedChannelGroupIndex, position, false)
    }

    private fun loadChannelGroupDataAndPlay(groupIndex: Int, liveChannelIndex: Int) {
        vm.setTappedGroupIndex(groupIndex)
        expandChannelGroup(groupIndex)
        requestChannelScroll()
        if (liveChannelIndex > -1) {
            clickLiveChannel(liveChannelIndex)
        }
    }

    private fun showPasswordDialog(groupIndex: Int, liveChannelIndex: Int) {
        vm.updatePasswordDialogTarget(groupIndex to liveChannelIndex)
    }

    internal fun onPasswordConfirmed(password: String) {
        val target = vm.state.value.passwordDialogTarget ?: return
        vm.updatePasswordDialogTarget(null)
        val groupIndex = target.first
        if (password == vm.channelGroups().getOrNull(groupIndex)?.groupPassword) {
            vm.confirmPasswordGroup(groupIndex)
            if (target.second < 0) {
                // 分类筛选入口：确认后只展开该组，不自动播放。
                vm.setExpandedGroups(setOf(groupIndex))
            } else {
                loadChannelGroupDataAndPlay(groupIndex, target.second)
            }
        } else {
            PlatformToast.showError(activity.getString(R.string.live_wrong_password))
        }
    }

    internal fun isNeedInputPassword(groupIndex: Int): Boolean {
        val group = vm.channelGroups().getOrNull(groupIndex) ?: return false
        return group.groupPassword.orEmpty().isNotEmpty() && !isPasswordConfirmed(groupIndex)
    }

    private fun isPasswordConfirmed(groupIndex: Int): Boolean =
        vm.state.value.channelList.confirmedPasswordGroups.contains(groupIndex)

    fun getLiveChannels(groupIndex: Int): ArrayList<LiveChannelItem>? =
        channelSourceLoader.getLiveChannels(groupIndex)

    internal fun loadLiveConfigOnEnter() = channelSourceLoader.loadLiveConfigOnEnter()

    private fun setEmptyLiveChannelList(releasePlayer: Boolean = true) =
        channelSourceLoader.setEmptyLiveChannelList(releasePlayer)

    internal fun initLiveSettingGroupList() {
        vm.updateSettingGroups(ApiConfig.get().liveSettingGroupList)
    }

    private fun loadCurrentSourceList() {
        vm.updateCurrentSourceItems(
            LiveSettingsRules.sourceItems(currentLiveChannelItem?.channelSourceNames)
        )
    }

    internal fun openSettingsSheet() {
        ApiConfig.get().refreshLiveApiHistoryItems()
        initLiveSettingGroupList()
        loadCurrentSourceList()
        vm.onSettingsOpened()
    }

    internal fun removeLiveConfigHistory(itemIndex: Int) {
        vm.onSettingRemoved(itemIndex, settingHost)
    }

    internal fun onSettingsInputsChanged() {
        vm.onSettingsInputsChanged()
    }

    private val settingSource = object : LiveSettingsSource {
        override fun settingGroups(): List<LiveSettingGroup> = vm.settingGroups()

        override fun playerScale(): Int = livePlayerManager.livePlayerScale

        override fun playerType(): Int = livePlayerManager.livePlayerType

        override fun connectTimeoutIndex(): Int = LiveSettingsStore.current.connectTimeoutIndex

        override fun switchChecked(position: Int): Boolean = when (position) {
            0 -> LiveSettingsStore.current.showTime
            1 -> LiveSettingsStore.current.showNetSpeed
            2 -> LiveSettingsStore.current.channelReverse
            3 -> LiveSettingsStore.current.crossGroup
            else -> false
        }

        override fun liveGroupIndex(): Int = ApiConfig.liveGroupIndex

        override fun configIndex(): Int = LiveSettingsRules.currentConfigIndex(
            ApiConfig.isLiveFollowVod(),
            ApiConfig.get().liveConfigUrls(),
            KV.get(KVKeys.LIVE_API_URL, ""),
        )

        override fun isLiveApiLineMode(): Boolean = ApiConfig.get().isLiveApiLineMode()
    }

    internal fun clickSettingItem(groupIndex: Int, position: Int) {
        vm.onSettingClicked(groupIndex, position, settingHost)
    }

    private val settingHost = object : LivePlayViewModel.Host {
        override fun currentChannelItem(): LiveChannelItem? = currentLiveChannelItem

        override fun currentPlayerScale(): Int = livePlayerManager.livePlayerScale

        override fun currentPlayerType(): Int = livePlayerManager.livePlayerType

        override fun replayCurrentChannel() {
            playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true)
        }

        override fun applyPlayerScale(position: Int) {
            kernelView?.let { livePlayerManager.changeLivePlayerScale(it, position) }
        }

        override fun applyPlayerType(position: Int) {
            val videoView = kernelView ?: return
            releasePlayerKernel()
            livePlayerManager.changeLivePlayerType(videoView, position)
            currentLiveChannelItem?.let { videoView.setUrl(it.urlAt(vm.currentSourceIndex()), liveChannelHeader()) }
            videoView.start()
        }

        override fun releasePlayerKernel() {
            this@LivePageController.releasePlayerKernel()
        }

        override fun refreshChannelListAndPlay(channelName: String?, sourceIndex: Int) {
            channelSourceLoader.refreshLiveChannelListAndPlay(channelName, sourceIndex)
        }

        override fun setEmptyChannelList(releasePlayer: Boolean) {
            setEmptyLiveChannelList(releasePlayer)
        }

        override fun removeConfigHistory(itemIndex: Int) {
            if (ApiConfig.get().isLiveApiLineMode()) {
                PlatformToast.show(activity.getString(R.string.live_repo_entry_not_deletable))
                return
            }
            val history = KV.get(KVKeys.LIVE_API_HISTORY, ArrayList<String>())
            if (itemIndex < 0 || itemIndex >= history.size) return
            if (history[itemIndex] == KV.get(KVKeys.LIVE_API_URL, "")) {
                PlatformToast.show(activity.getString(R.string.live_active_config_not_deletable))
                return
            }
            history.removeAt(itemIndex)
            KV.put(KVKeys.LIVE_API_HISTORY, history)
            ApiConfig.get().refreshLiveApiHistoryItems()
            initLiveSettingGroupList()
            loadCurrentSourceList()
            onSettingsInputsChanged()
            PlatformToast.show(activity.getString(R.string.toast_removed_from_history))
        }

        override fun toast(msg: String) {
            PlatformToast.show(msg)
        }

        override fun isFinishing(): Boolean = activity.isFinishing
    }

    private fun liveWebHeader(): HashMap<String, String>? {
        return KV.get(KVKeys.LIVE_WEB_HEADER)
    }

    internal fun liveChannelHeader(): HashMap<String, String>? {
        val item = currentLiveChannelItem ?: return liveWebHeader()
        val header = HashMap<String, String>()
        liveWebHeader()?.let { header.putAll(it) }
        item.headers?.let { header.putAll(it) }
        if (item.channelFormat.orEmpty().isNotEmpty()) {
            header[MediaSources.HEADER_FORMAT] = item.channelFormat.orEmpty()
        }
        return if (header.isEmpty()) null else header
    }

    internal fun onEpgRowClicked(position: Int): Boolean = catchupController.onEpgRowClicked(position)

    fun onTimeshiftSeek(progress: Float) {
        overlay.onTimeshiftSeek(progress)
    }

    fun onTimeshiftTogglePlay() {
        overlay.onTimeshiftTogglePlay()
    }

    internal fun canCurrentChannelCatchup(): Boolean = catchupController.canCurrentChannelCatchup()

    fun liveActions(): LivePlayActions = LivePlayActions(
        page = LivePageActions(
            onRetryLoad = { loadLiveConfigOnEnter() },
            onPasswordConfirm = { onPasswordConfirmed(it) },
            onPasswordDismiss = {
                vm.updatePasswordDialogTarget(null)
                vm.pendingSourceIndex = 0
            },
            // 顶栏换源（第 22 条）：开弹窗前刷新配置
            // 列表，点选复用设置组 6 切换链（页内切换
            // +重载频道，当前播放中断重连同存量口径）。
            onOpenConfigMenu = {
                ApiConfig.get().refreshLiveApiHistoryItems()
                vm.refreshLiveConfigs()
            },
            onSwitchLiveConfig = { position ->
                clickSettingItem(LiveSettingsSnapshot.CONFIG_GROUP_INDEX, position)
            },
            onOpenConfigManage = { ConfigManageActivity.start(activity) },
        ),
        player = LivePlayerActions(
            videoView = { kernelView },
            onExitFullscreen = { applyFullscreen(false) },
            onEnterFullscreen = { applyFullscreen(true) },
            onEpgSheetOpen = { vm.showEpgSheet() },
            onSettingsSheetOpen = { openSettingsSheet() },
            onTimeshiftSeek = { onTimeshiftSeek(it) },
            onTimeshiftTogglePlay = { onTimeshiftTogglePlay() },
        ),
        epg = LiveEpgActions(
            onDismiss = { vm.hideEpgSheet() },
            onRowClicked = { onEpgRowClicked(it) },
        ),
        list = LiveChannelListActions(
            onSelectGroupFilter = { selectGroupFilter(it) },
            onSelectChannel = { groupIndex, position -> selectChannel(groupIndex, position) },
        ),
        settings = LiveSettingsActions(
            onDismiss = { vm.hideSettingsSheet() },
            onItemClick = { groupIndex, itemIndex -> clickSettingItem(groupIndex, itemIndex) },
            onItemLongClick = { removeLiveConfigHistory(it) },
        ),
    )

}
