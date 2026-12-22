package com.github.avbox.osc.ui.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.osc.ui.platform.appBadgeShape
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

@Stable
data class SettingsPageUi(
    val versionName: String = "",
    val appIcon: Painter? = null,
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
    var aboutSheet by remember { mutableStateOf(false) }
    val cacheClearedText = stringResource(Res.string.toast_cache_cleared)

    val listState = rememberScrollState()

    AppTopBarScaffold(
        topBarStartInset = navStart,
        titleContent = {
            Text(
                text = stringResource(Res.string.tab_mine),
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
            )
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listState)
                .padding(horizontal = 16.dp)
                .padding(start = navStart, bottom = 8.dp + navBottom),
            // 组距与各设置子页统一 28dp（子页 Spacer(28dp)）。
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Spacer(Modifier.height(topPad - 20.dp))

            AppInfoHeaderCard(versionName = ui.versionName, appIcon = ui.appIcon)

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
                        icon = MiuixIcons.Symbol.Theme,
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
                        icon = MiuixIcons.Symbol.Play,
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
                    SettingsCard(SettingsCardPosition.LAST) {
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
                        icon = MiuixIcons.Symbol.Delete,
                        iconContainerColor = red.container,
                        iconTint = red.tint,
                        valueText = ui.cacheSizeText,
                        onClick = { showClearCacheDialog = true },
                    )
                    if (showClearCacheDialog) {
                        val dismissThen = LocalSheetDismissThen.current
                        AVBoxAlertDialog(
                            onDismissRequest = { showClearCacheDialog = false },
                            title = { Text(stringResource(Res.string.settings_clear_cache)) },
                            text = { Text(stringResource(Res.string.settings_clear_cache_confirm_text)) },
                            dismissButton = {
                                TextButton(
                                    text = stringResource(Res.string.common_cancel),
                                    onClick = { showClearCacheDialog = false },
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    text = stringResource(Res.string.common_confirm),
                                    onClick = {
                                        showClearCacheDialog = false
                                        dismissThen {
                                            actions.clearCache {
                                                PlatformToast.show(cacheClearedText, true)
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.textButtonColorsPrimary(),
                                )
                            },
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
                        icon = MiuixIcons.Symbol.Info,
                        iconContainerColor = grey.container,
                        iconTint = grey.tint,
                        onClick = { aboutSheet = true },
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

    if (aboutSheet) {
        AboutSheet(versionName = ui.versionName, onDismiss = { aboutSheet = false })
    }
}

@Composable
private fun AboutSheet(versionName: String, onDismiss: () -> Unit) {
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.settings_about),
        modifier = Modifier.fillMaxHeight(AboutSheetHeightFraction),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            if (versionName.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.settings_about_version, versionName),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            Text(
                text = stringResource(Res.string.settings_about_disclaimer),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

private const val AboutSheetHeightFraction = 0.6f

private val VersionPillShape = RoundedCornerShape(50)

private val AppBadgeSize = 76.dp

private const val AppIconGlyphScale = 1.26f

@Composable
private fun AppInfoHeaderCard(versionName: String, appIcon: Painter?) {
    val scheme = MiuixTheme.colorScheme
    val contentColor = scheme.onSurface
    Card(
        modifier = Modifier.fillMaxWidth(),
        // 官方 Card 圆角 16dp；内边距取 BasicComponent InsideMargin 16dp。
        cornerRadius = CardDefaults.CornerRadius,
        insideMargin = PaddingValues(16.dp),
        // HyperOS 白卡（深色 #1C1C1E），与 SettingsCard 默认卡面同角色，不再用浅蓝 primaryContainer。
        colors = CardDefaults.defaultColors(
            color = scheme.surfaceContainer,
            contentColor = contentColor,
        ),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(AppBadgeSize)
                    .clip(appBadgeShape()),
                contentAlignment = Alignment.Center,
            ) {
                if (appIcon != null) {
                    Image(
                        painter = appIcon,
                        contentDescription = null,
                        modifier = Modifier.size(AppBadgeSize),
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "OneBox",
                    style = MiuixTheme.textStyles.title2,
                    color = contentColor,
                )
                Text(
                    text = stringResource(Res.string.settings_app_tagline),
                    style = MiuixTheme.textStyles.body1,
                    color = scheme.onSurfaceVariantSummary,
                )
            }
        }
        VersionPill(versionText = versionName.ifEmpty { "-" })
      }
    }
}

@Composable
private fun VersionPill(versionText: String) {
    val scheme = MiuixTheme.colorScheme
    val contentColor = scheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(VersionPillShape)
            // HyperOS 版本横条为白卡上的灰色内嵌条（浅色 #F2F2F2，深色相应灰）。
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_app_version),
            style = MiuixTheme.textStyles.body1,
            color = scheme.onSurfaceVariantSummary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = versionText,
            style = MiuixTheme.textStyles.headline2,
            color = contentColor,
        )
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

@Suppress("DEPRECATION")
@Composable
fun TextEditDialog(
    title: String,
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialText) }
    AVBoxAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = stringResource(Res.string.dialog_api_url_hint),
                useLabelAsPlaceholder = true,
            )
        },
        confirmButton = {
            val dismissThen = LocalSheetDismissThen.current
            TextButton(
                text = stringResource(Res.string.common_confirm),
                onClick = { dismissThen { onConfirm(text.trim()) } },
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        },
    )
}
