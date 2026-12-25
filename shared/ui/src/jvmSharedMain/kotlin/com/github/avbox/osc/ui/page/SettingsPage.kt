package com.github.avbox.osc.ui.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.rememberScrollState
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.TonalTextField
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsIconBadge
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.settingsPageScroll
import kotlinx.coroutines.delay
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.PlatformNavigator
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.VariableSymbol
import androidx.compose.ui.draw.clip

@Stable
data class SettingsPageUi(
    val versionName: String = "",
    val cacheSizeText: String = "",
    val defaultLoadLive: Boolean = false,
    val historyLimitLabel: String = "",
    val historyLimitOptions: List<String> = emptyList(),
    val historyNumIndex: Int = 0,
    val dohOptions: List<String> = emptyList(),
    val dohIndex: Int = 0,
    // B 深化状态真值：配置数（副标题/磁贴/摘要）、Trakt
    // 连接（摘要）、主题模式 0跟随/1浅/2深（磁贴）、弹幕开关（磁贴）。
    val configCount: Int = 0,
    val traktConnected: Boolean = false,
    val themeMode: Int = 0,
    val danmuOpen: Boolean = true,
)

@Immutable
data class SettingsPageActions(
    val openConfigManage: () -> Unit,
    val openTheme: () -> Unit,
    val openPlaySettings: () -> Unit,
    val openPreference: () -> Unit,
    val openTmdb: (() -> Unit)? = null,
    val openTrakt: (() -> Unit)? = null,
    val openDanmu: (() -> Unit)? = null,
    val openLogs: (() -> Unit)? = null,
    val openGithub: () -> Unit,
    val setDefaultLoadLive: (Boolean) -> Unit,
    val setHistoryLimit: (Int) -> Unit,
    val setDohIndex: (Int) -> Unit,
    val clearCache: (onCleared: () -> Unit) -> Unit,
)

/** 版本号统一 vX（设置27条㉔）：裸版本号（1.4.173）与
 * 已带 v 前缀的输入都归一，杜绝 vv/无 v 混排。字符串
 * 资源格式（版本 v%1$s / OneBox · v%1$s）传裸版，
 * 直显处传 v 版。 */
private fun bareVersion(raw: String): String =
    raw.trim().removePrefix("v").removePrefix("V")

private fun vVersion(raw: String): String =
    bareVersion(raw).takeIf { it.isNotEmpty() }?.let { "v$it" } ?: ""

