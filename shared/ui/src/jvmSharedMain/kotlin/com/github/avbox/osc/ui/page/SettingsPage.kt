package com.github.avbox.osc.ui.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.github.avbox.osc.ui.md3.Md3Icons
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
        )
        return
    }

    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.tab_mine),
        // 官方形态：无应用信息头卡，版本号走顶栏 subtitle
        // （example SettingsPage 同款）。
        largeSubtitle = if (ui.versionName.isNotEmpty()) {
            stringResource(Res.string.settings_about_version, ui.versionName)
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
            // 设置图标灰面多形态（全规范批 5）：容器/字形走 SettingsGroup
            // 默认灰面角色色，不再逐行彩色底。

            SettingsGroup(title = stringResource(Res.string.settings_group_subscription_appearance)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_config_manage),
                        subtitle = stringResource(Res.string.settings_config_manage_subtitle),
                        icon = Md3Icons.Symbol.Link,
                        onClick = actions.openConfigManage,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_theme),
                        subtitle = stringResource(Res.string.settings_theme_subtitle),
                        icon = Md3Icons.Symbol.SystemPersonalization,
                        onClick = actions.openTheme,
                    )
                }
            }

            SettingsGroup(title = stringResource(Res.string.settings_group_playback_content)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_play),
                        subtitle = stringResource(Res.string.settings_play_subtitle),
                        icon = Md3Icons.Symbol.ShortVideo,
                        onClick = actions.openPlaySettings,
                    )
                }
                SettingsCard(
                    if (actions.openTmdb != null) {
                        SettingsCardPosition.MIDDLE
                    } else {
                        SettingsCardPosition.LAST
                    },
                ) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_preference_title),
                        subtitle = stringResource(Res.string.settings_preference_subtitle),
                        icon = Md3Icons.Symbol.AppSettings,
                        onClick = actions.openPreference,
                    )
                }
                actions.openTmdb?.let { openTmdb ->
                    SettingsCard(
                        if (actions.openTrakt != null) {
                            SettingsCardPosition.MIDDLE
                        } else {
                            SettingsCardPosition.LAST
                        },
                    ) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_tmdb_title),
                            subtitle = stringResource(Res.string.settings_tmdb_subtitle),
                            icon = Md3Icons.Symbol.Movie,
                            onClick = openTmdb,
                        )
                    }
                }
                actions.openTrakt?.let { openTrakt ->
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_trakt_title),
                            subtitle = stringResource(Res.string.settings_trakt_subtitle),
                            icon = Md3Icons.Symbol.Schedule,
                            onClick = openTrakt,
                        )
                    }
                }
            }

            SettingsGroup(title = stringResource(Res.string.settings_group_other)) {
                if (showLive) {
                    SettingsCard(SettingsCardPosition.FIRST) {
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
                actions.openDanmu?.let { openDanmu ->
                    SettingsCard(
                        if (showLive) SettingsCardPosition.MIDDLE else SettingsCardPosition.FIRST,
                    ) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_danmu_title),
                            subtitle = stringResource(Res.string.settings_danmu_subtitle),
                            icon = Md3Icons.Symbol.Messages,
                            onClick = openDanmu,
                        )
                    }
                }
                SettingsCard(
                    if (showLive || actions.openDanmu != null) {
                        SettingsCardPosition.MIDDLE
                    } else {
                        SettingsCardPosition.FIRST
                    },
                ) {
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
                SettingsCard(SettingsCardPosition.MIDDLE) {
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
                            // 危险色确认钮：官方 Md3DialogButtonRole.Destructive。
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
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsOptionMenuRow(
                        title = "DOH",
                        subtitle = stringResource(Res.string.settings_doh_subtitle),
                        icon = Md3Icons.Symbol.Wlan,
                        valueText = ui.dohOptions.getOrNull(ui.dohIndex) ?: stringResource(Res.string.common_off),
                        options = ui.dohOptions,
                        selectedIndex = ui.dohIndex,
                        onSelect = actions.setDohIndex,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_about),
                        subtitle = stringResource(Res.string.settings_about_subtitle),
                        icon = Md3Icons.Symbol.NotesFill,
                        onClick = { aboutOpen = true },
                    )
                }

                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        subtitle = stringResource(Res.string.settings_check_update_subtitle),
                        valueText = PlaySettingsPort.versionText(),
                        icon = Md3Icons.Symbol.SystemUpdate,
                        onClick = { PlaySettingsPort.checkUpdate() },
                    )
                }

                SettingsCard(
                    if (openLogs != null) SettingsCardPosition.MIDDLE else SettingsCardPosition.LAST,
                ) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_github),
                        subtitle = stringResource(Res.string.settings_github_subtitle),
                        icon = Res.drawable.ic_settings_github,
                        onClick = actions.openGithub,
                    )
                }

                if (openLogs != null) {
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            subtitle = stringResource(Res.string.settings_logs_subtitle),
                            icon = Md3Icons.Symbol.Log1,
                            onClick = openLogs,
                        )
                    }
                }
            }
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
            // 关于页卡走官方 TonalCard（example AboutPage 同款）。
            SettingsGroup(title = null, glass = true) {
                SettingsCard(SettingsCardPosition.SINGLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_github),
                        subtitle = stringResource(Res.string.settings_github_subtitle),
                        icon = Res.drawable.ic_settings_github,
                        onClick = onOpenGithub,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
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
