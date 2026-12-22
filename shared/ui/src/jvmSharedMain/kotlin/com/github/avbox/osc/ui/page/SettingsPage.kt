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
import top.yukonga.miuix.kmp.basic.Icon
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
import org.jetbrains.compose.resources.painterResource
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
                style = MiuixTheme.textStyles.title3,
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
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Spacer(Modifier.height(topPad - 20.dp))

            AppInfoHeaderCard(versionName = ui.versionName, appIcon = ui.appIcon)

            SettingsGroup(title = null) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_config_manage),
                        subtitle = stringResource(Res.string.settings_config_manage_subtitle),
                        iconRes = Res.drawable.ic_settings_api,
                        onClick = actions.openConfigManage,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_theme),
                        subtitle = stringResource(Res.string.settings_theme_subtitle),
                        iconRes = Res.drawable.ic_settings_theme,
                        onClick = actions.openTheme,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_play),
                        subtitle = stringResource(Res.string.settings_play_subtitle),
                        iconRes = Res.drawable.ic_settings_play,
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
                        onClick = actions.openPreference,
                    )
                }
                actions.openTmdb?.let { openTmdb ->
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_tmdb_title),
                            subtitle = stringResource(Res.string.settings_tmdb_subtitle),
                            iconRes = Res.drawable.ic_config_tmdb,
                            onClick = openTmdb,
                        )
                    }
                }
            }

            SettingsGroup(title = null) {
                if (showLive) {
                    SettingsCard(SettingsCardPosition.FIRST) {
                        SettingsOptionMenuRow(
                            title = stringResource(Res.string.settings_default_page),
                            subtitle = stringResource(Res.string.settings_default_page_subtitle),
                            iconRes = Res.drawable.ic_settings_start,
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
                    SettingsCard(SettingsCardPosition.MIDDLE) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_danmu_title),
                            subtitle = stringResource(Res.string.settings_danmu_subtitle),
                            iconRes = Res.drawable.ic_pref_danmu,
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
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsOptionMenuRow(
                        title = "DOH",
                        subtitle = stringResource(Res.string.settings_doh_subtitle),
                        iconRes = Res.drawable.ic_settings_doh,
                        valueText = ui.dohOptions.getOrNull(ui.dohIndex) ?: stringResource(Res.string.common_off),
                        options = ui.dohOptions,
                        selectedIndex = ui.dohIndex,
                        onSelect = actions.setDohIndex,
                    )
                }
            }

            SettingsGroup(title = null) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_about),
                        subtitle = stringResource(Res.string.settings_about_subtitle),
                        iconRes = Res.drawable.ic_settings_about,
                        onClick = { aboutSheet = true },
                    )
                }

                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_check_update),
                        subtitle = stringResource(Res.string.settings_check_update_subtitle),
                        valueText = PlaySettingsPort.versionText(),
                        iconRes = Res.drawable.ic_auto_skip,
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
                        onClick = actions.openGithub,
                    )
                }

                if (openLogs != null) {
                    SettingsCard(SettingsCardPosition.LAST) {
                        SettingsRow(
                            title = stringResource(Res.string.settings_logs_title),
                            subtitle = stringResource(Res.string.settings_logs_subtitle),
                            iconRes = Res.drawable.ic_tab_log,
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

private val VersionPillShape = RoundedCornerShape(16.dp)

private val AppBadgeSize = 76.dp

private const val AppIconGlyphScale = 1.26f

@Composable
private fun AppInfoHeaderCard(versionName: String, appIcon: Painter?) {
    val scheme = MiuixTheme.colorScheme
    val contentColor = scheme.onPrimaryContainer
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = CardDefaults.CornerRadius,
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
                    .clip(appBadgeShape())
                    .background(scheme.surfaceContainerHigh),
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
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_play_decode),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                text = stringResource(Res.string.settings_app_version),
                style = MiuixTheme.textStyles.body1,
                color = contentColor.copy(alpha = 0.75f),
            )
            Text(
                text = versionText,
                style = MiuixTheme.textStyles.headline2,
                color = contentColor,
            )
        }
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