@Composable
fun SettingsPage(
    ui: SettingsPageUi,
    actions: SettingsPageActions,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    showLive: Boolean = true,
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val openLogs = actions.openLogs
    var aboutOpen by rememberSaveable { mutableStateOf(false) }
    val cacheClearedText = stringResource(Res.string.toast_cache_cleared)
    // 检查更新进行态（㉔）：状态不在本层（PlaySettingsPort
    // 无回调），本地 remember 防连点——点击后禁用 2s，
    // 主设置/关于页共用同一状态不互绕。
    var updateChecking by remember { mutableStateOf(false) }
    LaunchedEffect(updateChecking) {
        if (updateChecking) {
            delay(2000)
            updateChecking = false
        }
    }
    val onCheckUpdate: () -> Unit = {
        if (!updateChecking) {
            updateChecking = true
            PlaySettingsPort.checkUpdate()
        }
    }

    val listState = rememberScrollState()

    // 关于整页形态（官方 example AboutPage 独立页，非底 sheet）：
    // 宿主无关于路由，在设置页内整页替换，返回键/顶栏返回关闭。
    PlatformBackHandler(enabled = aboutOpen) { aboutOpen = false }
    if (aboutOpen) {
        AboutPage(
            versionName = ui.versionName,
            navStart = navStart,
            navBottom = navBottom,
            onNavigateBack = { aboutOpen = false },
        )
        return
    }

    AppTopBarScaffold(
        topBarStartInset = navStart,
        // B 深化：Display 大标题「设置」+ 状态副标题
        // （OneBox · 版本 · 配置加载状态，真值）。
        largeTitle = stringResource(Res.string.settings_title),
        largeSubtitle = if (ui.versionName.isNotEmpty()) {
            stringResource(
                if (ui.configCount > 0) {
                    Res.string.settings_status_loaded
                } else {
                    Res.string.settings_status_not_loaded
                },
                bareVersion(ui.versionName),
            )
        } else {
            ""
        },
    ) { topPad, _ ->
        // 滚动条轨道与内容垫高同口径：顶取展开高（非实时
        // topPad，折叠时轨道顶不再上移与内容脱节）；底取 0
        // ——底预留 navBottom+16 已在滚动视口外 padding
        // 承担（合计 inset+96，胶囊 64+底距 16+inset 之上
        // 再留 16，末行完整可见），轨道再扣一遍即双计。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 0.dp),
                )
                .padding(start = navStart, bottom = navBottom + 16.dp),
        ) {
            // 间距（设置27条④）：首距 16（顶栏高+16 到磁贴）、
            // 组间 16（组前 Spacer 8 + 组标题顶 8）、页脚前 16；
            // 显式 Spacer 承担，不再 spacedBy 叠标题顶距成 24。
            Spacer(Modifier.height(expandedTopPad + 16.dp))
            // 常用四项 2×2 磁贴 A72 横排彩色图标，与下方分组去重；
            // 15 入口全保留。弹幕入口缺席时偏好设置补位磁贴，
            // 列表侧同步去重，不丢入口不重复。
            val danmuAction = actions.openDanmu
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsTile(
                        title = stringResource(Res.string.settings_config_manage),
                        subtitle = stringResource(
                            Res.string.settings_tile_config_subtitle,
                            ui.configCount,
                        ),
                        icon = Md3Icons.Symbol.Link,
                        modifier = Modifier.weight(1f),
                        onClick = actions.openConfigManage,
                    )
                    SettingsTile(
                        title = stringResource(Res.string.settings_theme),
                        subtitle = stringResource(
                            when (ui.themeMode) {
                                1 -> Res.string.theme_mode_light
                                2 -> Res.string.theme_mode_dark
                                else -> Res.string.settings_language_system
                            },
                        ),
                        icon = Md3Icons.Symbol.SystemPersonalization,
                        modifier = Modifier.weight(1f),
                        onClick = actions.openTheme,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsTile(
                        title = stringResource(Res.string.settings_play),
                        subtitle = stringResource(Res.string.settings_tile_play_subtitle),
                        icon = Md3Icons.Symbol.PlayCircle,
                        modifier = Modifier.weight(1f),
                        onClick = actions.openPlaySettings,
                    )
                    if (danmuAction != null) {
                        SettingsTile(
                            title = stringResource(Res.string.settings_danmu_title),
                            subtitle = stringResource(
                                Res.string.settings_tile_danmu_subtitle,
                                stringResource(
                                    if (ui.danmuOpen) Res.string.common_on else Res.string.common_off,
                                ),
                            ),
                            icon = Md3Icons.Symbol.Messages,
                            modifier = Modifier.weight(1f),
                            onClick = danmuAction,
                        )
                    } else {
                        SettingsTile(
                            title = stringResource(Res.string.settings_preference_title),
                            subtitle = stringResource(Res.string.settings_preference_subtitle),
                            icon = Md3Icons.Symbol.AppSettings,
                            modifier = Modifier.weight(1f),
                            onClick = actions.openPreference,
                        )
                    }
                }
            }

            // 播放与内容：磁贴四项已去重，只剩偏好/TMDB/Trakt
            // （偏好补位磁贴时此处不再出现）。
            val contentRows = buildList<@Composable () -> Unit> {
                if (danmuAction != null) {
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_preference_title),
                            subtitle = stringResource(Res.string.settings_preference_subtitle),
                            icon = Md3Icons.Symbol.AppSettings,
                            onClick = actions.openPreference,
                        )
                    }
                }
                actions.openTmdb?.let { openTmdb ->
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_tmdb_title),
                            subtitle = stringResource(Res.string.settings_tmdb_subtitle),
                            icon = Md3Icons.Symbol.Movie,
                            onClick = openTmdb,
                        )
                    }
                }
                actions.openTrakt?.let { openTrakt ->
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_trakt_title),
                            subtitle = stringResource(Res.string.settings_trakt_subtitle),
                            icon = Md3Icons.Symbol.Schedule,
                            valueText = stringResource(
                                if (ui.traktConnected) {
                                    Res.string.trakt_connected
                                } else {
                                    Res.string.trakt_not_connected
                                },
                            ),
                            onClick = openTrakt,
                        )
                    }
                }
            }
            if (contentRows.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                SettingsGroup(title = stringResource(Res.string.settings_group_playback_content)) {
                    contentRows.forEachIndexed { index, row ->
                        SettingsCard(settingsCardPosition(index, contentRows.size), dividerInset = 72.dp) { row() }
                    }
                }
            }

            // 其他：默认启动页/历史上限/清除缓存/DOH/关于/
            // 检查更新/GitHub/日志（弹幕已上磁贴，不再重复）。
            val otherRows = buildList<@Composable () -> Unit> {
                if (showLive) {
                    add {
                        SettingsOptionMenuRow(
                            title = stringResource(Res.string.settings_default_page),
                            subtitle = stringResource(Res.string.settings_default_page_subtitle),
                            icon = Md3Icons.Symbol.HomeScreen,
                            valueText = stringResource(
                                if (ui.defaultLoadLive) Res.string.common_live else Res.string.common_vod,
                            ),
                            options = listOf(
                                stringResource(Res.string.common_vod),
                                stringResource(Res.string.common_live),
                            ),
                            selectedIndex = if (ui.defaultLoadLive) 1 else 0,
                            onSelect = { idx -> actions.setDefaultLoadLive(idx == 1) },
                        )
                    }
                }
                add {
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_history_limit),
                        subtitle = stringResource(Res.string.settings_history_limit_subtitle),
                        icon = Md3Icons.Symbol.Recent,
                        valueText = ui.historyLimitLabel,
                        options = ui.historyLimitOptions,
                        selectedIndex = ui.historyNumIndex,
                        onSelect = actions.setHistoryLimit,
                    )
                }
                add {
                    var showClearCacheDialog by rememberSaveable { mutableStateOf(false) }
                    // 清缓存进行态（㉔）：确认后整行禁用至
                    // onCleared 回调，防重复打开/重复清理。
                    var clearingCache by remember { mutableStateOf(false) }
                    SettingsRow(
                        title = stringResource(Res.string.settings_clear_cache),
                        subtitle = stringResource(Res.string.settings_clear_cache_subtitle),
                        icon = Md3Icons.Symbol.DeletedApps,
                        valueText = ui.cacheSizeText,
                        enabled = !clearingCache,
                        onClick = { showClearCacheDialog = true },
                    )
                    if (showClearCacheDialog) {
                        AVBoxAlertDialog(
                            title = stringResource(Res.string.settings_clear_cache),
                            summary = stringResource(Res.string.settings_clear_cache_confirm_text),
                            confirmText = stringResource(Res.string.common_confirm),
                            confirmDestructive = true,
                            onConfirm = {
                                showClearCacheDialog = false
                                clearingCache = true
                                actions.clearCache {
                                    clearingCache = false
                                    PlatformToast.show(cacheClearedText, true)
                                }
                            },
                            dismissText = stringResource(Res.string.common_cancel),
                            onDismiss = { showClearCacheDialog = false },
                            onDismissRequest = { showClearCacheDialog = false },
                        )
                    }
                }
                add {
                    SettingsOptionMenuRow(
                        title = "DoH",
                        subtitle = stringResource(Res.string.settings_doh_subtitle),
                        icon = Md3Icons.Symbol.Wlan,
                        valueText = ui.dohOptions.getOrNull(ui.dohIndex)
                            ?: stringResource(Res.string.common_off),
                        options = ui.dohOptions,
                        selectedIndex = ui.dohIndex,
                        onSelect = actions.setDohIndex,
                    )
                }
                // 无摘要行行高统一 64（㉔）：与有摘要行同高，
                // 不再 56/64 混排（modifier heightIn 钳最小高）。
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_about),
                        modifier = Modifier.heightIn(min = 64.dp),
                        icon = Md3Icons.Symbol.NotesFill,
                        valueText = vVersion(ui.versionName).ifEmpty { null },
                        onClick = { aboutOpen = true },
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        modifier = Modifier.heightIn(min = 64.dp),
                        // 版本统一 vX（㉔）：versionText 为裸版本号。
                        valueText = vVersion(PlaySettingsPort.versionText())
                            .ifEmpty { null },
                        icon = Md3Icons.Symbol.SystemUpdate,
                        enabled = !updateChecking,
                        onClick = onCheckUpdate,
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_github),
                        modifier = Modifier.heightIn(min = 64.dp),
                        icon = Res.drawable.ic_settings_github,
                        onClick = actions.openGithub,
                    )
                }
                if (openLogs != null) {
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            modifier = Modifier.heightIn(min = 64.dp),
                            icon = Md3Icons.Symbol.Log1,
                            onClick = openLogs,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            SettingsGroup(title = stringResource(Res.string.settings_group_other)) {
                otherRows.forEachIndexed { index, row ->
                    SettingsCard(settingsCardPosition(index, otherRows.size), dividerInset = 72.dp) { row() }
                }
            }
            Spacer(Modifier.height(16.dp))

            // 页脚一行小字（设置精致化⑨：删状态摘要卡，版本/
            // 配置/缓存/Trakt 状态各归其行，不再四处重复）。
            Text(
                text = if (ui.versionName.isNotEmpty()) {
                    "OneBox ${vVersion(ui.versionName)}"
                } else {
                    "OneBox"
                },
                style = Md3Theme.textStyles.bodySmall,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
    }

}

