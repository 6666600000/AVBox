package com.github.avbox.osc.util

import android.content.Context
import android.content.Intent
import android.os.Process
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

/** 隔离探针（feat/miuix 闪退定案）：最早安装，崩溃堆栈落盘并全屏显示。 */
object CrashProbe {
    @Volatile private var installed = false
    @Volatile private var handling = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext ?: context
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            if (handling) {
                previous?.uncaughtException(thread, error)
                return@setDefaultUncaughtExceptionHandler
            }
            handling = true
            val text = buildString {
                appendLine("OneBox 崩溃探针")
                appendLine(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
                appendLine("thread=${thread.name}")
                appendLine()
                val sw = StringWriter()
                error.printStackTrace(PrintWriter(sw))
                append(sw.toString())
            }
            runCatching {
                val dir = appContext.getExternalFilesDir(null) ?: appContext.filesDir
                File(dir, "crash-probe.txt").writeText(text)
                File(appContext.filesDir, "crash-probe.txt").writeText(text)
            }
            runCatching {
                val intent = Intent().apply {
                    setClassName(appContext, "com.github.avbox.osc.ui.CrashActivity")
                    putExtra("crash_text", text)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                appContext.startActivity(intent)
            }
            runCatching { Thread.sleep(300) }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
    }
}
