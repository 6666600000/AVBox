package com.github.avbox.osc.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

/** 崩溃探针页：纯 View 显示异常全文，可复制。 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent?.getStringExtra("crash_text")
            ?: runCatching { File(filesDir, "crash-probe.txt").readText() }.getOrNull()
            ?: "无崩溃记录"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(32, 48, 32, 32)
        }
        root.addView(TextView(this).apply {
            this.text = "启动崩溃（探针版）\n请截图或复制下面全文发回"
            textSize = 18f
            setTextColor(Color.BLACK)
        })
        root.addView(Button(this).apply {
            this.text = "复制全部"
            setOnClickListener {
                val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("crash", text))
                Toast.makeText(this@CrashActivity, "已复制", Toast.LENGTH_SHORT).show()
            }
        })
        val scroll = ScrollView(this)
        scroll.addView(TextView(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.BLACK)
            setTextIsSelectable(true)
            gravity = Gravity.START
        })
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }
}
