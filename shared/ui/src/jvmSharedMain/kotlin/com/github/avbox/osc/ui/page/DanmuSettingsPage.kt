package com.github.avbox.osc.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.md3.ArrowPreference
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.SliderDefaults
import com.github.avbox.osc.ui.md3.SliderPreference
import com.github.avbox.osc.ui.md3.SwitchPreference
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.settings.DanmuSettingsActions
import com.github.avbox.osc.ui.settings.DanmuSettingsUi
import com.github.avbox.osc.ui.settings.LogVarUiState
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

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
    // ⑤ 依赖置灰：弹幕总开关关时下游（接口/本地服务/参数）
    // 全部 disabled，只留总开关可操作。
    val downstreamEnabled = danmu.open
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_danmu_title),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        val listState = rememberScrollState()
        // 轨道顶与内容垫高同取展开高（非实时 topPad）。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 16.dp),
                )
                .padding(top = expandedTopPad, bottom = 16.dp),
        ) {
            // ⑪ 分组标题专用文案：首组不再复读页标题「弹幕
            // 设置」，用现有 player_menu_danmu「弹幕」；二组
            // LogVar 服务已专用；三组「参数」无专用现有
            // string（待新增 settings_danmu_group_display
            // 「显示参数」，见汇报）。
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.player_menu_danmu)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_danmu_switch),
                        checked = danmu.open,
                        onCheckedChange = actions.setOpen,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    // ⑫ 行尾状态徽章（色点 + 文案）：SettingsRow
                    // 的 valueText 只有纯文本槽，故直用库组件
                    // ArrowPreference 的 endActions 挂徽章，
                    // 版式/箭头/禁用置灰与 SettingsRow 一致。
                    ArrowPreference(
                        title = stringResource(Res.string.settings_danmu_api),
                        summary = if (danmu.localEnabled) {
                            danmu.localEndpoint
                        } else {
                            stringResource(Res.string.settings_danmu_api_subtitle)
                        },
                        endActions = {
                            StatusBadge(
                                text = stringResource(
                                    if (danmu.api.isEmpty()) {
                                        Res.string.common_not_set
                                    } else {
                                        Res.string.common_set
                                    },
                                ),
                                color = if (danmu.api.isEmpty()) {
                                    Md3Theme.colorScheme.onSurfaceVariantSummary
                                } else {
                                    danmuStatusGreen()
                                },
                                enabled = downstreamEnabled,
                            )
                        },
                        onClick = { apiDialog = true },
                        enabled = downstreamEnabled,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.settings_danmu_subtitle)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    // ⑫ 本地服务状态徽章：运行中绿点、启动中
                    // primary、未启动灰、启动失败 error 色。
                    // SettingsSwitchRow 无徽章槽，直用库组件
                    // SwitchPreference（版式与封装一致）。
                    SwitchPreference(
                        checked = danmu.localEnabled,
                        onCheckedChange = actions.setLocalEnabled,
                        title = stringResource(Res.string.settings_danmu_local),
                        summary = stringResource(
                            Res.string.settings_danmu_local_detail,
                            danmu.localVersion,
                            danmu.localEndpoint,
                        ),
                        endActions = {
                            StatusBadge(
                                text = stringResource(
                                    when (danmu.localState) {
                                        LogVarUiState.STOPPED -> Res.string.settings_danmu_local_stopped
                                        LogVarUiState.STARTING -> Res.string.settings_danmu_local_starting
                                        LogVarUiState.RUNNING -> Res.string.settings_danmu_local_running
                                        LogVarUiState.FAILED -> Res.string.settings_danmu_local_failed
                                    },
                                ),
                                color = when (danmu.localState) {
                                    LogVarUiState.STOPPED -> Md3Theme.colorScheme.onSurfaceVariantSummary
                                    LogVarUiState.STARTING -> Md3Theme.colorScheme.primary
                                    LogVarUiState.RUNNING -> danmuStatusGreen()
                                    LogVarUiState.FAILED -> Md3Theme.colorScheme.error
                                },
                                enabled = downstreamEnabled,
                            )
                        },
                        enabled = downstreamEnabled,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    ArrowPreference(
                        title = stringResource(Res.string.settings_danmu_local_admin),
                        summary = stringResource(Res.string.settings_danmu_local_admin_subtitle),
                        onClick = actions.openLocalAdmin,
                        enabled = downstreamEnabled,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SettingsGroup(title = stringResource(Res.string.settings_danmu_group_display)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    DanmuSliderRow(
                        title = stringResource(Res.string.settings_danmu_max_line),
                        value = maxLine.toFloat(),
                        valueText = stringResource(Res.string.danmu_lines_value, maxLine),
                        minText = stringResource(Res.string.danmu_lines_value, 1),
                        maxText = stringResource(Res.string.danmu_lines_value, 15),
                        valueRange = 1f..15f,
                        steps = 13,
                        enabled = downstreamEnabled,
                        onValueChange = { maxLine = it.roundToInt() },
                        onValueChangeFinished = { actions.setMaxLine(maxLine) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    DanmuSliderRow(
                        title = stringResource(Res.string.settings_danmu_speed),
                        value = speed,
                        valueText = String.format(java.util.Locale.US, "%.1fx", speed),
                        minText = "0.5x",
                        maxText = "3.0x",
                        valueRange = 0.5f..3f,
                        steps = 24,
                        enabled = downstreamEnabled,
                        onValueChange = { speed = it },
                        onValueChangeFinished = { actions.setSpeed(speed) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    DanmuSliderRow(
                        title = stringResource(Res.string.settings_danmu_alpha),
                        value = alpha,
                        valueText = "${(alpha * 100).roundToInt()}%",
                        minText = "10%",
                        maxText = "100%",
                        valueRange = 0.1f..1f,
                        steps = 17,
                        enabled = downstreamEnabled,
                        onValueChange = { alpha = it },
                        onValueChangeFinished = { actions.setAlpha(alpha) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    DanmuSliderRow(
                        title = stringResource(Res.string.settings_danmu_size),
                        value = sizeScale,
                        valueText = String.format(java.util.Locale.US, "%.1fx", sizeScale),
                        minText = "0.6x",
                        maxText = "2.0x",
                        valueRange = 0.6f..2f,
                        steps = 13,
                        enabled = downstreamEnabled,
                        onValueChange = { sizeScale = it },
                        onValueChangeFinished = { actions.setSizeScale(sizeScale) },
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_danmu_random_color),
                        checked = danmu.randomColor,
                        onCheckedChange = actions.setRandomColor,
                        enabled = downstreamEnabled,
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

/** 弹幕状态绿：与设置图标调色板弹幕绿同值（浅/深两档）。 */
@Composable
private fun danmuStatusGreen(): Color =
    if (Md3Theme.colorScheme.surface.luminance() < 0.5f) {
        Color(0xFF4CC38A)
    } else {
        Color(0xFF2E9E6B)
    }

/**
 * 行尾状态徽章（⑫）：色点 8 + 文案，容器为状态色 12% 底
 * 胶囊；行 disabled 时整体降至 38% 与行内禁用色同档。
 */
@Composable
private fun StatusBadge(text: String, color: Color, enabled: Boolean) {
    val alpha = if (enabled) 1f else 0.38f
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(color.copy(alpha = 0.12f * alpha))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = alpha)),
        )
        Text(
            text = text,
            style = Md3Theme.textStyles.labelMedium,
            fontWeight = FontWeight.Medium,
            color = color.copy(alpha = alpha),
        )
    }
}

/**
 * 滑杆行（⑤⑬）：SettingsSliderRow 未转发 enabled 且值区无
 * tnum 槽，故直用库组件 SliderPreference——触觉/内距与封装
 * 一致，值区自绘 bodyMedium + tnum，轨下加 min/max 端点
 * 标签（labelSmall + tnum，禁用同档置灰）。
 * 理想归宿是 SettingsGroup.kt 封装补 enabled/端点/tnum 后
 * 本页回切（见汇报）。
 */
@Composable
private fun DanmuSliderRow(
    title: String,
    value: Float,
    valueText: String,
    minText: String,
    maxText: String,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column {
        SliderPreference(
            value = value,
            onValueChange = onValueChange,
            title = title,
            endActions = {
                Text(
                    text = valueText,
                    style = Md3Theme.textStyles.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (enabled) {
                        Md3Theme.colorScheme.onSurfaceVariantSummary
                    } else {
                        Md3Theme.colorScheme.disabledOnSecondaryVariant
                    },
                )
            },
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            hapticEffect = if (steps > 0) {
                SliderDefaults.SliderHapticEffect.Step
            } else {
                SliderDefaults.DefaultHapticEffect
            },
            insideMargin = PaddingValues(16.dp, 16.dp, 16.dp, 0.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SliderEndpointText(minText, enabled)
            SliderEndpointText(maxText, enabled)
        }
    }
}

@Composable
private fun SliderEndpointText(text: String, enabled: Boolean) {
    Text(
        text = text,
        style = Md3Theme.textStyles.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = if (enabled) {
            Md3Theme.colorScheme.onSurfaceVariantSummary
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
        },
    )
}
