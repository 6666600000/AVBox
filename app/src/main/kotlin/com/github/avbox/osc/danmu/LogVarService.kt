package com.github.avbox.osc.danmu

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.system.Os
import com.github.avbox.osc.bean.LogVarRuntime
import com.github.avbox.osc.util.AppLog
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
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

object LogVarService {

    private val _state = MutableStateFlow(LogVarState.STOPPED)
    val state: StateFlow<LogVarState> = _state

    @Volatile
    private var nodeStarted = false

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
        if (_state.value == LogVarState.STARTING || _state.value == LogVarState.RUNNING) return
        _state.value = LogVarState.STARTING
        val appContext = context.applicationContext
        runCatching {
            appContext.startService(Intent(appContext, LogVarProcessService::class.java))
        }.onFailure {
            AppLog.e("LogVar service start failed: " + it.message)
            _state.value = LogVarState.FAILED
            return
        }
        Thread({ pollHealth() }, "logvar-health").apply { isDaemon = true }.start()
    }

    fun stop() {
        LogVarRuntime.healthy = false
        if (_state.value != LogVarState.FAILED) {
            _state.value = LogVarState.STOPPED
        }
    }

    internal fun runNodeProcess(context: Context) {
        appendLog(context, "node process entered")
        try {
            val root = extract(context)
            appendLog(context, "extracted to " + root.absolutePath)
            if (!nodeStarted) {
                nodeStarted = true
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
                        LogVarRuntime.healthy = false
                        if (_state.value != LogVarState.STOPPED) {
                            _state.value = LogVarState.FAILED
                        }
                    },
                    "logvar-node",
                ).apply { isDaemon = true }.start()
            }
        } catch (th: Throwable) {
            AppLog.e("LogVar start failed: " + th.message)
            runCatching {
                File(context.filesDir, "logvar-node.log").appendText(
                    "start failed: " + th.stackTraceToString() + "\n",
                )
            }
            LogVarRuntime.healthy = false
            _state.value = LogVarState.FAILED
        }
    }

    private fun pollHealth() {
        repeat(90) {
            if (_state.value == LogVarState.STOPPED) return
            if (checkHealth()) {
                LogVarRuntime.healthy = true
                _state.value = LogVarState.RUNNING
                return
            }
            Thread.sleep(1000)
        }
        LogVarRuntime.healthy = false
        if (_state.value != LogVarState.STOPPED) {
            _state.value = LogVarState.FAILED
        }
    }

    private fun checkHealth(): Boolean = runCatching {
        val connection = URL(LogVarRuntime.ENDPOINT).openConnection() as HttpURLConnection
        connection.connectTimeout = 1500
        connection.readTimeout = 1500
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
        Thread({ LogVarService.runNodeProcess(applicationContext) }, "logvar-process")
            .apply { isDaemon = true }
            .start()
        return START_STICKY
    }
}
