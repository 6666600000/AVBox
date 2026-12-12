package com.github.avbox.osc.danmu

import android.content.Context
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

    fun start(context: Context) {
        if (_state.value == LogVarState.STARTING || _state.value == LogVarState.RUNNING) return
        _state.value = LogVarState.STARTING
        val appContext = context.applicationContext
        Thread({ run(appContext) }, "logvar-service").apply { isDaemon = true }.start()
    }

    fun stop() {
        LogVarRuntime.healthy = false
        if (_state.value != LogVarState.FAILED) {
            _state.value = LogVarState.STOPPED
        }
    }

    private fun run(context: Context) {
        try {
            val root = extract(context)
            if (!nodeStarted) {
                nodeStarted = true
                Os.setenv("DANMU_API_PORT", "9321", true)
                Os.setenv("TOKEN", "87654321", true)
                Os.setenv("HOME", root.absolutePath, true)
                val server = File(root, "danmu_api/server.js").absolutePath
                Thread(
                    {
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
            pollHealth()
        } catch (th: Throwable) {
            AppLog.e("LogVar start failed: " + th.message)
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
