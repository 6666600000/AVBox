package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.ProgressIndicatorDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme

enum class TraktConnectError { None, Failed, Expired, Denied }

/** Trakt 设置页状态（ViewModel 暴露，Composable 只渲染）。 */
@Immutable
data class TraktSettingsUiState(
    val configured: Boolean = false,
    val connected: Boolean = false,
    val username: String = "",
    val lastSyncText: String = "",
    val syncWatchlist: Boolean = true,
    val showSchedule: Boolean = true,
    val markWatched: Boolean = false,
    val removeOnUnfollow: Boolean = true,
    // 设备码授权进行中：userCode 非空时抽屉大字展示，后台轮询。
    val userCode: String = "",
    val verificationUrl: String = "",
    val remainingSeconds: Long = 0L,
    val connecting: Boolean = false,
    val syncing: Boolean = false,
    // 最近一次全量同步结果（-1 = 尚未同步过，不展示）。
    val syncMatched: Int = -1,
    val syncUnmatched: Int = -1,
    val error: TraktConnectError = TraktConnectError.None,
)

@Immutable
data class TraktSettingsActions(
    val connect: () -> Unit,
    val cancelConnect: () -> Unit,
    val openVerificationUrl: () -> Unit,
    val disconnect: () -> Unit,
    val syncNow: () -> Unit,
    val setSyncWatchlist: (Boolean) -> Unit,
    val setShowSchedule: (Boolean) -> Unit,
    val setMarkWatched: (Boolean) -> Unit,
    val setRemoveOnUnfollow: (Boolean) -> Unit,
)

@Composable
fun TraktSettingsScreen(
    state: TraktSettingsUiState,
    actions: TraktSettingsActions,
    onNavigateBack: () -> Unit,
) {
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_trakt_title),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(
                Md3Icons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = onNavigateBack,
            )
        },
    ) { topPad, _ ->
        TraktSettingsContent(
            state = state,
            actions = actions,
            modifier = Modifier.padding(top = topPad),
        )
    }
}

@Composable
private fun TraktSettingsContent(
    state: TraktSettingsUiState,
    actions: TraktSettingsActions,
    modifier: Modifier = Modifier,
) {
    val listState = rememberScrollState()
    var disconnectConfirmOpen by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .settingsPageScroll(listState, PaddingValues(top = 16.dp, bottom = 16.dp))
            .padding(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SettingsGroup(title = null) {
            SettingsCard(SettingsCardPosition.FIRST) {
                SettingsRow(
                    title = stringResource(
                        if (state.connected) Res.string.trakt_connected else Res.string.trakt_not_connected,
                    ),
                    subtitle = when {
                        state.connected && state.username.isNotEmpty() && state.lastSyncText.isNotEmpty() ->
                            stringResource(Res.string.trakt_connected_subtitle, state.username, state.lastSyncText)
                        state.connected && state.username.isNotEmpty() -> state.username
                        else -> stringResource(Res.string.trakt_not_connected_subtitle)
                    },
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 状态槽预留高（设置27条㉑）：说明/同步结果/
                    // 错误共用一槽、错误替换说明，状态变化不顶
                    // 按钮布局。未连说明约 3 行预留 60，已连结果
                    // 约 2 行预留 40；已连未同步以副标题占槽。
                    val statusIsError = state.error != TraktConnectError.None
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (state.connected) 40.dp else 60.dp),
                    ) {
                        Text(
                            text = when {
                                statusIsError -> stringResource(
                                    when (state.error) {
                                        TraktConnectError.Expired -> Res.string.trakt_error_expired
                                        TraktConnectError.Denied -> Res.string.trakt_error_denied
                                        else -> Res.string.trakt_error_failed
                                    },
                                )
                                !state.connected -> stringResource(
                                    if (state.configured) {
                                        Res.string.trakt_onekey_hint
                                    } else {
                                        Res.string.trakt_not_configured
                                    },
                                )
                                state.syncMatched >= 0 -> stringResource(
                                    Res.string.trakt_sync_result,
                                    state.syncMatched,
                                    state.syncUnmatched,
                                )
                                else -> stringResource(Res.string.settings_trakt_subtitle)
                            },
                            style = Md3Theme.textStyles.bodyMedium,
                            color = if (statusIsError) {
                                Md3Theme.colorScheme.error
                            } else {
                                Md3Theme.colorScheme.onSurfaceContainerVariant
                            },
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (state.connected) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TraktPrimaryButton(
                                text = stringResource(
                                    if (state.syncing) Res.string.trakt_syncing else Res.string.trakt_sync_now,
                                ),
                                onClick = actions.syncNow,
                                loading = state.syncing,
                                enabled = !state.syncing,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                // 断开先确认（设置27条㉑），不直断。
                                onClick = { disconnectConfirmOpen = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(),
                            ) {
                                Text(stringResource(Res.string.trakt_disconnect))
                            }
                        }
                    } else {
                        TraktPrimaryButton(
                            text = stringResource(
                                if (state.connecting) Res.string.trakt_connecting else Res.string.trakt_connect,
                            ),
                            onClick = actions.connect,
                            loading = state.connecting,
                            enabled = state.configured && !state.connecting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        // 未连接不展示整组灰开关占屏（设置27条⑤）：同步组
        // 仅已连接时出现，未连只留状态卡 + 下方说明。
        if (state.connected) {
        SettingsGroup(title = stringResource(Res.string.trakt_group_sync)) {
            SettingsCard(SettingsCardPosition.FIRST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.trakt_sync_watchlist),
                    subtitle = stringResource(Res.string.trakt_sync_watchlist_subtitle),
                    checked = state.syncWatchlist,
                    onCheckedChange = actions.setSyncWatchlist,
                    enabled = state.connected,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.trakt_show_schedule),
                    subtitle = stringResource(Res.string.trakt_show_schedule_subtitle),
                    checked = state.showSchedule,
                    onCheckedChange = actions.setShowSchedule,
                    enabled = state.connected,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.trakt_mark_watched),
                    subtitle = stringResource(Res.string.trakt_mark_watched_subtitle),
                    checked = state.markWatched,
                    onCheckedChange = actions.setMarkWatched,
                    enabled = state.connected,
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.trakt_remove_on_unfollow),
                    subtitle = stringResource(Res.string.trakt_remove_on_unfollow_subtitle),
                    checked = state.removeOnUnfollow,
                    onCheckedChange = actions.setRemoveOnUnfollow,
                    enabled = state.connected,
                )
            }
        }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.trakt_schedule_note),
            style = Md3Theme.textStyles.bodyMedium,
            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        if (state.connecting || state.userCode.isNotEmpty()) {
            TraktDeviceCodeSheet(state = state, actions = actions)
        }
        if (disconnectConfirmOpen) {
            AVBoxAlertDialog(
                title = stringResource(Res.string.trakt_disconnect),
                // 无现成断开说明文案（不改 strings），不硬凑摘要。
                confirmText = stringResource(Res.string.trakt_disconnect),
                confirmDestructive = true,
                onConfirm = {
                    disconnectConfirmOpen = false
                    actions.disconnect()
                },
                dismissText = stringResource(Res.string.common_cancel),
                onDismiss = { disconnectConfirmOpen = false },
                onDismissRequest = { disconnectConfirmOpen = false },
            )
        }
    }
}

