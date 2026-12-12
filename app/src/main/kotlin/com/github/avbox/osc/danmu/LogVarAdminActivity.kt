package com.github.avbox.osc.danmu

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import com.github.avbox.osc.bean.LogVarRuntime
import java.io.File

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
        setContentView(webView)
        webView.loadUrl(LogVarRuntime.ENDPOINT)
    }
}
