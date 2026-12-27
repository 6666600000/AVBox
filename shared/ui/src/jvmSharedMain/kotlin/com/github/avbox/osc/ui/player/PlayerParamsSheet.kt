package com.github.avbox.osc.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import com.github.avbox.osc.ui.md3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
import com.github.avbox.osc.ui.md3.HorizontalDivider
import com.github.avbox.osc.ui.md3.TabRowDefaults
import com.github.avbox.osc.ui.md3.TabRowWithContour
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3host.Md3Motion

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
    // 参数弹窗恒深色：容器取深色 surfaceContainer，恒深色
    // 经 themeWrapper 双包（注册位求值容器/材质，渲染
    // lambda 内再包标题/内容，见 BottomSheet SheetThemed）。
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.player_menu_more),
        containerColor = rememberPlayerDarkColors().surfaceContainer,
        // S2：标题/材质/内容同恒深色求值（双包），浅色下白字。
        themeWrapper = { content -> PlayerDarkTheme(content) },
        // S4：横屏大面板靠屏幕右侧，竖屏保持底抽屉。
        rightInLandscape = true,
            ) {
        Column(
            Modifier
                .fillMaxWidth()
                // M4：删自带 VS_30 横距，宿主 insideMargin 已承担。
                .padding(bottom = playerDim(PlayerDims.VS_30)),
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
                    cornerRadius = 17.5.dp,
                    // 胶囊分段同记录/配置口径：cornerRadius 17.5 + 轨道 Highest
                    // （恒深色下轨道 #3A3A3C、选中 surfaceContainer）。
                )
                Spacer(Modifier.height(playerDim(PlayerDims.VS_30)))
            }
            // tab 内容 shared-axis X 切换（动画批 A）：30dp
            // 定值滑移 spatial 入 default 出 fast、alpha
            // effects 同档；方向按 tab 序（播放→画面为前向）。
            val tabSlidePx = with(LocalDensity.current) { 30.dp.roundToPx() }
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val direction = if (targetState == ParamsTab.Picture) 1 else -1
                    (slideInHorizontally(
                        animationSpec = Md3Motion.defaultSpatial(),
                        initialOffsetX = { direction * tabSlidePx },
                    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()))
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = Md3Motion.fastSpatial(),
                                targetOffsetX = { -direction * tabSlidePx },
                            ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
                        )
                },
                label = "playerParamsTab",
            ) { currentTab ->
                when (currentTab) {
                    ParamsTab.Playback -> PlaybackParams(
                        sheet, decodeChoice, osdVisible, onToggleOsd, onDismiss,
                    )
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
        // M1：OSD 开关行换官方 SwitchPreference（整行
        // Role.Switch、官方默认色）；前置 Info 图标保留，
        // onToggleOsd 仍是唯一写点。
        SheetSwitchRow(
            title = stringResource(Res.string.player_info),
            checked = osdVisible,
            onCheckedChange = { onToggleOsd() },
            startAction = {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Info),
                    contentDescription = null,
                    tint = Md3Theme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(24.dp),
                )
            },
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
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        choice.options.forEachIndexed { index, option ->
            SheetButton(
                text = option,
                selected = index == choice.selected,
                onClick = { choice.onSelect(index) },
                contentPadding = 12.dp,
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
                tint = Md3Theme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier.size(playerDim(PlayerDims.VS_24)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_10)))
        }
        Text(
            text = stringResource(labelRes),
            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
            style = playerTextStyle(PlayerDims.TS_22),
            modifier = Modifier.weight(1f),
        )
        valueText?.let {
            Text(
                text = it,
                color = Md3Theme.colorScheme.onSurface,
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
        color = Md3Theme.colorScheme.dividerLine,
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
    val sliderSteps = (choice.options.size - 2).coerceAtLeast(0)
    // M5：倍速滑杆换官方 SliderPreference（标题+数值同行、
    // 滑杆在 bottomAction），删自拼组头+Slider。
    SheetSliderRow(
        title = stringResource(labelRes),
        value = index,
        valueText = choice.options[stop],
        valueRange = 0f..(choice.options.size - 1).toFloat(),
        steps = sliderSteps,
        onValueChange = { index = it },
        onValueChangeFinished = { choice.onSelect(index.roundToInt().coerceIn(choice.options.indices)) },
        startAction = iconRes?.let { res ->
            {
                Icon(
                    painter = painterResource(res),
                    contentDescription = null,
                    tint = Md3Theme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(24.dp),
                )
            }
        },
    )
}

@Composable
private fun ParamsTimeGroup(sheet: ParamsSheetState) {
    ParamsGroupHeader(Res.string.player_params_time, LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTime))
    val startActive = sheet.timeStartText.isNotEmpty()
    val endActive = sheet.timeEndText.isNotEmpty()
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SheetButton(
            text = timeMarkText(sheet.timeStartText, Res.string.player_time_start, Res.string.player_params_set_start),
            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTimeStart),
            selected = startActive,
            onClick = sheet.onSetTimeStart,
            modifier = Modifier.weight(1f),
            // 三钮均分窄钮：横内距 6dp（紧凑档登记见 SheetButton）。
            contentPadding = 8.dp,
        )
        SheetButton(
            text = timeMarkText(sheet.timeEndText, Res.string.player_time_end, Res.string.player_params_set_end),
            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.ParamsTimeEnd),
            selected = endActive,
            onClick = sheet.onSetTimeEnd,
            modifier = Modifier.weight(1f),
            contentPadding = 8.dp,
        )
        SheetActionButton(
            text = stringResource(Res.string.common_clear),
            iconSymbol = Md3Icons.Symbol.Delete,
            onClick = sheet.onResetTime,
            modifier = Modifier.weight(1f),
            contentPadding = 8.dp,
        )
    }
}

@Composable
private fun timeMarkText(time: String, labelRes: StringResource, setRes: StringResource): String =
    if (time.isEmpty()) stringResource(setRes) else "${stringResource(labelRes)} $time"
