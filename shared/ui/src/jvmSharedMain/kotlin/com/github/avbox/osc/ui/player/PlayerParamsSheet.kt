package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.avbox.osc.player.state.ParamsChoice
import com.github.avbox.osc.player.state.ParamsSheetState
import com.github.avbox.osc.player.state.ParamsTab
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.CapsuleSegmentedButton
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.SegmentOption
import com.github.avbox.osc.ui.components.SegmentStyle
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlayerParamsSheet(
    sheet: ParamsSheetState,
    decodeChoice: ParamsChoice,
    tab: ParamsTab,
    onTabSelected: (ParamsTab) -> Unit,
    osdVisible: Boolean,
    onToggleOsd: () -> Unit,
    slideFromEnd: Boolean,
    onDismiss: () -> Unit,
) {
    // 参数面板恒深色：宿主标题色跟随全局主题，故标题改内容区自绘 titleLarge；
    // 宿主机制（右侧滑入/单槽）不变，28dp 圆角以 clip 对齐 shapes.extraLarge。
    val darkScheme = rememberPlayerDarkColorScheme()
    val extraLarge = MaterialTheme.shapes.extraLarge
    val sheetShape = if (slideFromEnd) {
        RoundedCornerShape(topStart = extraLarge.topStart, bottomStart = extraLarge.bottomStart)
    } else {
        RoundedCornerShape(topStart = extraLarge.topStart, topEnd = extraLarge.topEnd)
    }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        slideFromEnd = slideFromEnd,
        title = null,
        containerColor = darkScheme.surfaceContainer,
        modifier = Modifier.clip(sheetShape),
    ) {
        PlayerDarkTheme {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(
                    start = playerDim(PlayerDims.VS_30),
                    end = playerDim(PlayerDims.VS_30),
                    bottom = playerDim(PlayerDims.VS_30),
                ),
        ) {
            if (slideFromEnd) {
                SheetDragHandle()
            }
            Text(
                text = stringResource(Res.string.player_menu_more),
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.titleLarge, PlayerDims.TS_26),
                modifier = Modifier.padding(
                    top = if (slideFromEnd) 0.dp else playerDim(PlayerDims.VS_10),
                    bottom = playerDim(PlayerDims.VS_20),
                ),
            )
            if (sheet.picture != null) {
                CapsuleSegmentedButton(
                    options = listOf(
                        SegmentOption(
                            label = stringResource(Res.string.player_menu_params),
                            value = ParamsTab.Playback,
                            iconPainter = painterResource(LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsPlayback)),
                        ),
                        SegmentOption(
                            label = stringResource(Res.string.player_menu_picture),
                            value = ParamsTab.Picture,
                            iconPainter = painterResource(LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsPicture)),
                        ),
                    ),
                    selectedValue = tab,
                    onOptionSelected = onTabSelected,
                    modifier = Modifier.fillMaxWidth(),
                    style = SegmentStyle.Separated,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    pressMorph = true,
                )
                Spacer(Modifier.height(playerDim(PlayerDims.VS_30)))
            }
            when (tab) {
                ParamsTab.Playback -> PlaybackParams(sheet, decodeChoice, osdVisible, onToggleOsd, onDismiss)
                ParamsTab.Picture -> sheet.picture?.let { PictureParams(it) }
            }
        }
        }
    }
}