private fun settingsCardPosition(index: Int, count: Int): SettingsCardPosition = when {
    count <= 1 -> SettingsCardPosition.SINGLE
    index == 0 -> SettingsCardPosition.FIRST
    index == count - 1 -> SettingsCardPosition.LAST
    else -> SettingsCardPosition.MIDDLE
}

/**
 * 快捷磁贴 A72（2026-12-25 用户选定再压扁）：高 72 横排、
 * 圆角 20（shapes.largeIncreased），徽章 36 彩色 16% 底
 * （字形压暗提对比，㉓）+ 彩色实心图标在左，标题 15、
 * 副标题 12/16（真值）在右；横内距 12、徽章距 8；
 * 四磁贴同灰面（配置假选中蓝底+对勾退役，精致化②），
 * 按下态 surfaceContainerHigh + ripple（蓝框退役），整块可点；
 * 纯黑档卡面抬 surfaceContainerHigh、按下再抬 Highest（③）；
 * 禁用整块置灰（㉓）。
 */
@Composable
private fun SettingsTile(
    title: String,
    subtitle: String,
    icon: VariableSymbol,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = Md3Theme.shapes.largeIncreased
    Row(
        modifier = modifier
            .height(72.dp)
            .graphicsLayer {
                val scale = if (pressed) 0.99f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                when {
                    // 纯黑抬档（③）：常态 High、按下 Highest。
                    Md3Theme.colorScheme.surfaceContainer ==
                        Color.Black ->
                        if (pressed && enabled) {
                            Md3Theme.colorScheme.surfaceContainerHighest
                        } else {
                            Md3Theme.colorScheme.surfaceContainerHigh
                        }
                    pressed && enabled ->
                        Md3Theme.colorScheme.surfaceContainerHigh
                    else -> Md3Theme.colorScheme.surfaceContainer
                },
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconBadge(
            icon, title, badgeSize = 36.dp, glyphSize = 20.dp, enabled = enabled,
        )
        Spacer(Modifier.size(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = Md3Theme.textStyles.titleMediumEmphasized.copy(fontSize = 15.sp), // design-gate:exempt 磁贴A72用户选定档标题15，无对应textStyles角色
                color = if (enabled) {
                    Md3Theme.colorScheme.onSurface
                } else {
                    Md3Theme.colorScheme.disabledOnSecondaryVariant
                },
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                // 磁贴副标题 12/16（A72 压扁档）。
                style = Md3Theme.textStyles.summary13.copy(
                    fontSize = 12.sp, // design-gate:exempt 磁贴A72副标题12/16用户选定档，无对应textStyles角色
                    lineHeight = 16.sp,
                ),
                color = if (enabled) {
                    Md3Theme.colorScheme.onSurfaceVariantSummary
                } else {
                    Md3Theme.colorScheme.disabledOnSecondaryVariant
                },
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 关于整页：图标盒 88dp/圆角 28、应用名 headlineLarge
 * （上距 16/下距 4）、版本 bodyMedium
 * onSurfaceVariantSummary 居中（版本 vX 统一，㉔），其下
 * 说明卡与「更多」分组卡，卡外边距 16、首距 16、组间 16
 * （说明卡→组标题 Spacer 8+标题顶 8，④），无摘要行高
 * 统一 64（㉔）。
 */
@Composable
private fun AboutPage(
    versionName: String,
    navStart: androidx.compose.ui.unit.Dp,
    navBottom: androidx.compose.ui.unit.Dp,
    onNavigateBack: () -> Unit,
) {
    val listState = rememberScrollState()
    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.settings_about),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(
                Md3Icons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = onNavigateBack,
            )
        },
    ) { topPad, _ ->
        // 轨道口径同设置主页：顶展开高、底 0（底预留在
        // 滚动视口外 padding，不双计）。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 0.dp),
                )
                .padding(start = navStart, bottom = navBottom + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(expandedTopPad + 16.dp))
            // 真图标：与桌面图标同源（.icon/onebox_icon.png
            // 解码入 composeResources），88dp 盒 + 24dp
            // squircle 裁切同 example AboutPage logo 位；
            // Play 字形占位退役。
            Image(
                painter = painterResource(Res.drawable.onebox_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(88.dp)
                    .clip(Md3Theme.shapes.extraLarge),
            )
            Text(
                text = "OneBox",
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                color = Md3Theme.colorScheme.onBackground,
                style = Md3Theme.textStyles.headlineLarge,
                textAlign = TextAlign.Center,
            )
            if (versionName.isNotEmpty()) {
                Text(
                    text = stringResource(
                        Res.string.settings_about_version,
                        bareVersion(versionName),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    style = Md3Theme.textStyles.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = stringResource(Res.string.settings_app_tagline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                style = Md3Theme.textStyles.bodyMedium,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            // 免责卡对比（设置27条㉕）：卡面抬到 surfaceContainer
            // （同分组卡档，纯黑抬 High 防与画布同色），正文
            // 首段 onSurface、其余 onSurfaceVariant，不再
            // Low 面 + summary 灰双低对比；出处 URL 可点
            // （primary + 下划线，48dp 触控行）。
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                insideMargin = PaddingValues(16.dp),
                colors = CardDefaults.tonalColors(
                    color = if (
                        Md3Theme.colorScheme.surfaceContainer ==
                        Color.Black
                    ) {
                        Md3Theme.colorScheme.surfaceContainerHigh
                    } else {
                        Md3Theme.colorScheme.surfaceContainer
                    },
                    contentColor = Md3Theme.colorScheme.onSurfaceVariant,
                ),
            ) {
                val paragraphs = stringResource(Res.string.settings_about_disclaimer)
                    .split("\n\n")
                paragraphs.forEachIndexed { index, paragraph ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    paragraph.split("\n").forEach { line ->
                        if (line.startsWith("http://") || line.startsWith("https://")) {
                            Text(
                                text = line,
                                style = Md3Theme.textStyles.bodySmall.copy(
                                    textDecoration = TextDecoration.Underline,
                                ),
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) {
                                        PlatformNavigator.openUrl(line)
                                    }
                                    .padding(vertical = 12.dp),
                            )
                        } else {
                            Text(
                                text = line,
                                style = if (index == 0) {
                                    Md3Theme.textStyles.bodyMedium
                                } else {
                                    Md3Theme.textStyles.bodySmall
                                },
                                color = if (index == 0) {
                                    Md3Theme.colorScheme.onSurface
                                } else {
                                    Md3Theme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
            // GitHub/检查更新/日志去重（设置27条㉕）：三入口
            // 主设置「其他」组已有，关于页不再重复整组；
            // 出处链接由上方免责卡 URL 可点承接。updateChecking/
            // onCheckUpdate/onOpenGithub/onOpenLogs 参数保留
            // 调用点兼容，不再在本页消费。
        }
    }
}

@Composable
fun TextEditDialog(
    title: String,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    // 批4补全：label/键盘参数化、取消钮、自动聚焦、空禁用、
    // Done 提交，与添加订阅标杆同语言。
    label: String? = null,
    keyboardType: KeyboardType = KeyboardType.Uri,
) {
    var text by rememberSaveable { mutableStateOf(initialText) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    AVBoxAlertDialog(
        title = title,
        confirmText = stringResource(Res.string.common_confirm),
        confirmEnabled = text.isNotBlank(),
        onConfirm = { if (text.isNotBlank()) onConfirm(text.trim()) },
        dismissText = stringResource(Res.string.common_cancel),
        onDismiss = onDismiss,
        onDismissRequest = onDismiss,
    ) {
        TonalTextField(
            state = rememberHoistedTextFieldState(text) { text = it },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            lineLimits = TextFieldLineLimits.SingleLine,
            label = label ?: stringResource(Res.string.dialog_api_url_hint),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = KeyboardActionHandler {
                if (text.isNotBlank()) onConfirm(text.trim())
            },
        )
    }
}
