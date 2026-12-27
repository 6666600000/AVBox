package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.LiveChannelGroup
import com.github.avbox.osc.player.core.PlayState
import com.github.avbox.osc.ui.md3host.OfficialMenuActionItem
import com.github.avbox.osc.ui.md3host.OfficialMenuGroup
import com.github.avbox.osc.ui.md3host.OfficialMenuPopup
import com.github.avbox.osc.ui.md3host.OfficialSelectableMenuItem
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.RowListSkeleton
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsSwitch
import com.github.avbox.osc.ui.ConnectedSegmentGroup
import com.github.avbox.osc.ui.ConnectedSegmentOption
import com.github.avbox.osc.ui.GroupRowChevron
import com.github.avbox.osc.ui.GroupRowIconContainer
import com.github.avbox.osc.ui.GroupRowPlayCircle
import com.github.avbox.osc.ui.SegmentedGroupRow
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.md3.LocalWavyAnimationEnabled
import com.github.avbox.osc.ui.md3.WavyProgressIndicator
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.shared.ui.resources.*
import java.util.ArrayList
import java.util.Date
import kotlin.math.max
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.Slider
import com.github.avbox.osc.ui.md3.Surface
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.TonalTextField
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.components.tonalBar
import com.github.avbox.osc.ui.player.PlayerDarkTheme
import com.github.avbox.osc.ui.player.rememberPlayerDarkColors
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3host.TonalIconButton

/**
 * 直播动效口径（动画批 A）：官方 MotionScheme 六档，
 * 位移 spatial、alpha/颜色 effects，入 default 出 fast。
 * 视频面本身不交叉淡化（切台快照/视频层不动），只动
 * overlay 控件与文字反馈；频道列表不 animateItem。
 */
private fun liveTextTransition(): ContentTransform =
    fadeIn(animationSpec = Md3Motion.defaultEffects())
        .togetherWith(fadeOut(animationSpec = Md3Motion.fastEffects()))

/** 全屏控件/浮层进出：自贴边方向滑入/滑出 + fade。 */
@Composable
private fun LiveChromeVisibility(
    visible: Boolean,
    fromTop: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(
            animationSpec = Md3Motion.defaultSpatial(),
            initialOffsetY = { if (fromTop) -it else it },
        ) + fadeIn(animationSpec = Md3Motion.defaultEffects()),
        exit = slideOutVertically(
            animationSpec = Md3Motion.fastSpatial(),
            targetOffsetY = { if (fromTop) -it else it },
        ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
    ) {
        content()
    }
}

@Composable
internal fun LiveScreen(state: LivePlayUiState, actions: LivePlayActions) {
    val background = if (state.frame.isFullBox) Color.Black else Md3Theme.colorScheme.surface
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
    ) {
        when (state.frame.pageState) {
            PageState.LOADING -> Column(modifier = Modifier.fillMaxSize()) {
                LiveHeader(state, actions, subtitle = stringResource(Res.string.live_loading_channels))
                RowListSkeleton(modifier = Modifier.fillMaxSize())
            }

            PageState.EMPTY -> Column(modifier = Modifier.fillMaxSize()) {
                LiveHeader(state, actions, subtitle = stringResource(Res.string.live_no_channels))
                LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.live_empty_channels),
                errorText = "",
                retryText = stringResource(Res.string.common_retry),
                emptyIcon = Md3Icons.Symbol.NoContent,
                emptyAction = {
                    Button(
                        onClick = actions.page.onRetryLoad,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(
                            text = stringResource(Res.string.common_retry),
                            style = Md3Theme.textStyles.button,
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                )
            }

            PageState.ERROR -> LoadStateBox(
                state = LoadState.Error(),
                emptyText = "",
                errorText = stringResource(Res.string.common_load_failed_network),
                retryText = stringResource(Res.string.common_retry),
                onRetry = actions.page.onRetryLoad,
                modifier = Modifier.fillMaxSize(),
            )

            PageState.READY -> LiveReadyContent(state, actions)
        }
        if (state.epg.sheetVisible) {
            EpgSheet(
                epg = state.epg,
                onDismiss = actions.epg.onDismiss,
                onRowClicked = actions.epg.onRowClicked,
            )
        }
        if (state.settings.sheetVisible) {
            SettingsSheet(
                settings = state.settings,
                onItemClick = actions.settings.onItemClick,
                onItemLongClick = actions.settings.onItemLongClick,
                onDismiss = actions.settings.onDismiss,
            )
        }
        state.passwordDialogTarget?.let {
            LivePasswordDialog(
                onConfirm = actions.page.onPasswordConfirm,
                onDismiss = actions.page.onPasswordDismiss,
            )
        }
    }
}