/**
 * Trakt 主钮（设置27条㉑）：运行中保持 primary 不变灰 +
 * 18dp spinner；未配置禁用仍走正常禁用灰。
 */
@Composable
private fun TraktPrimaryButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = Md3Theme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = if (loading) {
            ButtonDefaults.buttonColors(
                color = scheme.primary,
                disabledColor = scheme.primary,
                contentColor = scheme.onPrimary,
                disabledContentColor = scheme.onPrimary,
            )
        } else {
            ButtonDefaults.buttonColorsPrimary()
        },
    ) {
        if (loading) {
            com.github.avbox.osc.ui.md3.LoadingIndicator(
                modifier = Modifier.size(18.dp),
                color = scheme.onPrimary,
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = Md3Theme.textStyles.labelLarge)
    }
}

/** 设备码连接抽屉：大字 userCode + 打开授权页，后台轮询自动连上。 */
@Composable
private fun TraktDeviceCodeSheet(
    state: TraktSettingsUiState,
    actions: TraktSettingsActions,
) {
    AVBoxBottomSheet(
        onDismissRequest = actions.cancelConnect,
        title = stringResource(Res.string.settings_trakt_title),
    ) {
        SettingsGroup(
            title = null,
            modifier = Modifier.padding(bottom = 16.dp),
            cardHorizontalPadding = 0.dp,
        ) {
            SettingsCard(SettingsCardPosition.SINGLE) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(Res.string.trakt_device_authorize_title),
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (state.userCode.isEmpty()) {
                        com.github.avbox.osc.ui.md3.LoadingIndicator(contained = true)
                    } else {
                        Text(
                            text = state.userCode.chunked(4).joinToString(" "),
                            // 设备码：等宽 + 字距（全规范批 5 G21）。
                            style = Md3Theme.textStyles.headlineLarge.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                letterSpacing = 4.sp,
                            ),
                            color = Md3Theme.colorScheme.onSurfaceContainer,
                            textAlign = TextAlign.Center,
                        )
                        val minutes = state.remainingSeconds / 60L
                        val seconds = state.remainingSeconds % 60L
                        Text(
                            text = stringResource(
                                Res.string.trakt_device_waiting_remaining,
                                "$minutes:${seconds.toString().padStart(2, '0')}",
                            ),
                            style = Md3Theme.textStyles.bodyMedium,
                            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = actions.cancelConnect,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(),
                        ) {
                            Text(stringResource(Res.string.common_cancel))
                        }
                        Button(
                            onClick = actions.openVerificationUrl,
                            enabled = state.verificationUrl.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text(stringResource(Res.string.trakt_open_authorization))
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(Res.string.trakt_device_hint),
            style = Md3Theme.textStyles.bodyMedium,
            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }
}
