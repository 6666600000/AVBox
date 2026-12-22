package com.github.avbox.osc.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.github.avbox.osc.player.state.ParamsChoice
import com.github.avbox.osc.player.state.ParamsSheetState
import com.github.avbox.osc.player.state.ParamsTab
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun PlayerParamsSheet(
    sheet: ParamsSheetState,
    decodeChoice: ParamsChoice,
    tab: ParamsTab,
    onTabSelected: (ParamsTab) -> Unit,
    osdVisible: Boolean,
    onToggleOsd: () -> Unit,
    onDismiss: () -> Unit,
) {
    // 参数弹窗恒深色：容器取深色 surfaceContainer，内容包
    // PlayerDarkTheme（bottom sheet 本体在 components 一侧）。
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.player_menu_more),
        containerColor = rememberPlayerDarkColors().surfaceContainer,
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
            if (sheet.picture != null) {
                // 官方 TabRowWithContour（深色弹窗面上的描边轨道）；
                // 官方纯文本，此处两枚图标集图标随之去掉，图标集切换
                // 本身保留（其余播放控件仍按所选图标集渲染）。
                TabRowWithContour(
                    tabs = listOf(
                        stringResource(Res.string.player_menu_params),
                        stringResource(Res.string.player_menu_picture),
                    ),
                    selectedTabIndex = if (tab == ParamsTab.Playback) 0 else 1,
                    onTabSelected = { index ->
                        onTabSelected(
                            if (index == 0) ParamsTab.Playback else ParamsTab.Picture,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor = MiuixTheme.colorScheme.surfaceContainerHighest,
                    ),
                    // 分段全改胶囊圆角（半径 = 官方高度一半）。
                    cornerRadius = TabRowDefaults.TabRowWithContourHeight / 2,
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
        // OSD 是开关态：官方 Switch 行（同弹幕/跳过设置），
        // 不再用选中态按钮冒充开关。整行可点切换，开关自带
        // Role.Switch 语义；onToggleOsd 仍是唯一写点。
        Row(
            Modifier
                .fillMaxWidth()
                // 整行 Role.Switch（同官方 SwitchPreference 行），
                // 不走 playerPressEffect 的合并语义，以免吞掉
                // Switch 自身的开关语义。
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Switch,
                    onClick = onToggleOsd,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Info),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier.size(playerDim(PlayerDims.VS_24)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_10)))
            Text(
                text = stringResource(Res.string.player_info),
                color = MiuixTheme.colorScheme.onSurface,
                style = playerTextStyle(PlayerDims.TS_22),
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = osdVisible,
                onCheckedChange = { onToggleOsd() },
            )
        }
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
            SheetButton(
                text = option,
                selected = index == choice.selected,
                onClick = { choice.onSelect(index) },
                contentPadding = playerDim(PlayerDims.VS_20),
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
                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier.size(playerDim(PlayerDims.VS_24)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_10)))
        }
        Text(
            text = stringResource(labelRes),
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            style = playerTextStyle(PlayerDims.TS_22),
            modifier = Modifier.weight(1f),
        )
        valueText?.let {
            Text(
                text = it,
                color = MiuixTheme.colorScheme.onSurface,
                style = playerTextStyle(PlayerDims.TS_22),
            )
        }
    }
    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
}

@Composable
fun ParamsGroupDivider() {
    Spacer(Modifier.height(playerDim(PlayerDims.VS_15)))
    HorizontalDivider(
        color = MiuixTheme.colorScheme.dividerLine,
    )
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
    val sliderSteps = (choice.options.size - 2).coerceAtLeast(0)
    Slider(
        value = index,
        onValueChange = { index = it },
        valueRange = 0f..(choice.options.size - 1).toFloat(),
        steps = sliderSteps,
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
            iconSymbol = MiuixIcons.Symbol.Delete,
            onClick = sheet.onResetTime,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun timeMarkText(time: String, labelRes: StringResource, setRes: StringResource): String =
    if (time.isEmpty()) stringResource(setRes) else "${stringResource(labelRes)} $time"
