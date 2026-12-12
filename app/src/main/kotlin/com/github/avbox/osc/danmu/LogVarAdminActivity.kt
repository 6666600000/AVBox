package com.github.avbox.osc.danmu

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import com.github.avbox.osc.bean.LogVarRuntime

class LogVarAdminActivity : ComponentActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()
        setContentView(webView)
        webView.loadUrl(LogVarRuntime.ENDPOINT)
        webView.postDelayed({
            if (webView.title.isNullOrEmpty() || webView.url?.contains("error") == true) {
                val log = runCatching {
                    java.io.File(filesDir, "logvar-node.log").readText().takeLast(8000)
                }.getOrDefault("")
                if (log.isNotEmpty()) {
                    webView.loadDataWithBaseURL(
                        null,
                        "<pre style='white-space:pre-wrap;word-break:break-all'>" +
                            android.text.TextUtils.htmlEncode(log) + "</pre>",
                        "text/html",
                        "utf-8",
                        null,
                    )
                }
            }
        }, 4000)
    }
}
