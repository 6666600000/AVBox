package com.github.avbox.osc.danmu

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.avbox.osc.bean.LogVarRuntime
import com.github.avbox.osc.ui.theme.AVBoxTheme
import java.io.File
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * LogVar 管理页（Miuix 全统一）：只包 Miuix 顶栏壳，
 * WebView 本体与错误页逻辑原样不动。
 */
class LogVarAdminActivity : ComponentActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError,
            ) {
                if (!request.isForMainFrame) return
                val log = runCatching {
                    File(filesDir, "logvar-node.log").readText().takeLast(12000)
                }.getOrDefault("")
                val text = "LogVar 服务未启动\n" + error.description + "\n\n" +
                    log.ifEmpty { "(无日志)" }
                view.loadDataWithBaseURL(
                    null,
                    "<pre style='white-space:pre-wrap;word-break:break-all;font-size:13px'>" +
                        TextUtils.htmlEncode(text) + "</pre>",
                    "text/html",
                    "utf-8",
                    null,
                )
            }
        }
        setContent {
            AVBoxTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MiuixTheme.colorScheme.surfaceContainer)
                        .navigationBarsPadding(),
                ) {
                    DanmuTopBar(title = "LogVar", onBack = { finish() })
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            }
        }
        webView.loadUrl(LogVarRuntime.ENDPOINT)
    }
}
