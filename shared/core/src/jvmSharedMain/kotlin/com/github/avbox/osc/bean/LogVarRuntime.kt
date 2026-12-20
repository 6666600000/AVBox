package com.github.avbox.osc.bean

/**
 * LogVar 本地弹幕服务的跨进程健康状态（主进程视角）。
 *
 * Node 跑在 `:logvar` 子进程，子进程里写的静态变量主进程看不到，
 * 因此 [healthy] 只能由主进程探活后写入（见 app 侧 LogVarService 的监控线程）。
 *
 * 播放前探活：[healthy] 距上次验证超过 [STALE_MS] 时，getter 会调用主进程注册的
 * [healthRevalidator] 复检。实现方约定：主线程调用时只能异步触发探活并返回最近已知值
 * （DanmakuApi.search 在主线程读 healthy，同步网络会抛 NetworkOnMainThreadException）；
 * 非主线程可同步探活并返回新结果。复检实现不得再读 [healthy]（防递归），
 * 需要最近已知值时用 [lastKnownHealthy]，探活结论用 setter 写回。
 */
object LogVarRuntime {

    const val VERSION = "1.22.2-1"
    const val ENDPOINT = "http://127.0.0.1:9321/87654321"

    /** healthy 超过此时长未验证，读取时触发一次复检。 */
    const val STALE_MS = 15_000L

    /** 主进程注册的探活回调；桌面端/未启用本地弹幕时为 null，healthy 恒为最近已知值。 */
    @Volatile
    var healthRevalidator: (() -> Boolean)? = null

    @Volatile
    private var healthyState: Boolean = false

    @Volatile
    private var lastValidatedAtMs: Long = 0L

    var healthy: Boolean
        get() {
            val revalidator = healthRevalidator
            if (revalidator != null &&
                System.currentTimeMillis() - lastValidatedAtMs >= STALE_MS
            ) {
                return runCatching { revalidator() }.getOrDefault(healthyState)
            }
            return healthyState
        }
        set(value) {
            healthyState = value
            lastValidatedAtMs = System.currentTimeMillis()
        }

    /** 不触发探活的最近已知值，供探活实现方使用，避免与 [healthy] getter 递归。 */
    val lastKnownHealthy: Boolean
        get() = healthyState
}

/**
 * LogVar 自动重启预算：滚动窗口内最多 [maxRestarts] 次，超限后不再自动重启，
 * 由调用方置 FAILED 明示，防止 Node 崩溃循环反复拉起子进程。
 * 手动开关（用户干预）时调用 [reset] 恢复预算。
 */
class LogVarRestartBudget(
    private val maxRestarts: Int,
    private val windowMs: Long,
) {
    private val restartTimestamps = java.util.ArrayDeque<Long>()

    /** 尝试占用一次重启额度；窗口内已达上限返回 false（不占用）。 */
    @Synchronized
    fun tryConsume(nowMs: Long): Boolean {
        prune(nowMs)
        if (restartTimestamps.size >= maxRestarts) return false
        restartTimestamps.addLast(nowMs)
        return true
    }

    @Synchronized
    fun reset() {
        restartTimestamps.clear()
    }

    /** 当前窗口内已用掉的重启次数（供日志/失败原因明示）。 */
    @Synchronized
    fun usedInWindow(nowMs: Long): Int {
        prune(nowMs)
        return restartTimestamps.size
    }

    private fun prune(nowMs: Long) {
        while (true) {
            val first = restartTimestamps.peekFirst() ?: break
            if (nowMs - first <= windowMs) break
            restartTimestamps.pollFirst()
        }
    }
}
