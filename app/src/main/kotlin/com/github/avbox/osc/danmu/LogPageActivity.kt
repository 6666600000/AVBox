package com.github.avbox.osc.danmu

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Switch
import android.widget.Toast
import androidx.activity.ComponentActivity
import java.io.File

class LogPageActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val log = runCatching {
            File(filesDir, "logvar-node.log").readText().takeLast(60000)
        }.getOrDefault("").ifEmpty { "(暂无日志)" }
        val textView = TextView(this).apply {
            text = log
            textSize = 12f
            setPadding(32, 32, 32, 32)
            setTextIsSelectable(true)
        }
        val scroll = ScrollView(this).apply {
            addView(textView)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
        }
        val export = Button(this).apply {
            text = "导出日志"
            setOnClickListener {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "OneBox LogVar 日志")
                    putExtra(Intent.EXTRA_TEXT, log)
                }
                startActivity(Intent.createChooser(send, "导出日志"))
            }
        }
        val copy = Button(this).apply {
            text = "复制日志"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("log", log))
                Toast.makeText(this@LogPageActivity, "已复制", Toast.LENGTH_SHORT).show()
            }
        }
        val clear = Button(this).apply {
            text = "清除日志"
            setOnClickListener {
                runCatching { File(filesDir, "logvar-node.log").delete() }
                textView.text = "(暂无日志)"
                Toast.makeText(this@LogPageActivity, "已清除", Toast.LENGTH_SHORT).show()
            }
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(export, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(copy, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(clear, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val prefs = getSharedPreferences("onebox_log", Context.MODE_PRIVATE)
        val toggle = Switch(this).apply {
            text = "记录日志"
            isChecked = prefs.getBoolean("enabled", false)
            setPadding(32, 24, 32, 24)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("enabled", checked).apply()
                val flag = File(filesDir, "log-enabled")
                if (checked) flag.writeText("1") else flag.delete()
            }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(toggle)
            addView(scroll)
            addView(row)
        }
        setContentView(root)
    }
}
