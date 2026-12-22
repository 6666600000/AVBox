package com.github.avbox.osc.danmu

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.github.avbox.osc.data.settings.ThemeSettingsStore
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.theme.AVBoxTheme
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.ui.theme.paletteStyleByName
import java.io.File
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private const val LogTitle = "OneBox LogVar 日志"
private const val LogEmptyText = "(暂无日志)"
private const val LogExportText = "导出日志"

/**
 * LogVar 日志页（Miuix 全统一）：原纯原生 View 页 Compose 化，
 * 读日志/导出/复制/清除/记录开关逻辑原样保留（导出与复制仍用
 * 进入页面时读到的日志快照，清除只删文件并清空展示）。
 * 主题与主 App 联动：直读 ThemeSettingsStore 快照组 ThemeConfig
 * （AppThemeHost 在 ui.settings，danmu 引它会与
 * DanmuSettingsUiMapper 的 ui.settings -> danmu 形成包循环）。
 */
class LogPageActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fun readLog(): String? = runCatching {
            File(filesDir, "logvar-node.log").readText().takeLast(60000)
        }.getOrNull()
        val prefs = getSharedPreferences("onebox_log", Context.MODE_PRIVATE)
        setContent {
            val initialLog = remember { readLog() }
            DanmuThemeHost {
                LogPageScreen(
                    initialLog = initialLog,
                    onReload = { readLog() },
                    initialEnabled = prefs.getBoolean("enabled", false),
                    onBack = { finish() },
                    onExport = { log ->
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, LogTitle)
                            putExtra(Intent.EXTRA_TEXT, log)
                        }
                        startActivity(Intent.createChooser(send, LogExportText))
                    },
                    onCopy = { log ->
                        val clipboard =
                            getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("log", log))
                        Toast.makeText(this@LogPageActivity, "已复制", Toast.LENGTH_SHORT).show()
                    },
                    onClear = {
                        runCatching { File(filesDir, "logvar-node.log").delete() }
                        Toast.makeText(this@LogPageActivity, "已清除", Toast.LENGTH_SHORT).show()
                    },
                    onToggle = { checked ->
                        prefs.edit().putBoolean("enabled", checked).apply()
                        val flag = File(filesDir, "log-enabled")
                        if (checked) flag.writeText("1") else flag.delete()
                    },
                )
            }
        }
    }
}

/** danmu 两页共用：主题与主 App 联动（直读 ThemeSettingsStore，避免 ui.settings 包循环）。 */
@Composable
internal fun DanmuThemeHost(content: @Composable () -> Unit) {
    val themeSnapshot by ThemeSettingsStore.state.collectAsState()
    AVBoxTheme(
        config = ThemeConfig(
            source = themeSnapshot.source,
            mode = themeSnapshot.mode,
            seedArgb = themeSnapshot.seedArgb,
            style = paletteStyleByName(themeSnapshot.styleName),
            pureBlack = themeSnapshot.pureBlack,
        ),
        content = content,
    )
}

/** danmu 两页共用的 Miuix 顶栏壳（返回键 + 标题）。 */
@Composable
internal fun DanmuTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            // 官方顶栏几何：CollapsedHeight 52dp、导航图标距 16dp。
            .height(52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            minWidth = 40.dp,
            minHeight = 40.dp,
            cornerRadius = 20.dp,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onSurface,
                            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            style = MiuixTheme.textStyles.title3,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun LogPageScreen(
    initialLog: String?,
    initialEnabled: Boolean,
    onBack: () -> Unit,
    onReload: () -> String?,
    onExport: (String) -> Unit,
    onCopy: (String) -> Unit,
    onClear: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    // null = 读取失败（真 Error 带重试重读）；空串 = 暂无日志（Empty）。
    var displayedLog by remember { mutableStateOf(initialLog) }
    var enabled by remember { mutableStateOf(initialEnabled) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        DanmuTopBar(title = LogTitle, onBack = onBack)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "记录日志",
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = enabled,
                onCheckedChange = { checked ->
                    enabled = checked
                    onToggle(checked)
                },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(
                    MiuixTheme.colorScheme.surfaceContainerHighest,
                    RoundedCornerShape(16.dp),
                ),
        ) {
            val logText = displayedLog
            when {
                logText == null -> LoadStateBox(
                    state = LoadState.Error(),
                    emptyText = "",
                    errorText = "日志读取失败",
                    retryText = "重试",
                    onRetry = { displayedLog = onReload() },
                    modifier = Modifier.fillMaxSize(),
                )

                logText.isEmpty() -> LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = LogEmptyText,
                    errorText = "",
                    retryText = "",
                    modifier = Modifier.fillMaxSize(),
                )

                else -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    SelectionContainer {
                        Text(
                            text = logText,
                            style = MiuixTheme.textStyles.footnote2.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(onClick = { onExport(displayedLog?.ifEmpty { LogEmptyText } ?: LogEmptyText) }, modifier = Modifier.weight(1f)) {
                Text(LogExportText)
            }
            Button(onClick = { onCopy(displayedLog?.ifEmpty { LogEmptyText } ?: LogEmptyText) }, modifier = Modifier.weight(1f)) {
                Text("复制日志")
            }
            Button(
                onClick = {
                    onClear()
                    displayedLog = ""
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("清除日志")
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