@Composable
private fun LivePasswordDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    AVBoxAlertDialog(
        title = stringResource(Res.string.live_password_title),
        confirmText = stringResource(Res.string.common_confirm),
        onConfirm = { onConfirm(password.trim()) },
        confirmEnabled = password.isNotBlank(),
        dismissText = stringResource(Res.string.common_cancel),
        onDismiss = onDismiss,
        onDismissRequest = onDismiss,
    ) {
        val dismissThen = LocalSheetDismissThen.current
        // 对话框输入走 TonalTextField（state 版）；掩码走
        // outputTransformation 等长圆点，真值不变。
        TonalTextField(
            state = rememberHoistedTextFieldState(password) { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Res.string.live_password_hint),
            useLabelAsPlaceholder = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            outputTransformation = OutputTransformation {
                if (length > 0) replace(0, length, "\u2022".repeat(length))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = {
                if (password.isNotBlank()) dismissThen { onConfirm(password.trim()) }
            },
        )
    }
}

@Composable
private fun LiveHeader(
    state: LivePlayUiState,
    actions: LivePlayActions,
    subtitle: String,
) {
    // WmBox 适配版：标题 28 与全站统一（headlineMedium），
    // 计数右置同行，不再 Display 大标题+副标题占高。
    // 第 22 条：计数后加 swap_horiz 换源钮（40dp），点开
    // 锚定弹窗列直播配置（复用首页配置官方分组菜单
    // 形态），点选页内切换+重载频道；不做频道搜索。
    // 加载/空态同顶栏（空态正需换源），全屏不显顶栏。
    var showConfigMenu by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.common_live),
                style = Md3Theme.textStyles.headlineMedium,
                color = Md3Theme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = subtitle,
                style = Md3Theme.textStyles.bodyMedium,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
            )
            IconButton(
                onClick = {
                    actions.page.onOpenConfigMenu()
                    showConfigMenu = true
                },
                minWidth = 40.dp,
                minHeight = 40.dp,
                cornerRadius = 20.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Replace),
                    contentDescription = stringResource(Res.string.live_switch_config),
                    tint = Md3Theme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        // 配置小弹窗锚点：贴顶栏右下（同首页配置弹窗）。
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                OfficialMenuPopup(
                    expanded = showConfigMenu,
                    onDismissRequest = { showConfigMenu = false },
                ) {
                    val configs = state.liveConfigs
                    OfficialMenuGroup(index = 0, count = 2) {
                        configs.forEachIndexed { index, item ->
                            OfficialSelectableMenuItem(
                                text = item.name,
                                summary = item.url.takeIf {
                                    it.isNotEmpty()
                                },
                                icon = Md3Icons.Symbol.Wlan
                                    .toImageVector(),
                                selected = item.selected,
                                trailingCheck = true,
                                index = index,
                                count = configs.size,
                                onClick = {
                                    showConfigMenu = false
                                    if (!item.selected) {
                                        actions.page
                                            .onSwitchLiveConfig(
                                                item.position,
                                            )
                                    }
                                },
                            )
                        }
                    }
                    OfficialMenuGroup(index = 1, count = 2) {
                        OfficialMenuActionItem(
                            text = stringResource(
                                Res.string.settings_config_manage,
                            ),
                            icon = Md3Icons.Symbol.Settings
                                .toImageVector(),
                            showArrow = true,
                            index = 0,
                            count = 1,
                            onClick = {
                                showConfigMenu = false
                                actions.page.onOpenConfigManage()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveReadyContent(state: LivePlayUiState, actions: LivePlayActions) {
    val configuration = LocalConfiguration.current
    val shortEdge = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val longEdge = maxOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val previewHeight = (shortEdge * 9f / 16f)
        .coerceAtLeast(150.dp)
        .coerceAtMost(maxOf(150.dp, longEdge / 2))
    if (state.frame.isFullBox) {
        PlayerArea(state = state, actions = actions, modifier = Modifier.fillMaxSize())
        return
    }
    val groups = state.channelList.rows.mapNotNull { if (it.channel == null) it.group else null }
    val channelCount = groups.sumOf { it.liveChannels?.size ?: 0 }
    Column(modifier = Modifier.fillMaxSize()) {
        LiveHeader(
            state,
            actions,
            subtitle = stringResource(
                Res.string.live_channel_group_count,
                channelCount,
                groups.size,
            ),
        )
        // 预览卡 extraLarge 28（屏 09），信息叠层贴底渐变
        // （直播中/回看中徽标、频道名、当前/下一节目、
        // 波浪进度），EPG/设置钮右上（存量入口）。
        // 卡高定死 previewHeight：叠层 matchParentSize 只贴卡，
        // 不参与父测量（fillMaxSize 会把无高约束的父 Box 撑满
        // Column 剩余高，渐变巨区挤走 chip/频道列表）。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(previewHeight)
                .clip(RoundedCornerShape(28.dp)),
        ) {
            PlayerArea(
                state = state,
                actions = actions,
                modifier = Modifier.fillMaxSize(),
            )
            PreviewInfoOverlay(
                state = state,
                actions = actions,
                modifier = Modifier.matchParentSize(),
            )
        }
        ChannelInfoSection(
            info = state.channelInfo,
            overlay = state.overlay,
            onEnterFullscreen = actions.player.onEnterFullscreen,
        )
        GroupChipsRow(
            channelList = state.channelList,
            groups = groups,
            totalCount = channelCount,
            onSelectGroupFilter = actions.list.onSelectGroupFilter,
        )
        ChannelWallSection(
            state = state,
            onSelectChannel = actions.list.onSelectChannel,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlayerArea(state: LivePlayUiState, actions: LivePlayActions, modifier: Modifier) {
    val videoView = actions.player.videoView()
    Box(modifier = modifier.background(Color.Black)) {
        if (videoView != null) {
            AndroidView(
                factory = { videoView },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (state.player.snapshotVisible) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                state.player.snapshotBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                LiveLoading(state.channelInfo.name, Modifier.align(Alignment.Center))
            }
        }
        if (!state.player.snapshotVisible &&
            (state.player.playState == PlayState.PREPARING || state.player.playState == PlayState.BUFFERING)
        ) {
            LiveLoading(state.channelInfo.name, Modifier.align(Alignment.Center))
        }
        // 分辨率/手势浮层 slide+fade 进出；退场期文案已清，
        // 用快照兜底避免退场中途变空。手势文案在显现期
        // 原地更新（音量百分比），不做逐值交叉淡化。
        var lastResolutionText by remember { mutableStateOf("") }
        var lastGestureHint by remember { mutableStateOf("") }
        SideEffect {
            if (state.player.resolutionText.isNotEmpty()) {
                lastResolutionText = state.player.resolutionText
            }
            state.player.gestureHintText?.let { lastGestureHint = it }
        }
        LiveChromeVisibility(
            visible = state.player.resolutionVisible &&
                state.player.resolutionText.isNotEmpty(),
            fromTop = true,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .tonalBar(999.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true),
            ) {
                Text(
                    text = state.player.resolutionText.ifEmpty { lastResolutionText },
                    color = Color.White,
                    style = Md3Theme.textStyles.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        LiveChromeVisibility(
            visible = state.player.gestureHintText != null,
            fromTop = true,
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .tonalBar(16.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true),
            ) {
                Text(
                    text = state.player.gestureHintText ?: lastGestureHint,
                    color = Color.White,
                    style = Md3Theme.textStyles.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
        LiveChromeVisibility(
            visible = state.timeshift.isBackState && state.overlay.visible,
            fromTop = false,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            TimeshiftBar(
                timeshift = state.timeshift,
                paused = state.player.playState == PlayState.PAUSED,
                onSeek = actions.player.onTimeshiftSeek,
                onTogglePlay = actions.player.onTimeshiftTogglePlay,
                modifier = Modifier,
            )
        }
        if (!state.frame.isFullBox) {
            PlayerCornerButtons(actions.player, Modifier.align(Alignment.TopEnd))
        } else {
            // 全屏控件显隐：返回钮/角钮自顶滑入滑出 + fade。
            LiveChromeVisibility(
                visible = state.overlay.visible,
                fromTop = true,
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                IconButton(
                    onClick = actions.player.onExitFullscreen,
                    minWidth = 48.dp,
                    minHeight = 48.dp,
                    cornerRadius = 24.dp,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Back),
                        contentDescription = stringResource(Res.string.live_exit_fullscreen),
                        tint = Color.White,
                    )
                }
            }
            LiveChromeVisibility(
                visible = state.overlay.visible,
                fromTop = true,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                PlayerCornerButtons(actions.player, Modifier)
            }
        }
    }
}

@Composable
private fun LiveLoading(channelName: String, modifier: Modifier) {
    // 官方 contained 形变 loader+频道名，与下拉刷新同口径。
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        LoadingIndicator(
            color = Color.White,
            contained = true,
            containerColor = Color.White.copy(alpha = 0.16f),
        )
        // 切台时频道名 fade 切换（effects 入 default 出
        // fast），加载环本身不动。
        AnimatedContent(
            targetState = channelName,
            transitionSpec = { liveTextTransition() },
            label = "liveLoadingChannelName",
        ) { name ->
            if (name.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = name,
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerCornerButtons(actions: LivePlayerActions, modifier: Modifier) {
    Row(modifier = modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PlayerCornerButton(
            icon = {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Schedule),
                    contentDescription = stringResource(Res.string.live_epg),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            },
            onClick = actions.onEpgSheetOpen,
        )
        PlayerCornerButton(
            icon = {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Settings),
                    contentDescription = stringResource(Res.string.live_settings),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            },
            onClick = actions.onSettingsSheetOpen,
        )
    }
}

@Composable
private fun PlayerCornerButton(icon: @Composable () -> Unit, onClick: () -> Unit) {
    // 小预览卡角钮 40dp、字形 20dp；视频之上 fill 走
    // 播放器深色面保白字可读（播放器 chrome 批 6 定）。
    TonalIconButton(
        onClick = onClick,
        size = 40.dp,
        fill = rememberPlayerDarkColors().surfaceContainer,
    ) { icon() }
}

@Composable
private fun TimeshiftBar(
    timeshift: LiveTimeshiftUi,
    paused: Boolean,
    onSeek: (Float) -> Unit,
    onTogglePlay: () -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onTogglePlay,
            minWidth = 48.dp,
            minHeight = 48.dp,
            cornerRadius = 24.dp,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (paused) Md3Icons.Symbol.Play else Md3Icons.Symbol.Pause,
                ),
                contentDescription = stringResource(Res.string.player_play_pause),
                tint = Color.White,
            )
        }
        val seekRange = 0f..max(timeshift.duration, 1).toFloat()
        val seekPosition = timeshift.position.toFloat().coerceIn(seekRange)
        Box(Modifier.weight(1f)) {
            PlayerDarkTheme {
                Slider(
                    value = seekPosition,
                    onValueChange = onSeek,
                    valueRange = seekRange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Text(
            text = LiveEpgParser.durationToString(timeshift.position) + " / " + LiveEpgParser.durationToString(timeshift.duration),
            color = Color.White,
            style = Md3Theme.textStyles.labelMedium,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun PreviewInfoOverlay(
    state: LivePlayUiState,
    actions: LivePlayActions,
    modifier: Modifier = Modifier,
) {
    val info = state.channelInfo
    if (info.name.isEmpty()) return
    // 叠层由调用方 matchParentSize 约束在播放卡内贴底；
    // 渐变只底 120dp 衬白字，不铺满卡高。
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.55f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "\u25CF " + stringResource(
                        if (state.timeshift.isBackState) Res.string.live_replaying else Res.string.live_on_air,
                    ),
                    style = Md3Theme.textStyles.labelMedium,
                    color = Md3Theme.colorScheme.onError,
                    modifier = Modifier
                        .background(Md3Theme.colorScheme.error, RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                // 切台频道名 fade 切换。
                AnimatedContent(
                    targetState = info.num.toString() + "  " + info.name,
                    transitionSpec = { liveTextTransition() },
                    label = "livePreviewChannelName",
                ) { channelLabel ->
                    Text(
                        text = channelLabel,
                        style = Md3Theme.textStyles.titleMediumEmphasized,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val sub = listOf(
                listOf(info.currentEpgTime, info.currentEpgTitle)
                    .filter { it.isNotEmpty() }.joinToString(" "),
                listOf(info.nextEpgTime, info.nextEpgTitle)
                    .filter { it.isNotEmpty() }.joinToString(" "),
            ).filter { it.isNotEmpty() }.joinToString(" · ")
            // 当前/下一节目 EPG 行 fade 切换，空/有之间
            // 高度随 AnimatedContent 尺寸过渡。
            AnimatedContent(
                targetState = sub,
                transitionSpec = { liveTextTransition() },
                label = "livePreviewEpg",
            ) { epgLine ->
                if (epgLine.isNotEmpty()) {
                    Column {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = epgLine,
                            style = Md3Theme.textStyles.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            // 正在播节目波浪进度（屏 09）：由当前节目时段
            // 与当前时刻推算，时段不可解析时不显（不假造）。
            epgTimeFraction(info.currentEpgTime)?.let { fraction ->
                Spacer(modifier = Modifier.height(10.dp))
                // 双 wavy 门控（减法）：预览卡 wavy 为主视觉
                // 保持相位动画，但 EPG/设置抽屉打开（非活跃
                // 前景）时静态；与宿主 pager 门控取与。
                val wavyEnabled = LocalWavyAnimationEnabled.current
                CompositionLocalProvider(
                    LocalWavyAnimationEnabled provides
                        (wavyEnabled && !state.epg.sheetVisible &&
                            !state.settings.sheetVisible),
                ) {
                    WavyProgressIndicator(
                        progress = fraction,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (state.timeshift.isBackState) {
                val playingRow = state.channelList.rows.firstOrNull { row ->
                    val channel = row.channel
                    channel != null &&
                        row.group?.groupIndex == state.channelList.playingGroupIndex &&
                        channel.channelIndex == state.channelList.playingChannelIndex
                }
                if (playingRow != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.live_back_to_live),
                        style = Md3Theme.textStyles.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .clickable {
                                actions.list.onSelectChannel(
                                    state.channelList.playingGroupIndex,
                                    playingRow.channelPos,
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

/** "HH:mm-HH:mm" 时段内当前时刻占比；不可解析返回 null。 */
private fun epgTimeFraction(range: String): Float? {
    val parts = range.split("-")
    if (parts.size != 2) return null
    fun minutes(text: String): Int? {
        val hm = text.trim().split(":")
        if (hm.size != 2) return null
        val h = hm[0].toIntOrNull() ?: return null
        val m = hm[1].toIntOrNull() ?: return null
        return h * 60 + m
    }
    val start = minutes(parts[0]) ?: return null
    var end = minutes(parts[1]) ?: return null
    if (end <= start) end += 24 * 60
    val now = java.util.Calendar.getInstance()
    var nowMin = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
        now.get(java.util.Calendar.MINUTE)
    if (nowMin < start) nowMin += 24 * 60
    if (nowMin !in start..end) return null
    return (nowMin - start).toFloat() / (end - start)
}

@Composable
private fun ChannelInfoSection(
    info: ChannelInfoUi,
    overlay: LiveOverlayUi,
    onEnterFullscreen: () -> Unit,
) {
    // 当前节目 + 线路摘要 + 全屏观看钮一行；现/下一节目
    // 已在预览卡叠层（屏 09），此处不重复 EPG 简表。
    // 时间/网速（开启时）尾行。无内容整段不占位。
    val hasProgram = info.currentEpgTitle.isNotEmpty()
    val hasOverlay = (overlay.showTimeOn && overlay.timeText.isNotEmpty()) ||
        (overlay.showNetSpeedOn && overlay.netSpeedText.isNotEmpty())
    if (!hasProgram && !hasOverlay) return
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (hasProgram) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 切台/换线路时节目名+线路摘要 fade 切换。
                AnimatedContent(
                    targetState = info.currentEpgTitle to info.sourceText,
                    transitionSpec = { liveTextTransition() },
                    label = "liveChannelInfoEpg",
                    modifier = Modifier.weight(1f),
                ) { (epgTitle, sourceText) ->
                    Column {
                        Text(
                            text = epgTitle,
                            style = Md3Theme.textStyles.bodyLargeEmphasized,
                            color = Md3Theme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (sourceText.isNotEmpty()) {
                            Text(
                                text = sourceText,
                                style = Md3Theme.textStyles.bodySmall,
                                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onEnterFullscreen,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(
                        text = stringResource(Res.string.live_fullscreen_watch),
                        style = Md3Theme.textStyles.button,
                    )
                }
            }
        }
        if (hasOverlay) {
            val parts = ArrayList<String>()
            if (overlay.showTimeOn && overlay.timeText.isNotEmpty()) parts.add(overlay.timeText)
            if (overlay.showNetSpeedOn && overlay.netSpeedText.isNotEmpty()) parts.add(overlay.netSpeedText)
            Text(
                text = parts.joinToString("  "),
                style = Md3Theme.textStyles.labelMedium,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
private fun GroupChipsRow(
    channelList: LiveChannelListUi,
    groups: List<LiveChannelGroup>,
    totalCount: Int,
    onSelectGroupFilter: (Int?) -> Unit,
) {
    if (groups.isEmpty()) return
    // 频道组连接按钮组（屏 09）：全部=展开全部未锁定组，
    // 单组=只展开该组；切组不打断播放，锁定组走密码。
    // 组多/名长时官方溢出菜单承接。
    val unlocked = groups.filter { !channelList.lockedGroups.contains(it.groupIndex) }
    val allSelected = unlocked.isNotEmpty() &&
        channelList.expandedGroups.containsAll(unlocked.map { it.groupIndex })
    val selectedGroupIndex = if (allSelected) {
        -1
    } else {
        groups.indexOfFirst { channelList.expandedGroups == setOf(it.groupIndex) }
    }
    val options = buildList {
        add(
            ConnectedSegmentOption(
                label = stringResource(Res.string.common_all) + " " + totalCount,
            ),
        )
        groups.forEach { group ->
            val locked = channelList.lockedGroups.contains(group.groupIndex)
            val count = group.liveChannels?.size ?: 0
            add(
                ConnectedSegmentOption(
                    label = (group.groupName ?: "") + " " + count +
                        if (locked) {
                            " · " + stringResource(Res.string.live_need_password)
                        } else {
                            ""
                        },
                ),
            )
        }
    }
    ConnectedSegmentGroup(
        options = options,
        selectedIndex = selectedGroupIndex + 1,
        onSelect = { index ->
            if (index == 0) {
                onSelectGroupFilter(null)
            } else {
                onSelectGroupFilter(groups[index - 1].groupIndex)
            }
        },
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
        scrollable = true,
    )
}

@Composable
private fun ChannelWallSection(
    state: LivePlayUiState,
    onSelectChannel: (Int, Int) -> Unit,
    modifier: Modifier,
) {
    val channelList = state.channelList
    val channels = channelList.rows.filter { it.channel != null }
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    if (channels.isEmpty()) {
        LoadStateBox(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.live_pick_group_hint),
            errorText = "",
            retryText = "",
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    val rowKeys = remember(channels) { channels.uniqueLazyKeys { it.key } }
    // 频道分组列表（屏 09）：live_tv 图标容器三色轮换、
    // 台号+台名、摘要（播放中显当前节目，其余显线路数
    // 或分组）；正在播整行 primaryContainer + 波浪进度 +
    // play_circle，其余 chevron。底部预留导航栏位。
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 8.dp, bottom = navBarInset + 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(
            channels,
            key = { index, _ -> rowKeys.getOrElse(index) { "__idx_$index" } },
        ) { index, row ->
            val channel = row.channel ?: return@itemsIndexed
            val group = row.group
            val selected = group != null &&
                group.groupIndex == channelList.playingGroupIndex &&
                channel.channelIndex == channelList.playingChannelIndex
            val subtitle = when {
                selected && state.channelInfo.currentEpgTitle.isNotEmpty() ->
                    listOf(
                        state.channelInfo.currentEpgTitle,
                        state.channelInfo.currentEpgTime,
                    ).filter { it.isNotEmpty() }.joinToString(" · ")
                channel.sourceNum > 1 ->
                    stringResource(Res.string.live_lines_count, channel.sourceNum)
                else -> row.group?.groupName ?: ""
            }
            SegmentedGroupRow(
                index = index,
                count = channels.size,
                headline = channel.channelNum.toString() + "  " +
                    (channel.channelName ?: ""),
                selected = selected,
                animateSelectionColor = true,
                leading = {
                    GroupRowIconContainer(
                        index = index,
                        symbol = Md3Icons.Symbol.ShortVideo,
                        contentDescription = null,
                    )
                },
                supporting = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (subtitle.isNotEmpty()) {
                            // 摘要色随选中态 effects 过渡，与行
                            // 容器色同档（入选中 default、出 fast）。
                            val subtitleColor by animateColorAsState(
                                targetValue = if (selected) {
                                    Md3Theme.colorScheme.onPrimaryContainer
                                        .copy(alpha = 0.85f)
                                } else {
                                    Md3Theme.colorScheme.onSurfaceVariantSummary
                                },
                                animationSpec = if (selected) {
                                    Md3Motion.defaultEffects<Color>()
                                } else {
                                    Md3Motion.fastEffects<Color>()
                                },
                                label = "liveChannelSubtitleColor",
                            )
                            Text(
                                text = subtitle,
                                style = Md3Theme.textStyles.bodySmall,
                                color = subtitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (selected) {
                            epgTimeFraction(state.channelInfo.currentEpgTime)
                                ?.let { fraction ->
                                    // 双 wavy 门控（减法）：选中行
                                    // wavy 与预览卡同节目进度重复，
                                    // 静态波形不跑相位，列表滚动
                                    // 不逐帧重绘；相位动画只留
                                    // 预览卡一条。
                                    CompositionLocalProvider(
                                        LocalWavyAnimationEnabled provides false,
                                    ) {
                                        WavyProgressIndicator(
                                            progress = fraction,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            if (state.timeshift.isBackState) {
                                Text(
                                    text = stringResource(Res.string.live_replaying),
                                    style = Md3Theme.textStyles.labelSmall,
                                    color = Md3Theme.colorScheme.primary,
                                )
                            }
                        }
                    }
                },
                trailing = {
                    if (selected) GroupRowPlayCircle() else GroupRowChevron()
                },
                onClick = { onSelectChannel(row.group?.groupIndex ?: 0, row.channelPos) },
            )
        }
    }
}

@Composable
private fun EpgSheet(
    epg: LiveEpgUi,
    onDismiss: () -> Unit,
    onRowClicked: (Int) -> Boolean,
) {
    val channelNameStr = epg.channelName
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.live_epg),
        // 节目单走底抽屉承接（屏 10 为整页，偏差
        // D-EPG形态）；不覆盖 containerColor，走官方画布色。
        isScrollable = false,
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val epgList = epg.epgList
        if (epgList.isEmpty()) {
            LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.live_epg_empty),
                errorText = "",
                retryText = "",
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            )
            return@AVBoxBottomSheet
        }
        val canCatchup = epg.canCatchup
        val now = Date()
        // 频道 · 日期头（屏 10）。
        val dateText = java.text.SimpleDateFormat(
            "M月d日", // i18n: keep(日期格式)
            java.util.Locale.getDefault(),
        ).format(now)
        Text(
            text = listOf(channelNameStr, dateText)
                .filter { it.isNotEmpty() }.joinToString(" · "),
            style = Md3Theme.textStyles.labelLarge,
            color = Md3Theme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(
            // fill=false：短列表按内容高收拢，长列表吃满
            // 上限滚动，不被 weight 撑到上限高。
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(
                epgList,
                key = { i, item -> i.toString() + "_" + item.start.orEmpty() },
            ) { index, item ->
                val isNow = item.startdateTime != null && item.enddateTime != null &&
                    !now.before(item.startdateTime) && !now.after(item.enddateTime)
                val finished = item.enddateTime != null && now.after(item.enddateTime)
                val clickable = item.startdateTime != null &&
                    !now.before(item.startdateTime) &&
                    (canCatchup ||
                        (item.enddateTime != null && !now.after(item.enddateTime)))
                val selected = index == epg.lookBackIndex
                // 分组列表行（屏 10）：当前行 primaryContainer
                // + 波浪进度，已播降透明，回看入口在行尾；
                // 未来节目无预约提醒功能，不自创入口。
                SegmentedGroupRow(
                    index = index,
                    count = epgList.size,
                    headline = listOf(item.start.orEmpty(), item.title.orEmpty())
                        .filter { it.isNotEmpty() }.joinToString(" "),
                    selected = isNow || selected,
                    animateSelectionColor = true,
                    dimmed = finished && !selected,
                    enabled = clickable,
                    supporting = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val support = when {
                                selected -> stringResource(Res.string.live_replaying)
                                isNow -> {
                                    val remainMin = item.enddateTime?.let {
                                        ((it.time - now.time) / 60000L).toInt()
                                    } ?: 0
                                    stringResource(
                                        Res.string.live_epg_remaining,
                                        remainMin.coerceAtLeast(0),
                                    )
                                }
                                finished -> stringResource(Res.string.live_epg_finished)
                                else -> item.end?.let { "- " + it }.orEmpty()
                            }
                            if (support.isNotEmpty()) {
                                val supportColor by animateColorAsState(
                                    targetValue = if (isNow || selected) {
                                        Md3Theme.colorScheme.onPrimaryContainer
                                            .copy(alpha = 0.85f)
                                    } else {
                                        Md3Theme.colorScheme.onSurfaceVariantSummary
                                    },
                                    animationSpec = if (isNow || selected) {
                                        Md3Motion.defaultEffects<Color>()
                                    } else {
                                        Md3Motion.fastEffects<Color>()
                                    },
                                    label = "liveEpgSupportColor",
                                )
                                Text(
                                    text = support,
                                    style = Md3Theme.textStyles.bodySmall,
                                    color = supportColor,
                                    maxLines = 1,
                                )
                            }
                            val startTime = item.startdateTime
                            val endTime = item.enddateTime
                            if (isNow && startTime != null && endTime != null) {
                                val total = endTime.time - startTime.time
                                if (total > 0) {
                                    WavyProgressIndicator(
                                        progress = ((now.time -
                                            startTime.time).toFloat() / total)
                                            .coerceIn(0f, 1f),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    },
                    trailing = {
                        when {
                            selected -> Text(
                                text = stringResource(Res.string.live_replaying),
                                style = Md3Theme.textStyles.labelMedium,
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .background(
                                        Md3Theme.colorScheme.secondaryContainer,
                                        RoundedCornerShape(999.dp),
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                            isNow -> GroupRowPlayCircle()
                            clickable && canCatchup -> Text(
                                text = stringResource(Res.string.live_catchup),
                                style = Md3Theme.textStyles.labelMedium,
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        Md3Theme.colorScheme.primary,
                                        RoundedCornerShape(999.dp),
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                            else -> GroupRowChevron()
                        }
                    },
                    onClick = { if (onRowClicked(index)) dismissAnimated() },
                )
            }
        }
    }
}

@Composable
private fun SettingsSheet(
    settings: LiveSettingsUi,
    onItemClick: (Int, Int) -> Unit,
    onItemLongClick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.live_settings),
        // 不覆盖 containerColor，走官方画布色。
        isScrollable = false,
    ) {
        // B 分段 chip（2026-12-25 用户选）：线路/比例/解码/
        // 超时短选项横排 chip（选中 secondaryContainer+勾，
        // Md3Chip 分段 A 同语言），偏好开关紧凑行，多源/
        // 配置切换长名保留列表行（配置长按删除标题提示）。
        // 组卡圆角走 SettingsGroup 真源 r20；底渐隐提示可滚。
        val listState = rememberLazyListState()
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                settings.groups.forEach { group ->
                    item(key = "sg" + group.groupIndex) {
                        if (group.groupIndex in 0..3) {
                            LiveSettingsChipGroup(
                                group = group,
                                onItemClick = onItemClick,
                            )
                        } else {
                            SettingsGroup(
                                cardHorizontalPadding = 0.dp,
                                titleInsideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                title = if (group.longPressDelete) {
                                    stringResource(Res.string.live_group_long_press_delete, group.title)
                                } else {
                                    group.title
                                },
                            ) {
                                group.items.forEachIndexed { index, item ->
                                    val position = when {
                                        group.items.size == 1 -> SettingsCardPosition.SINGLE
                                        index == 0 -> SettingsCardPosition.FIRST
                                        index == group.items.size - 1 -> SettingsCardPosition.LAST
                                        else -> SettingsCardPosition.MIDDLE
                                    }
                                    SettingsCard(position = position) {
                                        if (group.switchRow) {
                                            // 偏好开关紧凑行 48（原 56）：
                                            // 整行点击切换，开关同真源色。
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .clickable {
                                                        onItemClick(group.groupIndex, item.itemIndex)
                                                    }
                                                    .padding(horizontal = 16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = Md3Theme.textStyles.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Md3Theme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                SettingsSwitch(
                                                    checked = item.checked,
                                                    onCheckedChange = {
                                                        onItemClick(group.groupIndex, item.itemIndex)
                                                    },
                                                )
                                            }
                                        } else {
                                            SettingsOptionRow(
                                                title = item.title,
                                                selected = item.selected,
                                                onClick = { onItemClick(group.groupIndex, item.itemIndex) },
                                                onLongClick = if (group.groupIndex == LiveSettingsSnapshot.CONFIG_GROUP_INDEX && item.itemIndex > 0) {
                                                    { onItemLongClick(item.itemIndex - 1) }
                                                } else {
                                                    null
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (listState.canScrollForward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    // 终点取抽屉容器色（弹窗批3），
                                    // 不再 background 显色带边。
                                    com.github.avbox.osc.ui.md3host
                                        .Md3BottomSheetDefaults.containerColor(),
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

/** 短选项 chip 组：标题 + 横排等宽胶囊 chip（2/3 列）。 */
@Composable
private fun LiveSettingsChipGroup(
    group: LiveSettingsGroupUi,
    onItemClick: (Int, Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SmallTitle(
            text = group.title,
            textColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        )
        val columns = when {
            group.items.size <= 2 -> 2
            group.items.any { it.title.length > 8 } -> 2
            else -> 3
        }
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            group.items.chunked(columns).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { item ->
                        Md3Chip(
                            label = item.title,
                            selected = item.selected,
                            onClick = { onItemClick(group.groupIndex, item.itemIndex) },
                            modifier = Modifier.weight(1f),
                            capsule = true,
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
