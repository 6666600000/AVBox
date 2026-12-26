package com.github.avbox.osc.ui.platform

import com.github.avbox.osc.ui.md3host.SnackbarDuration
import com.github.avbox.osc.ui.md3host.SnackbarHostState
import com.github.avbox.osc.ui.md3host.SnackbarKind
import com.github.avbox.osc.ui.md3host.SnackbarResult
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Snackbar 语义/撤销状态机锁（偏差第 35 条）：未标语义
 * 默认 Plain 纯文字；撤销动作回 ActionPerformed、关闭
 * （超时/横滑同路）回 Dismissed，通道层据此分走恢复与
 * 真删清理，两者只走其一。
 */
class SnackbarHostStateTest {

    @Test
    fun plainByDefault_noAction() = runBlocking {
        val state = SnackbarHostState()
        val result = async { state.showSnackbar(message = "hi") }
        yield()
        val data = state.newestSnackbarData()
        assertEquals(SnackbarKind.Plain, data?.visuals?.kind)
        assertNull(data?.visuals?.actionLabel)
        assertEquals(SnackbarDuration.Short, data?.visuals?.duration)
        data?.dismiss()
        assertEquals(SnackbarResult.Dismissed, result.await())
    }

    @Test
    fun undoable_successKind_actionPerforms() = runBlocking {
        val state = SnackbarHostState()
        val result = async {
            state.showSnackbar(
                message = "已从历史中删除",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short,
                kind = SnackbarKind.Success,
            )
        }
        yield()
        val data = state.newestSnackbarData()
        assertEquals(SnackbarKind.Success, data?.visuals?.kind)
        assertEquals("撤销", data?.visuals?.actionLabel)
        data?.performAction()
        assertEquals(SnackbarResult.ActionPerformed, result.await())
        // 已定案后再 dismiss 不改结果（恢复/真删只走其一）。
        data?.dismiss()
        assertEquals(SnackbarResult.ActionPerformed, result.await())
    }

    @Test
    fun errorKind_dismissCommits() = runBlocking {
        val state = SnackbarHostState()
        val result = async {
            state.showSnackbar(message = "密码错误", kind = SnackbarKind.Error)
        }
        yield()
        val data = state.newestSnackbarData()
        assertEquals(SnackbarKind.Error, data?.visuals?.kind)
        data?.dismiss()
        assertEquals(SnackbarResult.Dismissed, result.await())
    }
}
