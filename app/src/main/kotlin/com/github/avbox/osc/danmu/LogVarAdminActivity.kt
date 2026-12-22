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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.LogVarRuntime
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import java.io.File
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

/**
 * LogVar 管理页（Miuix 全统一）：官方顶栏脚手架（同日志页
 * AppTopBarScaffold，不再手写 DanmuTopBar），WebView 本体与
 * 错误页内联 HTML 逻辑原样保留。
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
                val text = getString(R.string.logvar_service_not_started) + "\n" + error.description + "\n\n" +
                    log.ifEmpty { getString(R.string.logvar_no_log) }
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
            DanmuThemeHost {
                // 纯文本标题迁官方 largeTitle（同日志页/设置子页）：
                // GlassTopAppBar expandable 大标题，滚动折叠
                // title3；不再自组 title3 小标题行。WebView 顶距
                // 随 topPad（展开栏高），不压栏。
                AppTopBarScaffold(
                    largeTitle = stringResource(Res.string.settings_danmu_local_admin),
                    navigationIcon = {
                        TopBarActionBox(
                            MiuixIcons.Symbol.Back,
                            stringResource(Res.string.common_back),
                            onClick = { finish() },
                        )
                    },
                ) { topPad, _ ->
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topPad)
                            .navigationBarsPadding(),
                    )
                }
            }
        }
        webView.loadUrl(LogVarRuntime.ENDPOINT)
    }
}
