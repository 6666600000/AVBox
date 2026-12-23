package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.SettingsTextFieldRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class TraktConnectError { None, Failed, Expired, Denied }

/** Trakt 设置页状态（ViewModel 暴露，Composable 只渲染）。 */
@Immutable
data class TraktSettingsUiState(
    val clientId: String = "",
    val clientSecret: String = "",
    val connected: Boolean = false,
    val username: String = "",
    val lastSyncText: String = "",
    val syncWatchlist: Boolean = true,
    val showSchedule: Boolean = true,
    val markWatched: Boolean = false,
    val removeOnUnfollow: Boolean = true,
    // 设备码授权进行中：userCode/verificationUrl 非空时显示授权卡。
    val userCode: String = "",
    val verificationUrl: String = "",
    val connecting: Boolean = false,
    val syncing: Boolean = false,
    val error: TraktConnectError = TraktConnectError.None,
)

@Immutable
data class TraktSettingsActions(
    val setClientId: (String) -> Unit,
    val setClientSecret: (String) -> Unit,
    val connect: () -> Unit,
    val cancelConnect: () -> Unit,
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
        navigationIcon = {
            TopBarActionBox(
                MiuixIcons.Symbol.Back,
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .settingsPageScroll(listState, PaddingValues(top = 12.dp, bottom = 12.dp))
            .padding(top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsTextFieldRow(
                    label = stringResource(Res.string.trakt_client_id),
                    value = state.clientId,
                    onValueChange = actions.setClientId,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    placeholder = stringResource(Res.string.trakt_client_id_hint),
                    clearable = true,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsTextFieldRow(
                    label = stringResource(Res.string.trakt_client_secret),
                    value = state.clientSecret,
                    onValueChange = actions.setClientSecret,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    placeholder = stringResource(Res.string.trakt_client_secret_hint),
                    masked = true,
                    clearable = true,
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.trakt_register_hint),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                    if (state.error != TraktConnectError.None) {
                        Text(
                            text = stringResource(
                                when (state.error) {
                                    TraktConnectError.Expired -> Res.string.trakt_error_expired
                                    TraktConnectError.Denied -> Res.string.trakt_error_denied
                                    else -> Res.string.trakt_error_failed
                                },
                            ),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.error,
                        )
                    }
                    if (state.userCode.isNotEmpty()) {
                        // 设备码授权卡：去 verificationUrl 输入 userCode，App 内轮询等待。
                        Text(
                            text = stringResource(Res.string.trakt_device_hint, state.verificationUrl),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = state.userCode,
                            style = MiuixTheme.textStyles.title1,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSurfaceContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CircularProgressIndicator(
                                size = 16.dp,
                                strokeWidth = 2.dp,
                                colors = ProgressIndicatorDefaults.progressIndicatorColors(),
                            )
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = stringResource(Res.string.trakt_waiting_auth),
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            )
                        }
                        Button(
                            onClick = actions.cancelConnect,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(),
                        ) {
                            Text(stringResource(Res.string.common_cancel))
                        }
                    } else if (state.connected) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = actions.syncNow,
                                enabled = !state.syncing,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColorsPrimary(),
                            ) {
                                Text(
                                    stringResource(
                                        if (state.syncing) Res.string.trakt_syncing else Res.string.trakt_sync_now,
                                    ),
                                )
                            }
                            Button(
                                onClick = actions.disconnect,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(),
                            ) {
                                Text(stringResource(Res.string.trakt_disconnect))
                            }
                        }
                    } else {
                        Button(
                            onClick = actions.connect,
                            enabled = !state.connecting &&
                                state.clientId.isNotBlank() && state.clientSecret.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text(
                                stringResource(
                                    if (state.connecting) Res.string.trakt_connecting else Res.string.trakt_connect,
                                ),
                            )
                        }
                    }
                }
            }
        }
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
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.trakt_schedule_note),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            modifier = Modifier.padding(horizontal = 28.dp),
        )
    }
}
