package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.SettingsSliderRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.settings.DanmuSettingsActions
import com.github.avbox.osc.ui.settings.DanmuSettingsUi
import com.github.avbox.osc.ui.settings.LogVarUiState
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

@Composable
fun DanmuSettingsScreen(
    danmu: DanmuSettingsUi,
    actions: DanmuSettingsActions,
    onNavigateBack: () -> Unit,
) {
    var apiDialog by remember { mutableStateOf(false) }
    var maxLine by remember(danmu.maxLine) { mutableStateOf(danmu.maxLine) }
    var speed by remember(danmu.speed) { mutableStateOf(danmu.speed) }
    var alpha by remember(danmu.alpha) { mutableStateOf(danmu.alpha) }
    var sizeScale by remember(danmu.sizeScale) { mutableStateOf(danmu.sizeScale) }
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_danmu_title),
        navigationIcon = {
            TopBarActionBox(MiuixIcons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        val listState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(listState, PaddingValues(top = topPad, bottom = 12.dp))
                .padding(top = topPad, bottom = 12.dp),
        ) {
            // 组标题同其他设置页 SmallTitle 形态；文案复用现有
            // 字符串（无专用分组文案资源，见汇报未完成项）。
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.settings_danmu_title)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_danmu_switch),
                        leadingIcon = MiuixIcons.Symbol.Messages,
                        checked = danmu.open,
                        onCheckedChange = actions.setOpen,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_danmu_api),
                        subtitle = if (danmu.localEnabled) {
                            danmu.localEndpoint
                        } else {
                            stringResource(Res.string.settings_danmu_api_subtitle)
                        },
                        leadingIcon = MiuixIcons.Symbol.Link,
                        valueText = stringResource(
                            if (danmu.api.isEmpty()) Res.string.common_not_set else Res.string.common_set,
                        ),
                        onClick = { apiDialog = true },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.settings_danmu_subtitle)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_danmu_local),
                        subtitle = stringResource(
                            Res.string.settings_danmu_local_detail,
                            danmu.localVersion,
                            danmu.localEndpoint,
                        ),
                        leadingIcon = MiuixIcons.Symbol.Link,
                        checked = danmu.localEnabled,
                        onCheckedChange = actions.setLocalEnabled,
                        valueText = stringResource(
                            when (danmu.localState) {
                                LogVarUiState.STOPPED -> Res.string.settings_danmu_local_stopped
                                LogVarUiState.STARTING -> Res.string.settings_danmu_local_starting
                                LogVarUiState.RUNNING -> Res.string.settings_danmu_local_running
                                LogVarUiState.FAILED -> Res.string.settings_danmu_local_failed
                            },
                        ),
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsRow(
                        title = stringResource(Res.string.settings_danmu_local_admin),
                        subtitle = stringResource(Res.string.settings_danmu_local_admin_subtitle),
                        leadingIcon = MiuixIcons.Symbol.Link,
                        onClick = actions.openLocalAdmin,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.player_text_params)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.settings_danmu_max_line),
                        value = maxLine.toFloat(),
                        valueText = maxLine.toString(),
                        valueRange = 1f..15f,
                        steps = 13,
                        onValueChange = { maxLine = it.roundToInt() },
                        onValueChangeFinished = { actions.setMaxLine(maxLine) },
                        stackedAboveNext = true,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.settings_danmu_speed),
                        value = speed,
                        valueText = String.format(java.util.Locale.US, "%.1f", speed),
                        valueRange = 0.5f..3f,
                        steps = 24,
                        onValueChange = { speed = it },
                        onValueChangeFinished = { actions.setSpeed(speed) },
                        stackedAboveNext = true,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.settings_danmu_alpha),
                        value = alpha,
                        valueText = "${(alpha * 100).roundToInt()}%",
                        valueRange = 0.1f..1f,
                        steps = 17,
                        onValueChange = { alpha = it },
                        onValueChangeFinished = { actions.setAlpha(alpha) },
                        stackedAboveNext = true,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.settings_danmu_size),
                        value = sizeScale,
                        valueText = String.format(java.util.Locale.US, "%.1f", sizeScale),
                        valueRange = 0.6f..2f,
                        steps = 13,
                        onValueChange = { sizeScale = it },
                        onValueChangeFinished = { actions.setSizeScale(sizeScale) },
                        stackedAboveNext = true,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_danmu_random_color),
                        checked = danmu.randomColor,
                        onCheckedChange = actions.setRandomColor,
                    )
                }
            }
        }
    }
    if (apiDialog) {
        TextEditDialog(
            title = stringResource(Res.string.settings_danmu_api),
            initialText = danmu.api,
            onDismiss = { apiDialog = false },
            onConfirm = { text ->
                actions.setApi(text)
                apiDialog = false
            },
        )
    }
}
