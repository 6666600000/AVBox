package com.github.avbox.osc.danmu

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.platform.PlatformToast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.github.avbox.osc.data.settings.ThemeSettingsStore
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.theme.AVBoxTheme
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.ui.theme.paletteStyleByName
import java.io.File
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3host.Scaffold
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons

/**
 * LogVar 日志页（MD3ex 纯规范统一）：原纯原生 View 页 Compose 化，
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
                val logTitle = stringResource(Res.string.logvar_title)
                val logEmptyText = stringResource(Res.string.logvar_empty)
                val logExportText = stringResource(Res.string.logvar_export_log)
                val copiedText = stringResource(Res.string.logvar_copied)
                val clearedText = stringResource(Res.string.logvar_cleared)
                LogPageScreen(
                    title = logTitle,
                    emptyText = logEmptyText,
                    exportText = logExportText,
                    initialLog = initialLog,
                    onReload = { readLog() },
                    initialEnabled = prefs.getBoolean("enabled", false),
                    onBack = { finish() },
                    onExport = { log ->
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, logTitle)
                            putExtra(Intent.EXTRA_TEXT, log)
                        }
                        startActivity(Intent.createChooser(send, logExportText))
                    },
                    onCopy = { log ->
                        val clipboard =
                            getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("log", log))
                        PlatformToast.show(copiedText)
                    },
                    onClear = {
                        runCatching { File(filesDir, "logvar-node.log").delete() }
                        PlatformToast.show(clearedText)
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
            contrast = themeSnapshot.contrast,
            specVersion = themeSnapshot.specVersion,
            secondarySeedArgb = themeSnapshot.secondarySeedArgb,
        ),
    ) {
        // 官方 Snackbar 接法同 AppThemeHost：挂根 Scaffold 的
        // snackbarHost 槽（日志两页独立 Activity）；透明底 +
        // insets 清零、popupHost 走官方默认。
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { AppSnackbar.Host() },
        ) {
            content()
        }
    }
}

@Composable
private fun LogPageScreen(
    title: String,
    emptyText: String,
    exportText: String,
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
    var showClearConfirm by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(initialEnabled) }
    val logScrollState = rememberScrollState()
    // 设置形态：官方顶栏脚手架（返回钮带无障碍名）+ 设置分组卡
    // 开关行 + 官方 Card 日志容器；主题经 DanmuThemeHost 直读
    // ThemeSettingsStore 与主 App 联动（见文件头注释）。
    // 日志页规格同其他设置子页：官方大标题顶栏（非自组小标题）、
    // 首距 12、分组卡外边距 12、卡距 12、尾距 12 + 导航栏 inset。
    AppTopBarScaffold(
        largeTitle = title,
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onBack)
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPad + 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            SettingsGroup(title = null) {
                SettingsCard(SettingsCardPosition.SINGLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.logvar_record),
                        checked = enabled,
                        onCheckedChange = { checked ->
                            enabled = checked
                            onToggle(checked)
                        },
                    )
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                cornerRadius = CardDefaults.CornerRadius,
                colors = CardDefaults.defaultColors(
                    color = Md3Theme.colorScheme.surfaceContainer,
                    contentColor = Md3Theme.colorScheme.onSurface,
                ),
                insideMargin = PaddingValues(0.dp),
            ) {
                val logText = displayedLog
                when {
                    logText == null -> LoadStateBox(
                        state = LoadState.Error(),
                        emptyText = "",
                        errorText = stringResource(Res.string.logvar_read_failed),
                        retryText = stringResource(Res.string.common_retry),
                        onRetry = { displayedLog = onReload() },
                        modifier = Modifier.fillMaxSize(),
                    )

                    logText.isEmpty() -> LoadStateBox(
                        state = LoadState.Empty,
                        emptyText = emptyText,
                        errorText = "",
                        retryText = "",
                        modifier = Modifier.fillMaxSize(),
                    )

                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .settingsPageScroll(logScrollState)
                            .padding(16.dp),
                    ) {
                        SelectionContainer {
                            Text(
                                text = logText,
                                style = Md3Theme.textStyles.footnote2.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = Md3Theme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            // 按钮行与卡同列宽（外边距 12、间距 12，官方 Button
            // 默认 InsideMargin/MinHeight/button 字阶）：导出主钮、
            // 复制次钮、清除危险色（error/onError，同官方
            // Md3DialogButtonRole.Destructive 取色）；无日志时
            // 三钮禁用，不再导出/复制空占位文案。
            val hasLog = !displayedLog.isNullOrEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onExport(displayedLog.orEmpty()) },
                    modifier = Modifier.weight(1f),
                    enabled = hasLog,
                    colors = ButtonDefaults.buttonColors(
                        color = Md3Theme.colorScheme.secondaryContainer,
                        contentColor = Md3Theme.colorScheme.onSecondaryContainer,
                    ),
                ) {
                    Text(exportText, style = Md3Theme.textStyles.labelLarge)
                }
                Button(
                    onClick = { onCopy(displayedLog.orEmpty()) },
                    modifier = Modifier.weight(1f),
                    enabled = hasLog,
                ) {
                    Text(
                        stringResource(Res.string.logvar_copy_log),
                        style = Md3Theme.textStyles.button,
                    )
                }
                Button(
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.weight(1f),
                    enabled = hasLog,
                    // 危险操作 error container（全规范批 5 G23），
                    // 不再 error 实心；点击先确认。
                    colors = ButtonDefaults.buttonColors(
                        color = Md3Theme.colorScheme.errorContainer,
                        contentColor = Md3Theme.colorScheme.onErrorContainer,
                    ),
                ) {
                    Text(
                        stringResource(Res.string.logvar_clear_log),
                        style = Md3Theme.textStyles.button,
                    )
                }
            }
        }
    }
    if (showClearConfirm) {
        AVBoxAlertDialog(
            title = stringResource(Res.string.logvar_clear_log),
            summary = stringResource(Res.string.logvar_clear_confirm),
            confirmText = stringResource(Res.string.common_clear),
            confirmDestructive = true,
            dismissText = stringResource(Res.string.common_cancel),
            onConfirm = {
                showClearConfirm = false
                onClear()
                displayedLog = ""
            },
            onDismiss = { showClearConfirm = false },
            onDismissRequest = { showClearConfirm = false },
        )
    }
}
