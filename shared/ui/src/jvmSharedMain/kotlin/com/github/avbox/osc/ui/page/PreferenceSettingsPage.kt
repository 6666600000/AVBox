package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.github.avbox.osc.ui.DetailPlayEntryMode
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.settings.DanmuSettingsActions
import com.github.avbox.osc.ui.settings.DanmuSettingsUi
import com.github.avbox.osc.ui.settings.PlaybackSettingsActions
import com.github.avbox.osc.ui.settings.PlaybackSettingsUi
import com.github.avbox.osc.ui.settings.SearchSettingsUi
import com.github.avbox.osc.ui.settings.UiSettingsActions
import com.github.avbox.osc.ui.settings.UiSettingsUi
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.SliderDefaults
import com.github.avbox.osc.ui.md3.SliderPreference
import com.github.avbox.osc.ui.md3.Text

@Composable
fun PreferenceSettingsScreen(
    ui: UiSettingsUi,
    uiActions: UiSettingsActions,
    search: SearchSettingsUi,
    danmu: DanmuSettingsUi,
    danmuActions: DanmuSettingsActions,
    playback: PlaybackSettingsUi,
    playbackActions: PlaybackSettingsActions,
    onSearchThreadsChange: (Int) -> Unit,
    onHistoryMergeChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    languageRow: @Composable () -> Unit = {},
) {
    val playbackConfig = playback
    val danmuConfig = danmu
    var sliderSpeed by remember(ui.longPressSpeed) { mutableStateOf(ui.longPressSpeed) }
    var sliderBuffer by remember(playbackConfig.bufferTimes) { mutableStateOf(playbackConfig.bufferTimes) }
    var sliderThreads by remember(search.searchThreads) { mutableStateOf(search.searchThreads) }
    val detailPlayAvailable = platformSmallestWidthDp() < 600 && !screenOrientationLandscape()

    val listState = rememberScrollState()
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_preference_title),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        // 轨道顶与内容垫高同取展开高（非实时 topPad）。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 16.dp),
                )
                .padding(bottom = 16.dp),
        ) {
            Spacer(Modifier.height(expandedTopPad + 12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_language_layout)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    languageRow()
                }
                SettingsCard(
                    if (detailPlayAvailable) SettingsCardPosition.MIDDLE else SettingsCardPosition.LAST,
                ) {
                    CollectColumnsRow(
                        columns = ui.collectColumns,
                        onSelect = uiActions.setCollectColumns,
                    )
                }
                if (detailPlayAvailable) {
                    SettingsCard(SettingsCardPosition.LAST) {
                        val inlineSelected = ui.detailPlayEntryMode == DetailPlayEntryMode.Inline
                        SettingsOptionMenuRow(
                            title = stringResource(Res.string.settings_detail_play),
                            valueText = stringResource(
                                if (inlineSelected) {
                                    Res.string.settings_detail_play_inline
                                } else {
                                    Res.string.settings_detail_play_fullscreen
                                },
                            ),
                            options = listOf(
                                stringResource(Res.string.settings_detail_play_fullscreen),
                                stringResource(Res.string.settings_detail_play_inline),
                            ),
                            selectedIndex = if (inlineSelected) 1 else 0,
                            onSelect = { index ->
                                uiActions.setDetailPlayEntryMode(
                                    if (index == 1) DetailPlayEntryMode.Inline else DetailPlayEntryMode.Fullscreen,
                                )
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_privacy)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    val iconOptions = listOf(
                        stringResource(Res.string.settings_player_icon_default),
                        "Lucide",
                        "Tabler",
                        "Phosphor",
                        "Remix",
                        "MingCute",
                        "Hugeicons",
                        stringResource(Res.string.settings_player_icon_text),
                    )
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_player_icon_set),
                        valueText = iconOptions.getOrElse(ui.playerIconSetCode) { iconOptions[0] },
                        options = iconOptions,
                        selectedIndex = ui.playerIconSetCode.coerceIn(0, iconOptions.lastIndex),
                        onSelect = uiActions.setPlayerIconSetCode,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_history_merge),
                        checked = search.historyMerge,
                        onCheckedChange = onHistoryMergeChange,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_incognito),
                        checked = ui.incognito,
                        onCheckedChange = uiActions.setIncognito,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_hide_status_bar),
                        subtitle = stringResource(Res.string.settings_hide_status_bar_subtitle),
                        checked = ui.hideStatusBar,
                        onCheckedChange = uiActions.setHideStatusBar,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_gesture_disable),
                        subtitle = stringResource(Res.string.settings_gesture_disable_subtitle),
                        checked = ui.gestureControlDisabled,
                        onCheckedChange = uiActions.setGestureControlDisabled,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_nav_animation_disable),
                        checked = ui.navAnimationDisabled,
                        onCheckedChange = uiActions.setNavAnimationDisabled,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_navbar)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.common_live),
                        checked = !ui.navLiveHidden,
                        onCheckedChange = { uiActions.setNavLiveHidden(!it) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.tab_records),
                        checked = !ui.navRecordsHidden,
                        onCheckedChange = { uiActions.setNavRecordsHidden(!it) },
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.tab_following),
                        checked = !ui.navFollowingHidden,
                        onCheckedChange = { uiActions.setNavFollowingHidden(!it) },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_play_search)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_auto_switch_line),
                        checked = playbackConfig.autoSwitchLine,
                        onCheckedChange = playbackActions.setAutoSwitchLine,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    PreferenceSliderRow(
                        title = stringResource(Res.string.settings_long_press_speed),
                        value = sliderSpeed.toFloat(),
                        valueText = "${sliderSpeed}x",
                        minText = "2x",
                        maxText = "10x",
                        valueRange = 2f..10f,
                        steps = 7,
                        onValueChange = { sliderSpeed = (it - 2).roundToInt() + 2 },
                        onValueChangeFinished = {
                            if (sliderSpeed != ui.longPressSpeed) {
                                uiActions.setLongPressSpeed(sliderSpeed)
                            }
                        },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    PreferenceSliderRow(
                        title = stringResource(Res.string.settings_buffer_time),
                        value = sliderBuffer.toFloat(),
                        valueText = "${sliderBuffer}x",
                        minText = "1x",
                        maxText = "10x",
                        valueRange = 1f..10f,
                        steps = 8,
                        onValueChange = { sliderBuffer = (it - 1).roundToInt() + 1 },
                        onValueChangeFinished = {
                            if (sliderBuffer != playbackConfig.bufferTimes) {
                                playbackActions.setBufferTimes(sliderBuffer)
                            }
                        },
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    PreferenceSliderRow(
                        title = stringResource(Res.string.settings_search_threads),
                        value = sliderThreads.toFloat(),
                        valueText = "$sliderThreads",
                        minText = "16",
                        maxText = "64",
                        valueRange = 16f..64f,
                        steps = 2,
                        onValueChange = { sliderThreads = ((it - 16) / 16).roundToInt() * 16 + 16 },
                        last = true,
                        onValueChangeFinished = {
                            if (sliderThreads != search.searchThreads) {
                                onSearchThreadsChange(sliderThreads)
                            }
                        },
                    )
                }
            }

        }
    }

}

