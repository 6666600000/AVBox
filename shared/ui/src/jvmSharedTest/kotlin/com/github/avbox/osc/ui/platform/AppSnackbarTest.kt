package com.github.avbox.osc.ui.platform

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Snackbar 底部避让注册表语义锁：悬浮导航栏高度只抬高同根
 * Snackbar，多条取最大，注销后恢复，不串到其他根作用域。
 */
class AppSnackbarTest {

    @Test
    fun bottomAvoidance_scopedPerRootAndMaxWins() {
        val mainScope = AppSnackbar.nextScopeId()
        val detailScope = AppSnackbar.nextScopeId()
        assertEquals(0.dp, AppSnackbar.bottomAvoidanceFor(mainScope))

        val nav = AppSnackbar.registerBottomAvoidance(mainScope, 66.dp)
        val extra = AppSnackbar.registerBottomAvoidance(mainScope, 80.dp)
        try {
            assertEquals(80.dp, AppSnackbar.bottomAvoidanceFor(mainScope))
            // 其他根（详情/播放器）不受主页导航栏高度串扰。
            assertEquals(0.dp, AppSnackbar.bottomAvoidanceFor(detailScope))
            assertEquals(0.dp, AppSnackbar.bottomAvoidanceFor(null))
        } finally {
            AppSnackbar.unregisterBottomAvoidance(extra)
        }
        try {
            assertEquals(66.dp, AppSnackbar.bottomAvoidanceFor(mainScope))
        } finally {
            AppSnackbar.unregisterBottomAvoidance(nav)
        }
        assertEquals(0.dp, AppSnackbar.bottomAvoidanceFor(mainScope))
    }
}
