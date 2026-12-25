package com.github.avbox.osc.ui

import android.content.res.Configuration
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.avbox.osc.R
import com.github.avbox.osc.ui.base.BaseActivity
import com.github.avbox.osc.ui.components.SheetHostScaffold
import com.github.avbox.osc.ui.settings.AppThemeHost

/**
 * 独立直播 Activity（默认启动直播/外部入口保留）：播放宿主逻辑
 * 已抽到 [LivePageController] 与 pager 内嵌直播页共用，本类只
 * 承接窗口/生命周期/返回键转发。
 */
class LivePlayActivity : BaseActivity() {

    private val vm: LivePlayViewModel by viewModels()

    private lateinit var controller: LivePageController

    override fun shouldRefreshAutoSize(): Boolean = true

    override fun hideSysBar() {
        if (vm.state.value.frame.fullScreen) super.hideSysBar()
    }

    override fun keepStatusBarHidden(): Boolean = vm.state.value.frame.fullScreen

    override fun init() {
        enableTransparentEdgeToEdge()
        controller = LivePageController(
            activity = this,
            vm = vm,
            embedded = false,
            onExit = { finish() },
        )
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                controller.handleBack()
            }
        })
        controller.start()
        findViewById<ComposeView>(R.id.compose_view).setContent {
            AppThemeHost(manageStatusBarIcons = false) {
                SheetHostScaffold {
                    val state by vm.state.collectAsStateWithLifecycle()
                    LiveScreen(state = state, actions = remember { controller.liveActions() })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        controller.onResume()
    }

    override fun onPause() {
        super.onPause()
        controller.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        controller.destroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        controller.onConfigurationChanged()
    }
}
