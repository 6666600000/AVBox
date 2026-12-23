package com.github.avbox.osc.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.RegisterOverlayBlurSuppression
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.shared.ui.resources.*
import java.util.ArrayList
import java.util.Date
import kotlin.math.max
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.github.avbox.osc.ui.components.miuixGlassBar
import com.github.avbox.osc.ui.player.PlayerDarkTheme
import com.github.avbox.osc.ui.player.rememberPlayerDarkColors
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.squircle.squircleBackground

@Composable
internal fun LiveScreen(state: LivePlayUiState, actions: LivePlayActions) {
    val background = if (state.frame.isFullBox) Color.Black else MiuixTheme.colorScheme.surface
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
    ) {
        when (state.frame.pageState) {
            PageState.LOADING -> LoadStateBox(
                state = LoadState.Loading,
                emptyText = "",
                errorText = "",
                retryText = "",
                modifier = Modifier.fillMaxSize(),
            )

            PageState.EMPTY -> LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.live_empty_channels),
                errorText = "",
                retryText = stringResource(Res.string.common_retry),
                emptyIcon = MiuixIcons.Symbol.NoContent,
                emptyAction = {
                    Button(
                        onClick = actions.page.onRetryLoad,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(
                            text = stringResource(Res.string.common_retry),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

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
        // 第四批统一：对话框玻璃面官方 GlassTextField
        // （state 版，同配置添加对话框）；掩码走官方
        // outputTransformation 等长圆点，真值不变。
        GlassTextField(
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
private fun LiveReadyContent(state: LivePlayUiState, actions: LivePlayActions) {
    val configuration = LocalConfiguration.current
    val shortEdge = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val longEdge = maxOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val previewHeight = (shortEdge * 9f / 16f)
        .coerceAtLeast(150.dp)
        .coerceAtMost(maxOf(150.dp, longEdge / 2))
    Column(modifier = Modifier.fillMaxSize()) {
        PlayerArea(
            state = state,
            actions = actions,
            modifier = if (state.frame.isFullBox) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .height(previewHeight)
            },
        )
        if (!state.frame.isFullBox) {
            ChannelInfoSection(info = state.channelInfo, timeshift = state.timeshift, overlay = state.overlay)
            ChannelListSection(
                channelList = state.channelList,
                onToggleGroup = actions.list.onToggleGroup,
                onSelectChannel = actions.list.onSelectChannel,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PlayerArea(state: LivePlayUiState, actions: LivePlayActions, modifier: Modifier) {
    val videoView = actions.player.videoView()
    Box(modifier = modifier.background(Color.Black)) {
        if (videoView != null) {
            RegisterOverlayBlurSuppression()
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
                // 官方默认 30dp 环（同全站 LoadStateBox）。
                CircularProgressIndicator()
            }
        }
        if (!state.player.snapshotVisible &&
            (state.player.playState == PlayState.PREPARING || state.player.playState == PlayState.BUFFERING)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                // 官方默认 30dp 环；视频画面上白配色保留。
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = Color.White,
                    backgroundColor = Color.White.copy(alpha = 0.2f),
                ),
            )
        }
        if (state.player.resolutionVisible && state.player.resolutionText.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .miuixGlassBar(999.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true, sampleBackdrop = false),
            ) {
                Text(
                    text = state.player.resolutionText,
                    color = Color.White,
                    style = MiuixTheme.textStyles.footnote2,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        state.player.gestureHintText?.let { hint ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .miuixGlassBar(16.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true, sampleBackdrop = false),
            ) {
                Text(
                    text = hint,
                    color = Color.White,
                    style = MiuixTheme.textStyles.body2,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
        if (state.timeshift.isBackState && state.overlay.visible) {
            TimeshiftBar(
                timeshift = state.timeshift,
                paused = state.player.playState == PlayState.PAUSED,
                onSeek = actions.player.onTimeshiftSeek,
                onTogglePlay = actions.player.onTimeshiftTogglePlay,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
        if (!state.frame.isFullBox) {
            PlayerCornerButtons(actions.player, Modifier.align(Alignment.TopEnd))
        } else if (state.overlay.visible) {
            IconButton(
                onClick = actions.player.onExitFullscreen,
                modifier = Modifier.align(Alignment.TopStart),
                minWidth = 40.dp,
                minHeight = 40.dp,
                cornerRadius = 20.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                    contentDescription = stringResource(Res.string.live_exit_fullscreen),
                    tint = Color.White,
                )
            }
            PlayerCornerButtons(actions.player, Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun PlayerCornerButtons(actions: LivePlayerActions, modifier: Modifier) {
    Row(modifier = modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PlayerCornerButton(
            icon = {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Schedule),
                    contentDescription = stringResource(Res.string.live_epg),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            },
            onClick = actions.onEpgSheetOpen,
        )
        PlayerCornerButton(
            icon = {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Settings),
                    contentDescription = stringResource(Res.string.live_settings),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            },
            onClick = actions.onSettingsSheetOpen,
        )
    }
}

@Composable
private fun PlayerCornerButton(icon: @Composable () -> Unit, onClick: () -> Unit) {
    // 官方 GlassIconButton 一体（玻璃面/描边/阴影/按压），
    // 直径官方 ButtonSize 44dp、字形 28dp（example 玻璃
    // 顶栏钮同档）；视频之上 backdrop=null 不采样
    // SurfaceView，fill 走播放器深色面保白字可读。
    GlassIconButton(
        onClick = onClick,
        size = GlassTopAppBarDefaults.ButtonSize,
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onTogglePlay,
            minWidth = 40.dp,
            minHeight = 40.dp,
            cornerRadius = 20.dp,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (paused) MiuixIcons.Symbol.Play else MiuixIcons.Symbol.Pause,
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
            style = MiuixTheme.textStyles.footnote2,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun ChannelInfoSection(
    info: ChannelInfoUi,
    timeshift: LiveTimeshiftUi,
    overlay: LiveOverlayUi,
) {
    if (info.name.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .squircleClip(8.dp)
                    .background(MiuixTheme.colorScheme.primaryContainer),
            ) {
                Text(
                    text = info.num.toString(),
                    style = MiuixTheme.textStyles.footnote2,
                    fontWeight = FontWeight.Normal,
                    color = MiuixTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = info.name,
                style = MiuixTheme.textStyles.title3,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (timeshift.isBackState) {
                Text(text = stringResource(Res.string.live_replaying), style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onTertiaryContainer)
            } else {
                Text(text = stringResource(Res.string.live_on_air), style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.primary)
            }
            if (info.sourceText.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = info.sourceText, style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceContainerVariant)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = info.currentEpgTime + "  " + info.currentEpgTitle,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = info.nextEpgTime + "  " + info.nextEpgTitle,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (overlay.showTimeOn || overlay.showNetSpeedOn) {
            Spacer(modifier = Modifier.height(2.dp))
            val parts = ArrayList<String>()
            if (overlay.showTimeOn && overlay.timeText.isNotEmpty()) parts.add(overlay.timeText)
            if (overlay.showNetSpeedOn && overlay.netSpeedText.isNotEmpty()) parts.add(overlay.netSpeedText)
            Text(
                text = parts.joinToString("  "),
                style = MiuixTheme.textStyles.footnote2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
}

@Composable
private fun ChannelListSection(
    channelList: LiveChannelListUi,
    onToggleGroup: (Int) -> Unit,
    onSelectChannel: (Int, Int) -> Unit,
    modifier: Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(channelList.scrollRequestId) {
        var target = -1
        for (i in channelList.rows.indices) {
            val row = channelList.rows[i]
            val channel = row.channel
            if (channel != null &&
                row.group?.groupIndex == channelList.playingGroupIndex &&
                channel.channelIndex == channelList.playingChannelIndex
            ) {
                target = i
                break
            }
        }
        if (target > 0) listState.animateScrollToItem(max(0, target - 2))
    }
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val rowKeys = remember(channelList.rows) { channelList.rows.uniqueLazyKeys { it.key } }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = navBarInset + 24.dp),
    ) {
        itemsIndexed(channelList.rows, key = { index, _ -> rowKeys.getOrElse(index) { "__idx_$index" } }) { index, row ->
            // 分组卡：同组行以 SettingsCard 段位拼一张官方
            // Card（example groupedCardItems 形态，首段圆上
            // 角、末段圆下角、无行间隙），不再每行独立嵌套卡。
            val rows = channelList.rows
            val prevSameGroup = index > 0 &&
                rows[index - 1].group?.groupIndex == row.group?.groupIndex
            val nextSameGroup = index < rows.lastIndex &&
                rows[index + 1].group?.groupIndex == row.group?.groupIndex
            val position = when {
                !prevSameGroup && !nextSameGroup -> SettingsCardPosition.SINGLE
                !prevSameGroup -> SettingsCardPosition.FIRST
                !nextSameGroup -> SettingsCardPosition.LAST
                else -> SettingsCardPosition.MIDDLE
            }
            Column {
                SettingsCard(
                    position = position,
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    val channel = row.channel
                    if (channel == null) {
                        val group = row.group
                        if (group != null) {
                            GroupHeaderRow(
                                group = group,
                                expanded = channelList.expandedGroups.contains(group.groupIndex),
                                locked = channelList.lockedGroups.contains(group.groupIndex),
                                onToggle = { onToggleGroup(group.groupIndex) },
                            )
                        }
                    } else {
                        val group = row.group
                        ChannelRow(
                            row = row,
                            selected = group != null &&
                                group.groupIndex == channelList.playingGroupIndex &&
                                channel.channelIndex == channelList.playingChannelIndex,
                            isLastInGroup = !nextSameGroup,
                            onSelect = { onSelectChannel(group?.groupIndex ?: 0, row.channelPos) },
                        )
                    }
                }
                if (!nextSameGroup) Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun GroupHeaderRow(
    group: LiveChannelGroup,
    expanded: Boolean,
    locked: Boolean,
    onToggle: () -> Unit,
) {
    // 官方 BasicComponent 本体（56dp 行高/16dp 内距/官方洗色）。
    BasicComponent(
        // 分组卡内行：卡边距 12 + 行内距 16 = 文字列 28。
        modifier = Modifier.fillMaxWidth(),
        onClick = onToggle,
        endActions = {
            if (locked) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Lock),
                    contentDescription = stringResource(Res.string.live_need_password),
                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (expanded) 90f else 0f),
            )
        },
    ) {
        Text(
            text = group.groupName ?: "",
            style = MiuixTheme.textStyles.headline1,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun ChannelRow(
    row: LiveListRow,
    selected: Boolean,
    isLastInGroup: Boolean,
    onSelect: () -> Unit,
) {
    val channel = row.channel ?: return
    // 分组卡内官方 BasicComponent 行；选中语言：整行
    // secondaryContainer 底 + onBackground Medium（字重
    // 上限 Medium，旧 Bold 退役），未选中透明同几何不
    // 跳动。末行选中底按组卡下圆角裁切不溢出。
    val selectedShape = RoundedCornerShape(
        bottomStart = if (isLastInGroup) CardDefaults.CornerRadius else 0.dp,
        bottomEnd = if (isLastInGroup) CardDefaults.CornerRadius else 0.dp,
    )
    BasicComponent(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier
                        .clip(selectedShape)
                        .background(MiuixTheme.colorScheme.secondaryContainer)
                } else {
                    Modifier
                },
            ),
        onClick = onSelect,
        startAction = {
            Text(
                text = channel.channelNum.toString(),
                style = MiuixTheme.textStyles.footnote2,
                color = if (selected) {
                    MiuixTheme.colorScheme.onBackground
                } else {
                    MiuixTheme.colorScheme.onSurfaceContainerVariant
                },
                modifier = Modifier.width(36.dp),
            )
        },
    ) {
        Text(
            text = channel.channelName ?: "",
            style = MiuixTheme.textStyles.body2,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) {
                MiuixTheme.colorScheme.onBackground
            } else {
                MiuixTheme.colorScheme.onSurfaceContainer
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
        title = if (channelNameStr.isEmpty()) {
            stringResource(Res.string.live_epg)
        } else {
            stringResource(Res.string.live_epg_of, channelNameStr)
        },
        // 不覆盖 containerColor，走官方画布色。高度内容
        // 自适应：上限 0.9 屏高（同首页订阅抽屉先例），
        // 节目少时收拢、不再固定 0.6 屏高留空。
        isScrollable = false,
        modifier = Modifier.heightIn(
            max = (LocalConfiguration.current.screenHeightDp * 0.9f).dp,
        ),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val epgList = epg.epgList
        if (epgList.isEmpty()) {
            Text(
                text = stringResource(Res.string.live_epg_empty),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
            )
            return@AVBoxBottomSheet
        }
        val canCatchup = epg.canCatchup
        val now = Date()
        LazyColumn(
            // fill=false：短列表按内容高收拢，长列表吃满
            // 上限滚动，不被 weight 撑到上限高。
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            itemsIndexed(epgList) { index, item ->
                // EPG 分组卡：段位拼一张官方 GlassCard 面
                // （GlassCardDefaults 色 + 段位圆角），行本体
                // 官方 BasicComponent；文字列 = 宿主 12 + 行
                // 内距 16 = 28。
                val position = when {
                    epgList.size == 1 -> SettingsCardPosition.SINGLE
                    index == 0 -> SettingsCardPosition.FIRST
                    index == epgList.lastIndex -> SettingsCardPosition.LAST
                    else -> SettingsCardPosition.MIDDLE
                }
                SettingsCard(
                    position = position,
                    glass = true,
                ) {
                val isNow = item.startdateTime != null && item.enddateTime != null &&
                        !now.before(item.startdateTime) && !now.after(item.enddateTime)
                val clickable = item.startdateTime != null && !now.before(item.startdateTime) &&
                        (canCatchup || (item.enddateTime != null && !now.after(item.enddateTime)))
                val selected = index == epg.lookBackIndex
                // 官方 BasicComponent 行 + 徽标 pill 官方档
                // （primaryContainer 胶囊底 + primary 字）。
                BasicComponent(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (onRowClicked(index)) dismissAnimated() },
                    enabled = clickable,
                    startAction = {
                        Text(
                            text = item.start + "-" + item.end,
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    },
                    endActions = {
                        when {
                            selected -> Text(
                                text = stringResource(Res.string.live_replaying),
                                style = MiuixTheme.textStyles.footnote2,
                                color = MiuixTheme.colorScheme.primary,
                                modifier = Modifier
                                    .squircleBackground(
                                        MiuixTheme.colorScheme.primaryContainer,
                                        999.dp,
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                            isNow -> Text(
                                text = stringResource(Res.string.live_now_playing),
                                style = MiuixTheme.textStyles.footnote2,
                                color = MiuixTheme.colorScheme.primary,
                                modifier = Modifier
                                    .squircleBackground(
                                        MiuixTheme.colorScheme.primaryContainer,
                                        999.dp,
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    },
                ) {
                    Text(
                        text = item.title.orEmpty(),
                        style = MiuixTheme.textStyles.body2,
                        color = when {
                            selected -> MiuixTheme.colorScheme.primary
                            isNow -> MiuixTheme.colorScheme.onSurfaceContainer
                            clickable -> MiuixTheme.colorScheme.onSurfaceContainer
                            else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                }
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
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            settings.groups.forEach { group ->
                item(key = "sg" + group.groupIndex) {
                    SettingsGroup(
                        cardHorizontalPadding = 0.dp,
                        // 抽屉 insideMargin 12 + 标题内距 16 = 文字列 28。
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
                            // 不显式给色：走 SettingsGroup 官方卡面
                            // surfaceContainer（白卡），旧
                            // surfaceContainerHighest 深两档灰段退役。
                            SettingsCard(position = position) {
                                if (group.switchRow) {
                                    SettingsSwitchRow(
                                        title = item.title,
                                        checked = item.checked,
                                        onCheckedChange = { onItemClick(group.groupIndex, item.itemIndex) },
                                    )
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
}
