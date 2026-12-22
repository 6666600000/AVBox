package com.github.avbox.osc.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 单槽宿主状态机语义锁：官方 WindowBottomSheet/WindowDialog 只
 * 提供 show/onDismissFinished，关闭回调时机由 SheetHostState 决定。
 */
class SheetHostStateTest {

    private fun request(
        id: Any,
        dismissible: Boolean = true,
        onDismiss: () -> Unit = {},
    ) = SheetRequest(
        id = id,
        onDismissRequest = onDismiss,
        modifier = Modifier,
        title = null,
        containerColor = null,
        isScrollable = true,
        headerContent = null,
        variant = SheetVariant.BOTTOM,
        dismissible = dismissible,
        endMaxWidth = 640.dp,
        content = {},
    )

    @Test
    fun userDismiss_notifiesOnlyAfterFinish() {
        val state = SheetHostState()
        var notified = 0
        val id = Any()
        state.submit(request(id) { notified++ })

        state.requestDismiss(id)
        assertTrue(state.closing)
        assertEquals(0, notified)

        state.finish(id)
        assertEquals(1, notified)
        assertNull(state.request)
        assertFalse(state.closing)
    }

    @Test
    fun dismissThen_runsActionAfterFinishWithoutNotify() {
        val state = SheetHostState()
        var notified = 0
        var acted = 0
        val id = Any()
        state.submit(request(id) { notified++ })

        state.dismissThen(id) { acted++ }
        assertTrue(state.closing)
        assertEquals(0, acted)

        state.finish(id)
        assertEquals(1, acted)
        assertEquals(0, notified)
        assertNull(state.request)
    }

    @Test
    fun externalClear_animatesOutWithoutNotify() {
        val state = SheetHostState()
        var notified = 0
        val id = Any()
        state.submit(request(id) { notified++ })

        state.clear(id)
        assertTrue(state.closing)
        state.finish(id)
        assertEquals(0, notified)
        assertNull(state.request)
    }

    @Test
    fun nonDismissible_userDismissNotifiesButStays_externalClearDropsImmediately() {
        val state = SheetHostState()
        var notified = 0
        val id = Any()
        val req = request(id, dismissible = false) { notified++ }
        state.submit(req)

        state.requestDismiss(id)
        assertEquals(1, notified)
        assertFalse(state.closing)
        assertSame(req, state.request)

        state.clear(id)
        assertNull(state.request)
        assertFalse(state.closing)
    }

    @Test
    fun submitSameIdWhileClosing_doesNotReopen() {
        val state = SheetHostState()
        val id = Any()
        state.submit(request(id))
        state.requestDismiss(id)
        assertTrue(state.closing)

        val updated = request(id)
        state.submit(updated)
        assertTrue(state.closing)
        assertSame(updated, state.request)
    }

    @Test
    fun latePanelCollapseAfterFinish_doesNotRestoreBlur() {
        val state = SheetHostState()
        val id = Any()
        state.submit(request(id))
        state.updatePanelCollapse(0f)
        assertEquals(0f, state.panelCollapse.value, 0f)

        state.requestDismiss(id)
        state.finish(id)
        assertEquals(1f, state.panelCollapse.value, 0f)

        // snapshotFlow 迟到值不得在请求 drop 后把模糊写回来。
        state.updatePanelCollapse(0.2f)
        assertEquals(1f, state.panelCollapse.value, 0f)
    }

    @Test
    fun submitNewId_replacesSingleSlotAndResetsClosing() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        state.submit(request(first))
        state.requestDismiss(first)
        assertTrue(state.closing)

        val replacement = request(second)
        state.submit(replacement)
        assertFalse(state.closing)
        assertSame(replacement, state.request)

        // 旧请求的迟到 clear/finish 不得影响新请求。
        state.clear(first)
        state.finish(first)
        assertSame(replacement, state.request)
        assertFalse(state.closing)
    }
}
