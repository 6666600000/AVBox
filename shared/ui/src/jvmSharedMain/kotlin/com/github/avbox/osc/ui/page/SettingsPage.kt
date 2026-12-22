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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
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
                style = MiuixTheme.textStyles.title2,
                fontWeight = FontWeight.Bold,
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(topPad - 20.dp))

            AppInfoHeaderCard(versionName = ui.versionName, appIcon = ui.appIcon)

            val blue = settingsIconColors(0xFFDCE9FF, 0xFF2563EB, 0xFF1E3A5F, 0xFF7FB0FF)
            val purple = settingsIconColors(0xFFE9E2FF, 0xFF7C4DFF, 0xFF352A5E, 0xFFB79CFF)
            val green = settingsIconColors(0xFFD9F2E3, 0xFF0E9F6E, 0xFF173D2C, 0xFF5ED6A5)
            val orange = settingsIconColors(0xFFFFE8D1, 0xFFF97316, 0xFF4A2E17, 0xFFFFB26B)
            val pink = settingsIconColors(0xFFFFE0EA, 0xFFEC4899, 0xFF4A2436, 0xFFFF8FB8)
            val cyan = settingsIconColors(0xFFD6F0FA, 0xFF0891B2, 0xFF173F4D, 0xFF5CC8E6)
            val indigo = settingsIconColors(0xFFE0E4FF, 0xFF4F46E5, 0xFF2A2E5E, 0xFFA5B4FC)
            val red = settingsIconColors(0xFFFFE1DE, 0xFFDC2626, 0xFF4D2422, 0xFFFF9D94)
            val amber = settingsIconColors(0xFFFFF0CC, 0xFFD97706, 0xFF4A3814, 0xFFFFC95C)
            val grey = settingsIconColors(0xFFE6E8EC, 0xFF4B5563, 0xFF33373D, 0xFFB6BCC6)

            SettingsGroup(title = stringResource(Res.string.settings_group_subscription_appearance)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_config_manage),
                        subtitle = stringResource(Res.string.settings_config_manage_subtitle),
                        iconRes = Res.drawable.ic_settings_api,
                        iconContainerColor = blue.container,
                        iconTint = blue.tint,
                        onClick = actions.openConfigManage,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_theme),
                        subtitle = stringResource(Res.string.settings_theme_subtitle),
                        iconRes = Res.drawable.ic_settings_theme,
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
                        iconRes = Res.drawable.ic_settings_play,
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
                        iconRes = Res.drawable.ic_settings_preference,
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
                            iconRes = Res.drawable.ic_config_tmdb,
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
                            iconRes = Res.drawable.ic_settings_start,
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
                            iconRes = Res.drawable.ic_pref_danmu,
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
                        iconRes = Res.drawable.ic_settings_history,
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
                        iconRes = Res.drawable.ic_delete,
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
                        iconRes = Res.drawable.ic_settings_doh,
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
                        iconRes = Res.drawable.ic_settings_about,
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
                        iconRes = Res.drawable.ic_auto_skip,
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
                        iconRes = Res.drawable.ic_settings_github,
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
                            iconRes = Res.drawable.ic_tab_log,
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
    val contentColor = scheme.onPrimaryContainer
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        insideMargin = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        colors = CardDefaults.defaultColors(
            color = scheme.primaryContainer,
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
            Spacer(Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "OneBox",
                    style = MiuixTheme.textStyles.title2,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
                Text(
                    text = stringResource(Res.string.settings_app_tagline),
                    style = MiuixTheme.textStyles.body1,
                    color = contentColor.copy(alpha = 0.75f),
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
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_app_version),
            style = MiuixTheme.textStyles.body1,
            color = contentColor.copy(alpha = 0.75f),
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = versionText,
            style = MiuixTheme.textStyles.headline2,
            fontWeight = FontWeight.Bold,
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
