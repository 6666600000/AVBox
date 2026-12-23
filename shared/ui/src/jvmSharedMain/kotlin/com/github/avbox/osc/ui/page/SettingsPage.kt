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
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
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
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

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
                    PaddingValues(top = topPad, bottom = navBottom + 12.dp),
                )
                .padding(start = navStart, bottom = navBottom + 12.dp),
            // 组距官方 example 12dp（卡底距档）。
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 首距 12 由 Column spacedBy(12) 承担（Spacer 只补顶栏高）。
            Spacer(Modifier.height(topPad))

            // HyperOS 原生色板：彩色图标底降饱和（浅底 + 中饱和字），深色为同色相暗版。
            val blue = settingsIconColors(0xFFE8F0FE, 0xFF0A59F7, 0xFF1C2F4D, 0xFF6FA8FF)
            val purple = settingsIconColors(0xFFF0EBFC, 0xFF7B61FF, 0xFF2E2752, 0xFFA893FF)
            val green = settingsIconColors(0xFFE6F6EC, 0xFF1FA05A, 0xFF17382A, 0xFF4CC38A)
            val orange = settingsIconColors(0xFFFDF2E2, 0xFFE8911E, 0xFF45301A, 0xFFF0A85C)
            val pink = settingsIconColors(0xFFFCE9EE, 0xFFE05078, 0xFF452431, 0xFFF07FA0)
            val cyan = settingsIconColors(0xFFE6F6FA, 0xFF1496B4, 0xFF173A45, 0xFF4FB3CC)
            val indigo = settingsIconColors(0xFFECEBFC, 0xFF5B5BD6, 0xFF2A2C52, 0xFF9B9BE8)
            val red = settingsIconColors(0xFFFDECEA, 0xFFD64541, 0xFF472625, 0xFFF08A80)
            val amber = settingsIconColors(0xFFFBF2DC, 0xFFCE8A1E, 0xFF44351A, 0xFFE3B355)
            val grey = settingsIconColors(0xFFEFF0F2, 0xFF5A6068, 0xFF2E3136, 0xFFA8ADB6)

            SettingsGroup(title = stringResource(Res.string.settings_group_subscription_appearance)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_config_manage),
                        subtitle = stringResource(Res.string.settings_config_manage_subtitle),
                        icon = MiuixIcons.Symbol.Link,
                        iconContainerColor = blue.container,
                        iconTint = blue.tint,
                        onClick = actions.openConfigManage,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_theme),
                        subtitle = stringResource(Res.string.settings_theme_subtitle),
                        icon = MiuixIcons.Symbol.SystemPersonalization,
                        iconContainerColor = purple.container,
                        iconTint = purple.tint,
                        onClick = actions.openTheme,
                    )
                }
            }

            SettingsGroup(title = stringResource(Res.string.settings_group_playback_content)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_play),
                        subtitle = stringResource(Res.string.settings_play_subtitle),
                        icon = MiuixIcons.Symbol.ShortVideo,
                        iconContainerColor = green.container,
                        iconTint = green.tint,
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
                        icon = MiuixIcons.Symbol.AppSettings,
                        iconContainerColor = orange.container,
                        iconTint = orange.tint,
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
                            icon = MiuixIcons.Symbol.Movie,
                        iconContainerColor = pink.container,
                        iconTint = pink.tint,
                            onClick = openTmdb,
                        )
                    }
                }
                actions.openTrakt?.let { openTrakt ->
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_trakt_title),
                            subtitle = stringResource(Res.string.settings_trakt_subtitle),
                            icon = MiuixIcons.Symbol.Schedule,
                            iconContainerColor = red.container,
                            iconTint = red.tint,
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
                            icon = MiuixIcons.Symbol.HomeScreen,
                        iconContainerColor = cyan.container,
                        iconTint = cyan.tint,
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
                            icon = MiuixIcons.Symbol.Messages,
                        iconContainerColor = green.container,
                        iconTint = green.tint,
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
                        icon = MiuixIcons.Symbol.Recent,
                        iconContainerColor = indigo.container,
                        iconTint = indigo.tint,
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
                        icon = MiuixIcons.Symbol.DeletedApps,
                        iconContainerColor = red.container,
                        iconTint = red.tint,
                        valueText = ui.cacheSizeText,
                        onClick = { showClearCacheDialog = true },
                    )
                    if (showClearCacheDialog) {
                        AVBoxAlertDialog(
                            title = stringResource(Res.string.settings_clear_cache),
                            summary = stringResource(Res.string.settings_clear_cache_confirm_text),
                            confirmText = stringResource(Res.string.common_confirm),
                            // 危险色确认钮：官方 GlassDialogButtonRole.Destructive。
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
                        icon = MiuixIcons.Symbol.Wlan,
                        iconContainerColor = blue.container,
                        iconTint = blue.tint,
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
                        icon = MiuixIcons.Symbol.NotesFill,
                        iconContainerColor = grey.container,
                        iconTint = grey.tint,
                        onClick = { aboutOpen = true },
                    )
                }

                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        subtitle = stringResource(Res.string.settings_check_update_subtitle),
                        valueText = PlaySettingsPort.versionText(),
                        icon = MiuixIcons.Symbol.SystemUpdate,
                        iconContainerColor = green.container,
                        iconTint = green.tint,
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
                        iconContainerColor = purple.container,
                        iconTint = purple.tint,
                        onClick = actions.openGithub,
                    )
                }

                if (openLogs != null) {
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            subtitle = stringResource(Res.string.settings_logs_subtitle),
                            icon = MiuixIcons.Symbol.Log1,
                        iconContainerColor = amber.container,
                        iconTint = amber.tint,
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
                MiuixIcons.Symbol.Back,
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
                    PaddingValues(top = topPad, bottom = navBottom + 12.dp),
                )
                .padding(start = navStart, bottom = navBottom + 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topPad + 12.dp))
            // 真图标：与桌面图标同源（.icon/onebox_icon.png
            // 解码入 composeResources），88dp 盒 + 24dp
            // squircle 裁切同 example AboutPage logo 位；
            // Play 字形占位退役。
            Image(
                painter = painterResource(Res.drawable.onebox_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(88.dp)
                    .squircleClip(24.dp),
            )
            Text(
                text = "OneBox",
                modifier = Modifier.padding(top = 12.dp, bottom = 5.dp),
                color = MiuixTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp,
                textAlign = TextAlign.Center,
            )
            if (versionName.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.settings_about_version, versionName),
                    modifier = Modifier.fillMaxWidth(),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = stringResource(Res.string.settings_app_tagline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            // 关于页卡走官方 GlassCard（example AboutPage 同款）。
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
            Spacer(Modifier.height(12.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                insideMargin = PaddingValues(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.settings_about_disclaimer),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

private data class SettingsIconColors(val container: Color, val tint: Color)

/** 方案 A 彩色图标底：浅色用淡底深字，深色用暗底亮字，随主题背景明度切换。 */
@Composable
private fun settingsIconColors(
    lightContainer: Long,
    lightTint: Long,
    darkContainer: Long,
    darkTint: Long,
): SettingsIconColors {
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        SettingsIconColors(Color(darkContainer), Color(darkTint))
    } else {
        SettingsIconColors(Color(lightContainer), Color(lightTint))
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
        // 对话框玻璃面用官方 GlassTextField（state 版，浮动标签），
        // 不用已弃用 String 版 TextField。
        GlassTextField(
            state = rememberHoistedTextFieldState(text) { text = it },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            label = stringResource(Res.string.dialog_api_url_hint),
        )
    }
}