@Composable
private fun PlaybackParams(
    sheet: ParamsSheetState,
    decodeChoice: ParamsChoice,
    osdVisible: Boolean,
    onToggleOsd: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        ParamsChoiceGroup(Res.string.player_params_player, sheet.player, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsPlayer))
        ParamsGroupDivider()
        ParamsChoiceGroup(Res.string.settings_play_decode, decodeChoice, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsDecode))
        ParamsGroupDivider()
        ParamsSliderGroup(Res.string.player_params_speed, sheet.speed, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsSpeed))
        ParamsGroupDivider()
        ParamsTimeGroup(sheet)
        ParamsGroupDivider()
        ParamsChoiceGroup(Res.string.live_group_scale, sheet.scale, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsScale))
        ParamsGroupDivider()
        SheetButton(
            text = stringResource(Res.string.player_info),
            iconRes = Res.drawable.ic_settings_about,
            selected = osdVisible,
            onClick = onToggleOsd,
            modifier = Modifier.fillMaxWidth(),
        )
        sheet.onSearchDanmu?.let { onSearch ->
            Spacer(Modifier.height(playerDim(PlayerDims.VS_30)))
            val dismissThen = LocalSheetDismissThen.current
            SheetButton(
                text = stringResource(Res.string.player_menu_search_danmu),
                iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.Danmu),
                onClick = {
                    dismissThen {
                        onSearch()
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParamsChoiceGroup(
    labelRes: StringResource,
    choice: ParamsChoice,
    iconRes: DrawableResource? = null,
) {
    ParamsGroupHeader(labelRes, iconRes)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_10)),
        verticalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_10)),
    ) {
        choice.options.forEachIndexed { index, option ->
            SheetFilterChip(
                text = option,
                selected = index == choice.selected,
                onClick = { choice.onSelect(index) },
            )
        }
    }
}

@Composable
fun ParamsGroupHeader(
    labelRes: StringResource,
    iconRes: DrawableResource? = null,
    valueText: String? = null,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(playerDim(PlayerDims.VS_24)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_10)))
        }
        Text(
            text = stringResource(labelRes),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = playerTypeStyle(MaterialTheme.typography.titleSmall, PlayerDims.TS_22),
            modifier = Modifier.weight(1f),
        )
        valueText?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.titleSmall, PlayerDims.TS_22),
            )
        }
    }
    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
}

@Composable
fun ParamsGroupDivider() {
    Spacer(Modifier.height(playerDim(PlayerDims.VS_15)))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(playerDim(PlayerDims.VS_15)))
}

@Composable
private fun ParamsSliderGroup(
    labelRes: StringResource,
    choice: ParamsChoice,
    iconRes: DrawableResource? = null,
) {
    var index by remember(choice) { mutableFloatStateOf(choice.selected.toFloat()) }
    val stop = index.roundToInt().coerceIn(choice.options.indices)
    ParamsGroupHeader(labelRes, iconRes, choice.options[stop])
    val sliderSteps = choice.options.size - 2
    val sliderRange = 0f..(choice.options.size - 1).toFloat()
    val sliderState = remember(sliderSteps, sliderRange) { SliderState(index, sliderSteps, sliderRange) }
    sliderState.value = index
    Slider(
        state = sliderState,
        onValueChange = { index = it },
        onValueChangeFinished = { choice.onSelect(index.roundToInt().coerceIn(choice.options.indices)) },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ParamsTimeGroup(sheet: ParamsSheetState) {
    ParamsGroupHeader(Res.string.player_params_time, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTime))
    val startActive = sheet.timeStartText.isNotEmpty()
    val endActive = sheet.timeEndText.isNotEmpty()
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_10)),
    ) {
        SheetButton(
            text = timeMarkText(sheet.timeStartText, Res.string.player_time_start, Res.string.player_params_set_start),
            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTimeStart),
            selected = startActive,
            onClick = sheet.onSetTimeStart,
            modifier = Modifier.weight(1f),
        )
        SheetButton(
            text = timeMarkText(sheet.timeEndText, Res.string.player_time_end, Res.string.player_params_set_end),
            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTimeEnd),
            selected = endActive,
            onClick = sheet.onSetTimeEnd,
            modifier = Modifier.weight(1f),
        )
        SheetActionButton(
            text = stringResource(Res.string.common_clear),
            iconRes = Res.drawable.ic_delete,
            onClick = sheet.onResetTime,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun timeMarkText(time: String, labelRes: StringResource, setRes: StringResource): String =
    if (time.isEmpty()) stringResource(setRes) else "${stringResource(labelRes)} $time"
