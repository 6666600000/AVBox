package com.github.avbox.osc.ui.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.rememberScrollState
import com.github.avbox.osc.ui.md3host.TonalCard
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.TonalTextField
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsIconBadge
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape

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
            onOpenGithub = actions.openGithub,
            onOpenLogs = openLogs,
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
                ui.versionName,
            )
        } else {
            ""
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = topPad, bottom = navBottom + 16.dp),
                )
                .padding(start = navStart, bottom = navBottom + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 首距 12 由 Column spacedBy(12) 承担（Spacer 只补顶栏高）。
            Spacer(Modifier.height(topPad))
            // B 深化：常用四项 2×2 Expressive 磁贴（配置管理
            // 选中容器+对勾，其余灰卡），与下方分组列表去重；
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
                        selected = true,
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
                        selected = false,
                        modifier = Modifier.weight(1f),
                        onClick = actions.openTheme,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsTile(
                        title = stringResource(Res.string.settings_play),
                        subtitle = stringResource(Res.string.settings_tile_play_subtitle),
                        icon = Md3Icons.Symbol.ShortVideo,
                        selected = false,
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
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = danmuAction,
                        )
                    } else {
                        SettingsTile(
                            title = stringResource(Res.string.settings_preference_title),
                            subtitle = stringResource(Res.string.settings_preference_subtitle),
                            icon = Md3Icons.Symbol.AppSettings,
                            selected = false,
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
                SettingsGroup(title = stringResource(Res.string.settings_group_playback_content)) {
                    contentRows.forEachIndexed { index, row ->
                        SettingsCard(settingsCardPosition(index, contentRows.size)) { row() }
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
                    SettingsRow(
                        title = stringResource(Res.string.settings_clear_cache),
                        subtitle = stringResource(Res.string.settings_clear_cache_subtitle),
                        icon = Md3Icons.Symbol.DeletedApps,
                        valueText = ui.cacheSizeText,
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
                                actions.clearCache {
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
                        title = "DOH",
                        subtitle = stringResource(Res.string.settings_doh_subtitle),
                        icon = Md3Icons.Symbol.Wlan,
                        valueText = ui.dohOptions.getOrNull(ui.dohIndex)
                            ?: stringResource(Res.string.common_off),
                        options = ui.dohOptions,
                        selectedIndex = ui.dohIndex,
                        onSelect = actions.setDohIndex,
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_about),
                        subtitle = stringResource(Res.string.settings_about_subtitle),
                        icon = Md3Icons.Symbol.NotesFill,
                        valueText = if (ui.versionName.isNotEmpty()) {
                            "v${ui.versionName}"
                        } else {
                            null
                        },
                        onClick = { aboutOpen = true },
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        subtitle = stringResource(Res.string.settings_check_update_subtitle),
                        valueText = PlaySettingsPort.versionText(),
                        icon = Md3Icons.Symbol.SystemUpdate,
                        onClick = { PlaySettingsPort.checkUpdate() },
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_github),
                        subtitle = stringResource(Res.string.settings_github_subtitle),
                        icon = Res.drawable.ic_settings_github,
                        onClick = actions.openGithub,
                    )
                }
                if (openLogs != null) {
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            subtitle = stringResource(Res.string.settings_logs_subtitle),
                            icon = Md3Icons.Symbol.Log1,
                            onClick = openLogs,
                        )
                    }
                }
            }
            SettingsGroup(title = stringResource(Res.string.settings_group_other)) {
                otherRows.forEachIndexed { index, row ->
                    SettingsCard(settingsCardPosition(index, otherRows.size)) { row() }
                }
            }

            // 状态摘要卡（滚动尾）：版本/配置数/缓存/Trakt 真值。
            TonalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                insideMargin = PaddingValues(16.dp),
                colors = com.github.avbox.osc.ui.md3host.TonalCardDefaults.colors(
                    color = Md3Theme.colorScheme.surfaceContainer,
                    contentColor = Md3Theme.colorScheme.onSurface,
                ),
            ) {
                Text(
                    text = if (ui.versionName.isNotEmpty()) {
                        "OneBox v${ui.versionName}"
                    } else {
                        "OneBox"
                    },
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Md3Theme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        Res.string.settings_summary_line,
                        ui.configCount,
                        ui.cacheSizeText.ifEmpty { "—" },
                        stringResource(
                            if (ui.traktConnected) {
                                Res.string.trakt_connected
                            } else {
                                Res.string.trakt_not_connected
                            },
                        ),
                    ),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                )
            }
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
 * B 深化快捷磁贴：28 圆角、整块可点（远大于 48dp 触控），
 * 选中态 secondaryContainer 底+右上对勾，按下态主色描边+
 * 内缩（state layer 由 clickable ripple 承担），默认灰卡无描边。
 */