@Composable
private fun CollectColumnsRow(columns: Int, onSelect: (Int) -> Unit) {
    val options = listOf(
        stringResource(Res.string.settings_collect_columns_three),
        stringResource(Res.string.settings_collect_columns_two),
    )
    val selectedIndex = if (columns == 3) 0 else 1
    SettingsOptionMenuRow(
        title = stringResource(Res.string.settings_collect_columns),
        valueText = options[selectedIndex],
        options = options,
        selectedIndex = selectedIndex,
        onSelect = { idx -> onSelect(if (idx == 0) 3 else 2) },
    )
}

/**
 * 滑杆行（⑬）：本页滑杆无依赖开关、恒启用；仍直用库组件
 * SliderPreference 以便值区 tnum + 轨下 min/max 端点标签
 * 与其他设置页统一（SettingsSliderRow 无此槽位）。触觉/内距
 * 与封装一致。理想归宿是 SettingsGroup.kt 封装补
 * enabled/端点/tnum 后本页回切（见汇报）。
 */
@Composable
private fun PreferenceSliderRow(
    title: String,
    value: Float,
    valueText: String,
    minText: String,
    maxText: String,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    last: Boolean = false,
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
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                )
            },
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
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = if (last) 16.dp else 12.dp,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PreferenceSliderEndpointText(minText)
            PreferenceSliderEndpointText(maxText)
        }
    }
}

@Composable
private fun PreferenceSliderEndpointText(text: String) {
    Text(
        text = text,
        style = Md3Theme.textStyles.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
    )
}
