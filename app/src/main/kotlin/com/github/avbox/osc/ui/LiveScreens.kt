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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.RowListSkeleton
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.ProgressIndicatorDefaults
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.RegisterOverlayBlurSuppression
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsSwitch
import com.github.avbox.osc.ui.components.Md3Chip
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
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3host.TonalIconButton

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
                LiveHeader(subtitle = stringResource(Res.string.live_loading_channels))
                RowListSkeleton(modifier = Modifier.fillMaxSize())
            }

            PageState.EMPTY -> Column(modifier = Modifier.fillMaxSize()) {
                LiveHeader(subtitle = stringResource(Res.string.live_no_channels))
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
        // 第四批统一：对话框玻璃面官方 TonalTextField
        // （state 版，同配置添加对话框）；掩码走官方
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
private fun LiveHeader(subtitle: String) {
    // WmBox 适配版：标题 28 与全站统一（headlineMedium），
    // 计数右置同行，不再 Display 大标题+副标题占高。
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
            subtitle = stringResource(
                Res.string.live_channel_group_count,
                channelCount,
                groups.size,
            ),
        )
        // 预览收进 20 圆角卡，信息叠层贴底渐变（直播中/
        // 回看中徽章、频道号名、当前节目·线路），EPG/设置钮右上。
        // 卡高定死 previewHeight：叠层 matchParentSize 只贴卡，
        // 不参与父测量（fillMaxSize 会把无高约束的父 Box 撑满
        // Column 剩余高，渐变巨区挤走 chip/频道列表）。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(previewHeight)
                .clip(RoundedCornerShape(20.dp)),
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
                LiveLoading(state.channelInfo.name, Modifier.align(Alignment.Center))
            }
        }
        if (!state.player.snapshotVisible &&
            (state.player.playState == PlayState.PREPARING || state.player.playState == PlayState.BUFFERING)
        ) {
            LiveLoading(state.channelInfo.name, Modifier.align(Alignment.Center))
        }
        if (state.player.resolutionVisible && state.player.resolutionText.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .tonalBar(999.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true),
            ) {
                Text(
                    text = state.player.resolutionText,
                    color = Color.White,
                    style = Md3Theme.textStyles.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        state.player.gestureHintText?.let { hint ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .tonalBar(16.dp, rememberPlayerDarkColors().surfaceContainer, shadow = true),
            ) {
                Text(
                    text = hint,
                    color = Color.White,
                    style = Md3Theme.textStyles.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
            PlayerCornerButtons(actions.player, Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun LiveLoading(channelName: String, modifier: Modifier) {
    // 常规环形指示+频道名，替 contained 蓝蛋变形加载。
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(
            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                foregroundColor = Color.White,
                backgroundColor = Color.White.copy(alpha = 0.25f),
            ),
        )
        if (channelName.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = channelName,
                style = Md3Theme.textStyles.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
    // 官方 TonalIconButton 一体（玻璃面/描边/阴影/按压），
    // 小预览卡上收 40dp、字形 20dp；视频之上不采样
    // SurfaceView，fill 走播放器深色面保白字可读。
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
                    text = stringResource(
                        if (state.timeshift.isBackState) Res.string.live_replaying else Res.string.live_on_air,
                    ),
                    style = Md3Theme.textStyles.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .background(Md3Theme.colorScheme.primary, RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = info.num.toString() + "  " + info.name,
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val sub = listOf(info.currentEpgTitle, info.sourceText)
                .filter { it.isNotEmpty() }.joinToString(" · ")
            if (sub.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sub,
                    style = Md3Theme.textStyles.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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

@Composable
private fun ChannelInfoSection(
    info: ChannelInfoUi,
    overlay: LiveOverlayUi,
    onEnterFullscreen: () -> Unit,
) {
    // 节目名+全屏观看钮一行；EPG 简表现/下一两行带标签；
    // 时间/网速（开启时）尾行。无内容整段不占位。
    val hasProgram = info.currentEpgTitle.isNotEmpty()
    val hasNext = info.nextEpgTitle.isNotEmpty()
    val hasOverlay = (overlay.showTimeOn && overlay.timeText.isNotEmpty()) ||
        (overlay.showNetSpeedOn && overlay.netSpeedText.isNotEmpty())
    if (!hasProgram && !hasNext && !hasOverlay) return
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (hasProgram) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = info.currentEpgTitle,
                        style = Md3Theme.textStyles.bodyLargeEmphasized,
                        color = Md3Theme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (info.sourceText.isNotEmpty()) {
                        Text(
                            text = info.sourceText,
                            style = Md3Theme.textStyles.bodySmall,
                            color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
        if (hasProgram || hasNext) {
            Spacer(modifier = Modifier.height(8.dp))
            if (hasProgram) {
                EpgBriefRow(
                    label = stringResource(Res.string.live_epg_now),
                    time = info.currentEpgTime,
                    title = info.currentEpgTitle,
                    emphasized = true,
                )
            }
            if (hasNext) {
                EpgBriefRow(
                    label = stringResource(Res.string.live_epg_next),
                    time = info.nextEpgTime,
                    title = info.nextEpgTitle,
                    emphasized = false,
                )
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
private fun EpgBriefRow(label: String, time: String, title: String, emphasized: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Md3Theme.textStyles.labelMedium,
            color = if (emphasized) {
                Md3Theme.colorScheme.onSecondaryContainer
            } else {
                Md3Theme.colorScheme.onSurfaceVariantSummary
            },
            modifier = Modifier
                .background(
                    if (emphasized) {
                        Md3Theme.colorScheme.secondaryContainer
                    } else {
                        Md3Theme.colorScheme.surfaceContainer
                    },
                    RoundedCornerShape(999.dp),
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
        if (time.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = time,
                style = Md3Theme.textStyles.bodySmall,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = Md3Theme.textStyles.bodyMedium,
            color = Md3Theme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
    // 分类单选筛选 chip 带计数：全部=展开全部未锁定组，
    // 单组=只展开该组；切组不打断播放，锁定组走密码。
    val unlocked = groups.filter { !channelList.lockedGroups.contains(it.groupIndex) }
    val allSelected = unlocked.isNotEmpty() &&
        channelList.expandedGroups.containsAll(unlocked.map { it.groupIndex })
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
    ) {
        item(key = "all") {
            Md3Chip(
                label = stringResource(Res.string.common_all) + " " + totalCount,
                selected = allSelected,
                selectable = true,
                capsule = false,
                onClick = { onSelectGroupFilter(null) },
            )
        }
        items(groups, key = { it.groupIndex }) { group ->
            val locked = channelList.lockedGroups.contains(group.groupIndex)
            val count = group.liveChannels?.size ?: 0
            Md3Chip(
                label = (group.groupName ?: "") + " " + count +
                    if (locked) " · " + stringResource(Res.string.live_need_password) else "",
                selected = !allSelected &&
                    channelList.expandedGroups == setOf(group.groupIndex),
                selectable = true,
                capsule = false,
                onClick = { onSelectGroupFilter(group.groupIndex) },
            )
        }
    }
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
    // 双列密卡 68 高两行：序号+台名 / 真实副信息（播放中
    // 显当前节目，其余显线路数或分组），选中只填充+均衡器。
    // 底部预留悬浮底栏胶囊位（64+边距），末行不被盖。
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 8.dp, bottom = navBarInset + 96.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        gridItemsIndexed(channels, key = { index, _ -> rowKeys.getOrElse(index) { "__idx_$index" } }) { _, row ->
            val channel = row.channel ?: return@gridItemsIndexed
            val group = row.group
            val selected = group != null &&
                group.groupIndex == channelList.playingGroupIndex &&
                channel.channelIndex == channelList.playingChannelIndex
            val subtitle = when {
                selected && state.channelInfo.currentEpgTitle.isNotEmpty() ->
                    state.channelInfo.currentEpgTitle
                channel.sourceNum > 1 ->
                    stringResource(Res.string.live_lines_count, channel.sourceNum)
                else -> row.group?.groupName ?: ""
            }
            Column(
                modifier = Modifier
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) Md3Theme.colorScheme.secondaryContainer
                        else Md3Theme.colorScheme.surfaceContainer,
                    )
                    .clickable { onSelectChannel(row.group?.groupIndex ?: 0, row.channelPos) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = channel.channelNum.toString(),
                        style = Md3Theme.textStyles.labelMedium,
                        color = if (selected) {
                            Md3Theme.colorScheme.onSecondaryContainer
                        } else {
                            Md3Theme.colorScheme.onSurfaceVariantSummary
                        },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = channel.channelName ?: "",
                        style = if (selected) {
                            Md3Theme.textStyles.bodyLargeEmphasized
                        } else {
                            Md3Theme.textStyles.bodyLarge
                        },
                        color = Md3Theme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (selected) {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Equalizer),
                            contentDescription = stringResource(Res.string.live_now_playing),
                            tint = Md3Theme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        if (state.timeshift.isBackState) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(Res.string.live_replaying),
                                style = Md3Theme.textStyles.labelSmall,
                                color = Md3Theme.colorScheme.primary,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = Md3Theme.textStyles.bodySmall,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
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
        title = if (channelNameStr.isEmpty()) {
            stringResource(Res.string.live_epg)
        } else {
            stringResource(Res.string.live_epg_of, channelNameStr)
        },
        // 不覆盖 containerColor，走官方画布色。高度内容
        // 自适应，宿主统一上限 0.82 屏高（弹窗批3）。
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
        LazyColumn(
            // fill=false：短列表按内容高收拢，长列表吃满
            // 上限滚动，不被 weight 撑到上限高。
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            itemsIndexed(epgList, key = { i, item -> i.toString() + "_" + item.start.orEmpty() }) { index, item ->
                // EPG 分组卡：段位拼一张官方 TonalCard 面
                // （TonalCardDefaults 色 + 段位圆角），行本体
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
                            style = Md3Theme.textStyles.bodySmall,
                            color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                    },
                    endActions = {
                        when {
                            selected -> Text(
                                text = stringResource(Res.string.live_replaying),
                                style = Md3Theme.textStyles.labelMedium,
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .background(Md3Theme.colorScheme.secondaryContainer, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                            isNow -> Text(
                                text = stringResource(Res.string.live_now_playing),
                                style = Md3Theme.textStyles.labelMedium,
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .background(Md3Theme.colorScheme.secondaryContainer, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                            clickable && canCatchup -> Text(
                                text = stringResource(Res.string.live_catchup),
                                style = Md3Theme.textStyles.labelMedium,
                                color = Md3Theme.colorScheme.primary,
                                modifier = Modifier
                                    .border(1.dp, Md3Theme.colorScheme.primary, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    },
                ) {
                    Text(
                        text = item.title.orEmpty(),
                        style = Md3Theme.textStyles.bodyMedium,
                        color = when {
                            selected -> Md3Theme.colorScheme.primary
                            isNow -> Md3Theme.colorScheme.onSurfaceContainer
                            clickable -> Md3Theme.colorScheme.onSurfaceContainer
                            else -> Md3Theme.colorScheme.onSurfaceContainerVariant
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