@Composable
private fun SettingsTile(
    title: String,
    subtitle: String,
    icon: VariableSymbol,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .height(104.dp)
            .graphicsLayer {
                val scale = if (pressed) 0.98f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                if (selected) {
                    Md3Theme.colorScheme.secondaryContainer
                } else {
                    Md3Theme.colorScheme.surfaceContainer
                },
            )
            .then(
                if (pressed) {
                    Modifier.border(2.dp, Md3Theme.colorScheme.primary, shape)
                } else {
                    Modifier
                },
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(16.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsIconBadge(icon, title)
            Spacer(Modifier.weight(1f))
            Text(
                text = title,
                style = Md3Theme.textStyles.titleMediumEmphasized,
                color = if (selected) {
                    Md3Theme.colorScheme.onSecondaryContainer
                } else {
                    Md3Theme.colorScheme.onSurface
                },
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = Md3Theme.textStyles.bodySmall,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
            )
        }
        if (selected) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Ok),
                contentDescription = null,
                tint = Md3Theme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp),
            )
        }
    }
}

/**
 * 关于整页（官方 example AboutPage 规格）：图标盒 88dp/圆角
 * 24、应用名 35sp Bold（上距 12/下距 5）、版本 14sp
 * onSurfaceVariantSummary 居中，其下分组卡（源仓库行）与
 * 说明卡，卡外边距 12、卡距 12、尾距 12。官方背景特效/
 * 滚动折叠图标动画依赖其 BgEffect 与整页路由，本站无对应
 * 宿主，不复刻（见汇报）。
 */
@Composable
private fun AboutPage(
    versionName: String,
    navStart: androidx.compose.ui.unit.Dp,
    navBottom: androidx.compose.ui.unit.Dp,
    onNavigateBack: () -> Unit,
    onOpenGithub: () -> Unit,
    onOpenLogs: (() -> Unit)? = null,
) {
    val listState = rememberScrollState()
    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.settings_about),
        navigationIcon = {
            TopBarActionBox(
                Md3Icons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = onNavigateBack,
            )
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = topPad, bottom = navBottom + 16.dp),
                )
                .padding(start = navStart, bottom = navBottom + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topPad + 16.dp))
            // 真图标：与桌面图标同源（.icon/onebox_icon.png
            // 解码入 composeResources），88dp 盒 + 24dp
            // squircle 裁切同 example AboutPage logo 位；
            // Play 字形占位退役。
            Image(
                painter = painterResource(Res.drawable.onebox_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(28.dp)),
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
                    text = stringResource(Res.string.settings_about_version, versionName),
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
            // 免责卡 MD3 化：次级信息降一档——surfaceContainerLow
            // 低层级面（与上方 GitHub 分组卡拉开层级）、正文
            // bodyMedium/onSurfaceVariant、出处段 bodySmall，
            // 段间距 12；不再 bodyLarge/onBackground 与主内容同级。
            TonalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                insideMargin = PaddingValues(16.dp),
                colors = com.github.avbox.osc.ui.md3host.TonalCardDefaults.colors(
                    color = Md3Theme.colorScheme.surfaceContainerLow,
                    contentColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
                ),
            ) {
                val paragraphs = stringResource(Res.string.settings_about_disclaimer)
                    .split("\n\n")
                paragraphs.forEachIndexed { index, paragraph ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    Text(
                        text = paragraph,
                        style = if (index == 0) {
                            Md3Theme.textStyles.bodyMedium
                        } else {
                            Md3Theme.textStyles.bodySmall
                        },
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            // B 深化「更多」组：GitHub/检查更新/日志与主设置
            // 同行形态（入口与主设置重复属关于页惯例）。
            val aboutRows = buildList<@Composable () -> Unit> {
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_github),
                        subtitle = stringResource(Res.string.settings_github_subtitle),
                        icon = Res.drawable.ic_settings_github,
                        onClick = onOpenGithub,
                    )
                }
                add {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        subtitle = stringResource(Res.string.settings_check_update_subtitle),
                        valueText = PlaySettingsPort.versionText(),
                        icon = Md3Icons.Symbol.SystemUpdate,
                        onClick = { PlaySettingsPort.checkUpdate() },
                    )
                }
                if (onOpenLogs != null) {
                    add {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            subtitle = stringResource(Res.string.settings_logs_subtitle),
                            icon = Md3Icons.Symbol.Log1,
                            onClick = onOpenLogs,
                        )
                    }
                }
            }
            SettingsGroup(title = stringResource(Res.string.settings_about_more)) {
                aboutRows.forEachIndexed { index, row ->
                    SettingsCard(settingsCardPosition(index, aboutRows.size)) { row() }
                }
            }
        }
    }
}

@Composable
fun TextEditDialog(
    title: String,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialText) }
    AVBoxAlertDialog(
        title = title,
        confirmText = stringResource(Res.string.common_confirm),
        onConfirm = { onConfirm(text.trim()) },
        onDismissRequest = onDismiss,
    ) {
        // 对话框玻璃面用官方 TonalTextField（state 版，浮动标签），
        // 不用已弃用 String 版 TextField。
        TonalTextField(
            state = rememberHoistedTextFieldState(text) { text = it },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            label = stringResource(Res.string.dialog_api_url_hint),
        )
    }
}
