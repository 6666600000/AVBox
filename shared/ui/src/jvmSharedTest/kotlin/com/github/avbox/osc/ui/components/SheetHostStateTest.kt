package com.github.avbox.osc.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.github.avbox.osc.ui.md3glass.GlassPopupSizing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 弹窗栈宿主状态机语义锁：官方 GlassBottomSheet/GlassDialog 只
 * 提供 show/onDismissFinished，栈序与关闭回调时机由
 * SheetHostState 决定（同官方 dialogStates 列表：后开叠上、
 * 嵌套不顶替父层）。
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
    fun submitNewId_stacksAboveExistingInsteadOfReplacing() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        val parent = request(first)
        state.submit(parent)

        val nested = request(second)
        state.submit(nested)

        // 嵌套层叠在父层之上，父层保留（官方嵌套 dialog 形态）。
        assertEquals(2, state.entries.size)
        assertSame(parent, state.entries[0].request)
        assertSame(nested, state.entries[1].request)
        assertSame(nested, state.request)
        assertFalse(state.closing)
    }

    @Test
    fun closeTop_leavesParentOpenAndUnnotified() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        var parentNotified = 0
        var nestedNotified = 0
        state.submit(request(first) { parentNotified++ })
        state.submit(request(second) { nestedNotified++ })

        state.requestDismiss(second)
        assertTrue(state.closing)
        assertFalse(state.entries[0].closing)
        state.finish(second)

        assertEquals(1, nestedNotified)
        assertEquals(0, parentNotified)
        assertEquals(1, state.entries.size)
        assertSame(first, state.request?.id)
        assertFalse(state.closing)
    }

    @Test
    fun submitSameId_updatesInPlaceWithoutReorderingStack() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        state.submit(request(first))
        state.submit(request(second))

        // 底层请求重组更新不得翻到栈顶（旧单槽互斥的翻转根因）。
        val updatedParent = request(first)
        state.submit(updatedParent)
        assertEquals(2, state.entries.size)
        assertSame(updatedParent, state.entries[0].request)
        assertSame(second, state.request?.id)
    }

    @Test
    fun lateClearAndFinishForRemovedId_doNotAffectStack() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        state.submit(request(first))
        state.requestDismiss(first)
        state.finish(first)
        assertNull(state.request)

        val replacement = request(second)
        state.submit(replacement)
        // 已移除请求的迟到 clear/finish 不得影响新请求。
        state.clear(first)
        state.finish(first)
        assertSame(replacement, state.request)
        assertFalse(state.closing)
    }

    @Test
    fun externalClearMiddleEntry_animatesOutIndependently() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        state.submit(request(first))
        state.submit(request(second))

        state.clear(first)
        assertTrue(state.entries[0].closing)
        assertFalse(state.entries[1].closing)
        state.finish(first)
        assertEquals(1, state.entries.size)
        assertSame(second, state.request?.id)
    }

    @Test
    fun dismissThenWhileClosing_queuesActionInsteadOfDropping() {
        val state = SheetHostState()
        var notified = 0
        val acted = mutableListOf<Int>()
        val id = Any()
        state.submit(request(id) { notified++ })

        // 先行用户关闭进入退场，连点的 dismissThen 不得丢弃。
        state.requestDismiss(id)
        state.dismissThen(id) { acted.add(1) }
        state.dismissThen(id) { acted.add(2) }
        assertEquals(emptyList<Int>(), acted)

        state.finish(id)
        assertEquals(1, notified)
        assertEquals(listOf(1, 2), acted)
    }

    @Test
    fun dismissThenAfterFinish_runsImmediately() {
        val state = SheetHostState()
        var acted = 0
        val id = Any()
        state.submit(request(id))
        state.dismissThen(id) { acted++ }
        state.finish(id)
        assertEquals(1, acted)

        // 条目已移除=退场已完成，迟到 action 立即执行不丢弃。
        state.dismissThen(id) { acted++ }
        assertEquals(2, acted)
    }

    private fun menu(id: Any) = MenuRequest(
        id = id,
        show = true,
        onDismissRequest = {},
        anchorBounds = Rect.Zero,
        backdrop = null,
        sizing = GlassPopupSizing(),
        content = {},
    )

    @Test
    fun menuStack_stacksAndClearsIndependently() {
        val state = SheetHostState()
        val first = Any()
        val second = Any()
        val parent = menu(first)
        state.submitMenu(parent)
        val nested = menu(second)
        state.submitMenu(nested)

        // 菜单内再开菜单叠在父层之上，不顶替（旧单槽互斥退役）。
        assertEquals(2, state.menuHost.requests.size)
        assertSame(parent, state.menuHost.requests[0])
        assertSame(nested, state.menuHost.request)

        // 底层重组更新原地替换、不翻到栈顶。
        val updatedParent = menu(first)
        state.submitMenu(updatedParent)
        assertSame(updatedParent, state.menuHost.requests[0])
        assertSame(nested, state.menuHost.request)

        // 关上层后下层仍在；迟到 clear 不影响栈内其他层。
        state.clearMenu(second)
        assertEquals(1, state.menuHost.requests.size)
        assertSame(updatedParent, state.menuHost.request)
        state.clearMenu(second)
        assertEquals(1, state.menuHost.requests.size)
    }
}
