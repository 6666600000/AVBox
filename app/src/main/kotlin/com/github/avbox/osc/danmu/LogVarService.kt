package com.github.avbox.osc.danmu

import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.Looper
import android.os.Process
import android.system.Os
import com.github.avbox.osc.bean.LogVarRestartBudget
import com.github.avbox.osc.bean.LogVarRuntime
import com.github.avbox.osc.util.AppLog
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import java.util.zip.ZipInputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class LogVarState {
    STOPPED,
    STARTING,
    RUNNING,
    FAILED,
}

object LogVarNode {

    init {
        System.loadLibrary("oneboxnode")
    }

    external fun startNode(args: Array<String>): Int
}

/**
 * LogVar 本地弹幕服务的主进程侧管理。
 *
 * Node 跑在 `:logvar` 子进程（[LogVarProcessService]），子进程内的静态状态
 * （含旧版在子进程里写的 healthy/_state）主进程一概看不到：Node 死后主进程会
 * 一直假 RUNNING/healthy=true，弹幕永远打死端口。因此健康状态只认主进程探活：
 *
 * - 监控线程周期探活（RUNNING 时每 [MONITOR_INTERVAL_MS] 一次），失败先立刻置
 *   healthy=false（弹幕立即降级，不再假健康），间隔 [CONFIRM_DELAY_MS] 复探确认
 *   后才重启子进程，避免一次瞬时抖动误杀健康的 Node。
 * - 播放前探活：[LogVarRuntime.healthy] 过期时经 healthRevalidator 回调 [revalidate]
 *   （主线程只异步唤醒监控线程，非主线程同步探一次）。
 * - 自动重启有预算（[MAX_AUTO_RESTARTS]/[RESTART_WINDOW_MS] 滚动窗口），超限置
 *   FAILED 并在 [failureReason] 明示，不再拉起，直到用户手动开关（[start] 重置预算）。
 * - 子进程用 START_NOT_STICKY：重启只由本监控线程按预算发起，系统 sticky 复活会
 *   绕过预算形成崩溃循环。Node 退出时子进程自杀，保证下次 startService 是全新
 *   进程（libnode 在同一进程内只能启动一次，旧进程复用重启不了 Node）。
 */
object LogVarService {

    /** 要求 :logvar 子进程自杀的 action；重启前先杀旧进程（含 Node 假死未退出的情况）。 */
    const val ACTION_RESTART = "onebox.logvar.RESTART"

    private const val MONITOR_INTERVAL_MS = 30_000L
    private const val STARTING_PROBE_INTERVAL_MS = 1_000L
    private const val CONFIRM_DELAY_MS = 3_000L
    private const val INITIAL_START_TIMEOUT_MS = 90_000L
    private const val RESTART_START_TIMEOUT_MS = 45_000L
    private const val RESTART_KILL_WAIT_MS = 3_000L
    private const val RESTART_KILL_POLL_MS = 200L
    private const val MAX_AUTO_RESTARTS = 3
    private const val RESTART_WINDOW_MS = 10 * 60_000L
    private const val KICK_THROTTLE_MS = 2_000L
    private const val SYNC_PROBE_TIMEOUT_MS = 800

    private val _state = MutableStateFlow(LogVarState.STOPPED)
    val state: StateFlow<LogVarState> = _state

    private val _failureReason = MutableStateFlow<String?>(null)

    /** FAILED 时的原因明示（重启超限/启动失败等）；非 FAILED 时为 null。 */
    val failureReason: StateFlow<String?> = _failureReason

    /** :logvar 子进程内 Node 是否已启动（该进程内静态量，只在子进程有意义）。 */
    @Volatile
    private var nodeStarted = false

    private val nodeStartLock = Any()

    // 以下为主进程监控状态，变更在 lock 内，读取靠 @Volatile。
    private val lock = ReentrantLock()
    private val wakeCondition = lock.newCondition()
    private val restartBudget = LogVarRestartBudget(MAX_AUTO_RESTARTS, RESTART_WINDOW_MS)
    private val syncProbeInFlight = AtomicBoolean(false)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var desiredRunning = false

    @Volatile
    private var generation = 0

    private var lastKickAtMs = 0L

