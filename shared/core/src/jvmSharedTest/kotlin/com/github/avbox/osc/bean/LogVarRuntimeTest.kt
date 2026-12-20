package com.github.avbox.osc.bean

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogVarRuntimeTest {

    @After
    fun tearDown() {
        LogVarRuntime.healthRevalidator = null
        LogVarRuntime.healthy = false
    }

    @Test
    fun healthyWithoutRevalidatorReturnsLastKnown() {
        LogVarRuntime.healthRevalidator = null
        LogVarRuntime.healthy = true
        assertTrue(LogVarRuntime.healthy)
        assertTrue(LogVarRuntime.lastKnownHealthy)
        LogVarRuntime.healthy = false
        assertFalse(LogVarRuntime.healthy)
    }

    @Test
    fun freshHealthyDoesNotTriggerRevalidator() {
        var calls = 0
        LogVarRuntime.healthRevalidator = {
            calls += 1
            false
        }
        LogVarRuntime.healthy = true
        assertTrue(LogVarRuntime.healthy)
        assertEquals(0, calls)
    }

    @Test
    fun staleHealthyTriggersRevalidator() {
        var calls = 0
        LogVarRuntime.healthRevalidator = {
            calls += 1
            LogVarRuntime.healthy = false
            false
        }
        LogVarRuntime.healthy = true
        // 把上次验证时间拨到过期，模拟 Node 死后主进程长时间没探活。
        val field = LogVarRuntime::class.java.getDeclaredField("lastValidatedAtMs")
        field.isAccessible = true
        field.setLong(LogVarRuntime, System.currentTimeMillis() - LogVarRuntime.STALE_MS - 1)
        assertFalse(LogVarRuntime.healthy)
        assertEquals(1, calls)
        assertFalse(LogVarRuntime.lastKnownHealthy)
    }

    @Test
    fun restartBudgetCapsWithinWindowAndRecoversAfterWindow() {
        val budget = LogVarRestartBudget(maxRestarts = 3, windowMs = 600_000)
        assertTrue(budget.tryConsume(0))
        assertTrue(budget.tryConsume(60_000))
        assertTrue(budget.tryConsume(120_000))
        // 窗口内第 4 次：超限，不占用额度。
        assertFalse(budget.tryConsume(180_000))
        assertEquals(3, budget.usedInWindow(180_000))
        // 最早一次滑出窗口后恢复额度。
        assertTrue(budget.tryConsume(600_001))
        assertEquals(3, budget.usedInWindow(600_001))
    }

    @Test
    fun restartBudgetResetRestoresAllowance() {
        val budget = LogVarRestartBudget(maxRestarts = 1, windowMs = 600_000)
        assertTrue(budget.tryConsume(0))
        assertFalse(budget.tryConsume(1_000))
        budget.reset()
        assertEquals(0, budget.usedInWindow(1_000))
        assertTrue(budget.tryConsume(1_000))
    }
}