    internal fun appendLog(context: Context, message: String) {
        if (!context.getSharedPreferences("onebox_log", Context.MODE_PRIVATE)
                .getBoolean("enabled", false)
        ) return
        runCatching {
            File(context.filesDir, "logvar-node.log").appendText("[" + java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date()) + "] " + message + "\n")
        }
    }

    fun start(context: Context) {
        appendLog(context, "start requested")
        val gen: Int
        lock.withLock {
            appContext = context.applicationContext
            if (desiredRunning &&
                (_state.value == LogVarState.STARTING || _state.value == LogVarState.RUNNING)
            ) {
                // 已在运行/启动中：不重复拉起，但立刻复检一次，不让假 RUNNING 蒙混。
                kickLocked()
                return
            }
            // 手动开启（含 FAILED 后重试）：重置自动重启预算。
            desiredRunning = true
            restartBudget.reset()
            generation += 1
            gen = generation
            _failureReason.value = null
            _state.value = LogVarState.STARTING
            LogVarRuntime.healthy = false
            LogVarRuntime.healthRevalidator = { revalidate() }
        }
        val ctx = context.applicationContext
        val started = runCatching {
            ctx.startService(Intent(ctx, LogVarProcessService::class.java))
        }.onFailure {
            AppLog.e("LogVar service start failed: " + it.message)
            appendLog(ctx, "service start failed: " + it.message)
        }.isSuccess
        if (!started) {
            fail(gen, "LogVar service could not be started; toggle local danmaku off/on to retry.")
            return
        }
        Thread({ monitorLoop(gen) }, "logvar-health").apply { isDaemon = true }.start()
    }

    fun stop() {
        lock.withLock {
            desiredRunning = false
            generation += 1
            wakeCondition.signalAll()
        }
        LogVarRuntime.healthy = false
        _failureReason.value = null
        _state.value = LogVarState.STOPPED
        // 注：不在此停 :logvar 子进程（开关关闭不停 Node 是另一项次优先问题）；
        // healthy=false 已保证弹幕不再走本地端点，监控线程也已退出不会自动重启。
    }

    /**
     * 播放前复检（[LogVarRuntime.healthRevalidator] 回调）。
     * 主线程只能异步唤醒监控线程并返回最近已知值；非主线程同步探一次，
     * 失败立刻置 unhealthy 并唤醒监控线程确认/重启，本次弹幕直接降级。
     */
    private fun revalidate(): Boolean {
        if (!desiredRunning) return false
        if (_state.value != LogVarState.RUNNING) return LogVarRuntime.lastKnownHealthy
        if (Looper.myLooper() == Looper.getMainLooper()) {
            kickMonitor()
            return LogVarRuntime.lastKnownHealthy
        }
        if (!syncProbeInFlight.compareAndSet(false, true)) {
            return LogVarRuntime.lastKnownHealthy
        }
        try {
            val ok = checkHealth(SYNC_PROBE_TIMEOUT_MS)
            if (!desiredRunning) return false
            LogVarRuntime.healthy = ok
            if (!ok) kickMonitor()
            return ok
        } finally {
            syncProbeInFlight.set(false)
        }
    }

    private fun kickMonitor() {
        lock.withLock { kickLocked() }
    }

    private fun kickLocked() {
        val now = System.currentTimeMillis()
        if (now - lastKickAtMs < KICK_THROTTLE_MS) return
        lastKickAtMs = now
        wakeCondition.signalAll()
    }

    private fun isCurrent(gen: Int): Boolean = desiredRunning && generation == gen

    private fun waitFor(gen: Int, timeoutMs: Long) {
        lock.withLock {
            if (isCurrent(gen)) runCatching { wakeCondition.await(timeoutMs, TimeUnit.MILLISECONDS) }
        }
    }

    private fun fail(gen: Int, reason: String) {
        lock.withLock {
            if (generation != gen) return
            desiredRunning = false
            generation += 1
            wakeCondition.signalAll()
        }
        LogVarRuntime.healthy = false
        _failureReason.value = reason
        _state.value = LogVarState.FAILED
        AppLog.e("LogVar FAILED: $reason")
        appContext?.let { appendLog(it, "FAILED: $reason") }
    }

    /**
     * 主进程监控循环：探活 → 置状态 → 确认死亡后按预算重启 → 超限 FAILED。
     * 状态只由探活结果驱动，绝不凭“服务已 startService”假报 RUNNING。
     */
    private fun monitorLoop(gen: Int) {
        var startDeadlineMs = System.currentTimeMillis() + INITIAL_START_TIMEOUT_MS
        var consecutiveFailures = 0
        while (isCurrent(gen)) {
            if (checkHealth()) {
                if (!isCurrent(gen)) return
                consecutiveFailures = 0
                LogVarRuntime.healthy = true
                _failureReason.value = null
                _state.value = LogVarState.RUNNING
                waitFor(gen, MONITOR_INTERVAL_MS)
                continue
            }
            if (!isCurrent(gen)) return
            // 先立刻摘掉假健康，弹幕从这一刻起降级，不等确认/重启完成。
            LogVarRuntime.healthy = false
            if (_state.value == LogVarState.RUNNING) {
                consecutiveFailures += 1
                if (consecutiveFailures < 2) {
                    waitFor(gen, CONFIRM_DELAY_MS)
                    continue
                }
                consecutiveFailures = 0
                if (!restartWithinBudget(gen, "node died")) return
                startDeadlineMs = System.currentTimeMillis() + RESTART_START_TIMEOUT_MS
                waitFor(gen, STARTING_PROBE_INTERVAL_MS)
                continue
            }
            // STARTING：等 Node 起来，超时按死亡处理（同样走重启预算）。
            if (System.currentTimeMillis() >= startDeadlineMs) {
                if (!restartWithinBudget(gen, "node did not become healthy in time")) return
                startDeadlineMs = System.currentTimeMillis() + RESTART_START_TIMEOUT_MS
            }
            waitFor(gen, STARTING_PROBE_INTERVAL_MS)
        }
    }

    /**
     * 占用一次自动重启额度并重启 :logvar 子进程。
     * 返回 false 表示监控循环应退出（预算超限已置 FAILED，或已被 stop/新一轮 start 取代）。
     */
    private fun restartWithinBudget(gen: Int, cause: String): Boolean {
        val now = System.currentTimeMillis()
        if (!restartBudget.tryConsume(now)) {
            fail(
                gen,
                "LogVar $cause repeatedly; auto-restart stopped after " +
                    "$MAX_AUTO_RESTARTS restarts in ${RESTART_WINDOW_MS / 60_000} min. " +
                    "Toggle local danmaku off/on to retry.",
            )
            return false
        }
        val ctx = appContext
        if (ctx == null) {
            fail(gen, "LogVar $cause and no context to restart it; toggle local danmaku off/on to retry.")
            return false
        }
        AppLog.e(
            "LogVar $cause; restarting :logvar process " +
                "(${restartBudget.usedInWindow(now)}/$MAX_AUTO_RESTARTS in window)",
        )
        appendLog(ctx, "$cause; restarting :logvar process")
        _state.value = LogVarState.STARTING
        val restarted = runCatching {
            // 旧子进程还活着（Node 假死未退出）时先让它自杀并等它死透：
            // stopService+startService 只会复用同一进程，而 libnode 同进程只能
            // 启动一次，重启等于没重启。进程已死（Node 崩溃自杀的常见路径）则
            // 直接 startService——盲发 RESTART 会先拉起一个新进程再杀它，
            // 紧接着的 startService 可能被投递到将死进程而丢失。
            if (isLogVarProcessAlive(ctx)) {
                ctx.startService(
                    Intent(ctx, LogVarProcessService::class.java).setAction(ACTION_RESTART),
                )
                val killDeadlineMs = System.currentTimeMillis() + RESTART_KILL_WAIT_MS
                while (isLogVarProcessAlive(ctx) &&
                    System.currentTimeMillis() < killDeadlineMs
                ) {
                    Thread.sleep(RESTART_KILL_POLL_MS)
                }
            }
            if (!isCurrent(gen)) return false
            ctx.startService(Intent(ctx, LogVarProcessService::class.java))
        }.onFailure {
            AppLog.e("LogVar restart failed: " + it.message)
            appendLog(ctx, "restart failed: " + it.message)
        }.isSuccess
        if (!restarted) {
            fail(gen, "LogVar $cause and restart failed; toggle local danmaku off/on to retry.")
            return false
        }
        return isCurrent(gen)
    }

    /** :logvar 子进程是否还活着（getRunningAppProcesses 在现代 Android 只返回本应用进程）。 */
    private fun isLogVarProcessAlive(context: Context): Boolean = runCatching {
        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val processes = activityManager?.runningAppProcesses
        // 查不到时保守按活着处理：走 RESTART 自杀路径，最多多等一轮 kill 超时。
        processes?.any { it.processName == context.packageName + ":logvar" } ?: true
    }.getOrDefault(true)

    internal fun runNodeProcess(context: Context) {
        appendLog(context, "node process entered")
        try {
            val root = extract(context)
            appendLog(context, "extracted to " + root.absolutePath)
            synchronized(nodeStartLock) {
                if (nodeStarted) return
                nodeStarted = true
            }
            Os.setenv("DANMU_API_PORT", "9321", true)
            Os.setenv("TOKEN", "87654321", true)
            Os.setenv("ADMIN_TOKEN", "87654321", true)
            Os.setenv("RATE_LIMIT_MAX_REQUESTS", "0", true)
            Os.setenv("HOME", root.absolutePath, true)
            val server = File(root, "danmu_api/server.js").absolutePath
            Thread(
                {
                    appendLog(context, "starting node: $server")
                    val code = runCatching {
                        LogVarNode.startNode(arrayOf("node", server))
                    }.getOrElse {
                        AppLog.e("LogVar node failed: " + it.message)
                        -1
                    }
                    AppLog.e("LogVar node exited: $code")
                    appendLog(context, "node exited: $code; killing :logvar process for clean restart")
                    // Node 已退出：自杀子进程。主进程监控探活失败后会按预算重启
                    // 全新进程；留在原进程里 libnode 无法二次启动，重启也救不回来。
                    // 注意此处写的 healthy/_state 是子进程副本，主进程看不到，
                    // 健康状态以主进程探活为准，这里只负责把进程清理干净。
                    Process.killProcess(Process.myPid())
                },
                "logvar-node",
            ).apply { isDaemon = true }.start()
        } catch (th: Throwable) {
            AppLog.e("LogVar start failed: " + th.message)
            runCatching {
                File(context.filesDir, "logvar-node.log").appendText(
                    "start failed: " + th.stackTraceToString() + "\n",
                )
            }
            // 解压/启动失败同样自杀子进程，让主进程的重启拿到干净进程重试，
            // 而不是复用一个 nodeStarted 状态不明的旧进程。
            Process.killProcess(Process.myPid())
        }
    }

    private fun checkHealth(timeoutMs: Int = 1500): Boolean = runCatching {
        val connection = URL(LogVarRuntime.ENDPOINT).openConnection() as HttpURLConnection
        connection.connectTimeout = timeoutMs
        connection.readTimeout = timeoutMs
        connection.requestMethod = "GET"
        val code = connection.responseCode
        connection.disconnect()
        code in 200..399
    }.getOrDefault(false)

    private fun extract(context: Context): File {
        val root = File(context.filesDir, "logvar/" + LogVarRuntime.VERSION)
        val marker = File(root, ".extracted")
        if (marker.exists()) return root
        val staging = File(context.filesDir, "logvar/staging")
        staging.deleteRecursively()
        staging.mkdirs()
        context.assets.open("logvar.zip").use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val target = File(staging, entry.name)
                    if (!target.canonicalPath.startsWith(staging.canonicalPath)) {
                        throw IllegalStateException("bad zip entry")
                    }
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { zip.copyTo(it) }
                    }
                    entry = zip.nextEntry
                }
            }
        }
        root.parentFile?.mkdirs()
        root.deleteRecursively()
        check(staging.renameTo(root)) { "rename failed" }
        File(root, ".extracted").writeText(LogVarRuntime.VERSION)
        return root
    }
}

class LogVarProcessService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == LogVarService.ACTION_RESTART) {
            // 主进程要求重启：自杀整个 :logvar 进程（含假死的 Node），
            // 随后主进程 startService 拉起全新进程。
            Process.killProcess(Process.myPid())
            return START_NOT_STICKY
        }
        Thread({ LogVarService.runNodeProcess(applicationContext) }, "logvar-process")
            .apply { isDaemon = true }
            .start()
        // 不用 START_STICKY：系统自动复活会绕过主进程的重启预算形成崩溃循环，
        // 重启统一由主进程监控线程探活失败后按预算发起。
        return START_NOT_STICKY
    }
}
