package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateOverlay
import com.github.avbox.osc.ui.components.LoadStateOverlayData
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.RowLeadingIcon
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsSwitch
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.squircle.squircleBackground
import com.github.avbox.osc.ui.components.OfficialPullToRefresh

private fun badgeText(name: String, url: String, emptyText: String): String = when {
    name.isNotEmpty() -> name
    url.isEmpty() -> emptyText
    else -> url.substringAfter("://").substringBefore('/').ifEmpty { url }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalScrollBarApi::class)
@Composable
fun ConfigManageScreen(
    state: ConfigManageUiState,
    actions: ConfigManageUiActions,
    onNavigateBack: () -> Unit,
    showLive: Boolean = true,
) {
    var rawMode by rememberSaveable { mutableStateOf(ConfigMode.Vod) }
    val mode = if (showLive || rawMode != ConfigMode.Live) rawMode else ConfigMode.Vod
    var addDialogOpen by remember { mutableStateOf(false) }
    var repoSheetOpen by remember { mutableStateOf(false) }

    val isVod = mode == ConfigMode.Vod
    val isTmdb = mode == ConfigMode.Tmdb
    val currentItems = if (isVod) state.vodItems else state.liveItems

    val configOverlay = when {
        state.loadError && currentItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        isVod && currentItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.config_empty_subscribe),
            emptyIcon = MiuixIcons.Symbol.NoContent,
        )

        else -> null
    }

    LaunchedEffect(state.toastEvent) {
        state.toastEvent?.let {
            PlatformToast.show(it)
            actions.clearToast()
        }
    }

    LaunchedEffect(mode) {
        actions.onModeChanged()
        repoSheetOpen = false
    }

    PlatformBackHandler(enabled = state.manageMode) { actions.exitManageMode() }

    val canSwitchRepo = !isTmdb && if (isVod) {
        HistoryHelper.isApiLineUrl(state.activeUrl)
    } else {
        state.liveApiLineMode && HistoryHelper.isLiveApiLineUrl(state.liveActiveUrl)
    }

    val repoEntries = if (isVod) HistoryHelper.getApiLines() else HistoryHelper.liveApiLines()

    val repoActiveUrl = if (isVod) state.activeUrl else state.liveActiveUrl

    val focusManager = LocalFocusManager.current

    val noSourceText = stringResource(Res.string.config_no_source)
    val vodBadge = remember(state.vodItems, state.activeUrl, noSourceText) {
        badgeText(
            state.vodItems.firstOrNull { parseSubscribe(it).url == state.activeUrl }
                ?.let { parseSubscribe(it).name }.orEmpty(),
            state.activeUrl,
            noSourceText,
        )
    }
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_config_manage),
        navigationIcon = {
            TopBarActionBox(
                MiuixIcons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = { if (state.manageMode) actions.exitManageMode() else onNavigateBack() },
            )
        },
        actions = {
            val effectsSpec = motionEffectsSpec<Float>()
            val spatialSpec = motionSpatialSpec<Float>()
            AnimatedContent(
                targetState = state.manageMode && currentItems.isNotEmpty() && !isTmdb,
                transitionSpec = {
                    (fadeIn(animationSpec = effectsSpec) +
                        scaleIn(initialScale = 0.8f, animationSpec = spatialSpec))
                        .togetherWith(fadeOut(animationSpec = effectsSpec))
                },
                label = "configTopAction",
            ) { managing ->
                if (managing) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ManageActionIcon(
                            icon = MiuixIcons.Symbol.Edit,
                            contentDescription = stringResource(Res.string.common_edit),
                            enabled = state.selected.size == 1,
                            onClick = {
                                actions.openEdit(state.selected.firstOrNull()?.let { parseSubscribe(it) })
                            },
                        )
                        ManageActionIcon(
                            icon = MiuixIcons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.common_delete),
                            enabled = state.selected.isNotEmpty(),
                            onClick = {
                                actions.deleteSelected(
                                    if (isVod) SubscribeMode.Vod else SubscribeMode.Live,
                                )
                            },
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!isTmdb) {
                            if (canSwitchRepo) {
                                TopBarActionBox(
                                    icon = MiuixIcons.Symbol.Refresh,
                                    contentDescription = stringResource(Res.string.config_switch_repo),
                                    onClick = { repoSheetOpen = true },
                                )
                            }
                            TopBarActionBox(
                                icon = MiuixIcons.Symbol.AddCircle,
                                contentDescription = if (isVod) {
                                    stringResource(Res.string.config_add_subscribe)
                                } else {
                                    stringResource(Res.string.config_add_live_source)
                                },
                                onClick = { addDialogOpen = true },
                            )
                        }
                    }
                }
            }
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            // TabRow 变体（官方 example TabRowSection）：页面灰底
            // 用 TabRow，TabRowWithContour 只用于白卡内描边轨道。
            TabRow(
                tabs = buildList {
                    add(stringResource(Res.string.common_vod))
                    if (showLive) add(stringResource(Res.string.common_live))
                },
                selectedTabIndex = if (mode == ConfigMode.Live && showLive) 1 else 0,
                onTabSelected = { index ->
                    rawMode = if (index == 1) ConfigMode.Live else ConfigMode.Vod
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = topPad + 12.dp),
            )
            val segmentSpatialSpec = motionSpatialSpec<IntOffset>()
            val segmentEffectsSpec = motionEffectsSpec<Float>()
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    val toRight = targetState.ordinal > initialState.ordinal
                    (
                        slideInHorizontally(segmentSpatialSpec) { full ->
                            if (toRight) full / 4 else -full / 4
                        } + fadeIn(segmentEffectsSpec)
                        ).togetherWith(
                        slideOutHorizontally(segmentSpatialSpec) { full ->
                            if (toRight) -full / 4 else full / 4
                        } + fadeOut(segmentEffectsSpec)
                    )
                },
                label = "configSegment",
            ) { m ->
                val vodMode = m == ConfigMode.Vod
                val configItems = if (vodMode) state.vodItems else state.liveItems
                if (configItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!vodMode) {
                            FollowVodCard(
                                position = SettingsCardPosition.SINGLE,
                                checked = state.liveFollow,
                                subtitle = if (state.activeUrl.isEmpty()) {
                                    stringResource(Res.string.config_no_vod_source)
                                } else {
                                    stringResource(Res.string.config_current_vod_source, vodBadge)
                                },
                                onFollow = { actions.followLiveNow() },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(start = 12.dp, end = 12.dp, top = 12.dp),
                            )
                        }
                    }
                } else {
                    val ordered = remember(
                        configItems,
                        state.activeUrl,
                        state.liveActiveUrl,
                        state.liveFollow,
                        vodMode,
                    ) {
                        configItems.sortedByDescending {
                            val url = parseSubscribe(it).url
                            if (vodMode) url == state.activeUrl
                            else !state.liveFollow && url == state.liveActiveUrl
                        }
                    }
                    val orderedKeys = remember(ordered) { ordered.uniqueLazyKeys { "${m.name}#$it" } }
                    val listState = rememberLazyListState()
                    Box(modifier = Modifier.fillMaxSize()) {
                    OfficialPullToRefresh(
                        // 配置列表无独立 loading 态，刷新头不驻留。
                        isRefreshing = false,
                        onRefresh = actions.retryLoad,
                        enabled = !state.manageMode,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                    // 订阅源分组拼卡（官方 groupedCardItems）：整组
                    // 一张卡逐行分段，段间无距无分隔线，首/末段
                    // 圆角、中间直角，卡外边距 12、首尾距 12。
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .scrollEndHaptic()
                            .overScrollVertical()
                            .clearFocusOnDrag(focusManager),
                        overscrollEffect = null,
                        contentPadding = PaddingValues(
                            top = 12.dp,
                            bottom = 12.dp,
                        ),
                    ) {
                        if (!vodMode) {
                            item(key = "Live#follow") {
                                FollowVodCard(
                                    position = SettingsCardPosition.FIRST,
                                    checked = state.liveFollow,
                                    subtitle = if (state.activeUrl.isEmpty()) {
                                        stringResource(Res.string.config_no_vod_source)
                                    } else {
                                        stringResource(Res.string.config_current_vod_source, vodBadge)
                                    },
                                    onFollow = { actions.followLiveNow() },
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = motionSpatialSpec(),
                                            fadeOutSpec = motionEffectsSpec(),
                                        ),
                                )
                            }
                        }
                        itemsIndexed(ordered, key = { index, _ -> orderedKeys.getOrElse(index) { "__idx_$index" } }) { index, value ->
                            val item = parseSubscribe(value)
                            val inUse = if (vodMode) {
                                item.url == state.activeUrl ||
                                    HistoryHelper.isApiLineSourceOf(item.url, state.activeUrl)
                            } else {
                                !state.liveFollow && (
                                    item.url == state.liveActiveUrl ||
                                        HistoryHelper.isLiveApiLineSourceOf(item.url, state.liveActiveUrl)
                                    )
                            }
                            val segmentCount = ordered.size + if (vodMode) 0 else 1
                            val segmentIndex = index + if (vodMode) 0 else 1
                            SubscribeCard(
                                position = when {
                                    segmentCount <= 1 -> SettingsCardPosition.SINGLE
                                    segmentIndex == 0 -> SettingsCardPosition.FIRST
                                    segmentIndex == segmentCount - 1 -> SettingsCardPosition.LAST
                                    else -> SettingsCardPosition.MIDDLE
                                },
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = motionSpatialSpec(),
                                        fadeOutSpec = motionEffectsSpec(),
                                    ),
                                item = item,
                                active = inUse,
                                disabled = item.url in state.disabledUrls,
                                manageMode = state.manageMode,
                                selected = value in state.selected,
                                onClick = {
                                    if (state.manageMode) {
                                        actions.toggleSelected(value)
                                    } else {
                                        actions.requestSwitch(item, vodMode)
                                    }
                                },
                                onLongClick = {
                                    actions.longPressSelect(value)
                                },
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        actions.requestSwitch(item, vodMode)
                                    } else if (!vodMode) {
                                        actions.followLiveNow()
                                    }
                                },
                            )
                        }
                    }
                    }
                    VerticalScrollBar(
                        adapter = rememberScrollBarAdapter(listState),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight(),
                        trackPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
                    )
                    }
                }
            }
        }
        LoadStateOverlay(
            data = configOverlay,
            modifier = Modifier.fillMaxSize(),
            errorText = stringResource(Res.string.common_load_failed_network),
            retryText = stringResource(Res.string.common_retry),
            onRetry = actions.retryLoad,
        )
    }

    val editing = state.editTarget
    if (addDialogOpen || editing != null) {
        AddSubscribeDialog(
            title = if (editing != null) {
                if (isVod) stringResource(Res.string.config_edit_subscribe) else stringResource(Res.string.config_edit_live_source)
            } else {
                if (isVod) stringResource(Res.string.config_add_subscribe) else stringResource(Res.string.config_add_live_source)
            },
            urlSupportingText = if (isVod) "" else stringResource(Res.string.config_live_source_hint),
            initialName = editing?.name.orEmpty(),
            initialUrl = editing?.url.orEmpty(),
            onDismiss = {
                addDialogOpen = false
                actions.closeEdit()
            },
            onSave = { name, url ->
                if (editing != null) {
                    actions.commitEdit(isVod, editing, name, url)
                } else {
                    actions.commitAdd(isVod, name, url)
                }
                addDialogOpen = false
            },
            onPickFile = actions.pickLocalFile,
        )
    }

    val pending = state.pendingSwitch
    if (pending != null) {
        AVBoxAlertDialog(
            title = stringResource(Res.string.dialog_source_disabled_title),
            summary = stringResource(Res.string.dialog_source_disabled_message, pending.item.name),
            confirmText = stringResource(Res.string.dialog_source_disabled_confirm),
            onConfirm = { actions.enableAndSwitch() },
            dismissText = stringResource(Res.string.common_cancel),
            onDismiss = { actions.cancelPendingSwitch() },
            onDismissRequest = { actions.cancelPendingSwitch() },
        )
    }

    if (repoSheetOpen) {
        RepoSwitchSheet(
            entries = repoEntries,
            activeUrl = repoActiveUrl,
            disabledUrls = state.disabledUrls,
            onDismiss = { repoSheetOpen = false },
            onSelect = { url ->
                val name = HistoryHelper.apiLineName(
                    repoEntries.firstOrNull { HistoryHelper.apiLineUrl(it) == url }.orEmpty(),
                )
                actions.requestSwitch(SubscribeSource(name, url), isVod)
            },
        )
    }
}

@Composable
private fun RepoSwitchSheet(
    entries: List<String>,
    activeUrl: String,
    disabledUrls: Set<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var accepted by remember { mutableStateOf(false) }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.config_switch_repo),
        // 不覆盖 containerColor，走官方画布色（同 EpgSheet/
        // SearchSettingsSheet）；内层白卡浮于画布之上。
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        SettingsGroup(
            title = null,
            modifier = Modifier.padding(bottom = 16.dp),
            cardHorizontalPadding = 0.dp,
        ) {
            entries.forEachIndexed { index, entry ->
                val url = HistoryHelper.apiLineUrl(entry)
                SettingsCard(
                    position = when {
                        entries.size <= 1 -> SettingsCardPosition.SINGLE
                        index == 0 -> SettingsCardPosition.FIRST
                        index == entries.size - 1 -> SettingsCardPosition.LAST
                        else -> SettingsCardPosition.MIDDLE
                    },
                    color = MiuixTheme.colorScheme.surfaceContainer,
                ) {
                    SettingsOptionRow(
                        title = HistoryHelper.apiLineName(entry),
                        selected = url == activeUrl,
                        onClick = onClick@{
                            if (accepted) return@onClick
                            accepted = true
                            if (url.isNotEmpty() && url != activeUrl) onSelect(url)
                            dismissAnimated()
                        },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (url in disabledUrls) {
                                    DisabledSourceTag()
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = url,
                                    style = MiuixTheme.textStyles.footnote2,
                                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 180.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowVodCard(
    position: SettingsCardPosition,
    checked: Boolean,
    subtitle: String,
    onFollow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsCard(position = position, modifier = modifier) {
        SettingsSwitchRow(
            title = stringResource(Res.string.live_follow_vod_source),
            leadingIcon = MiuixIcons.Symbol.Import,
            subtitle = subtitle,
            subtitleMaxLines = 1,
            checked = checked,
            onCheckedChange = { next -> if (next) onFollow() },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SubscribeCard(
    position: SettingsCardPosition,
    item: SubscribeSource,
    active: Boolean,
    disabled: Boolean,
    manageMode: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
) {
    // 拼卡段（SettingsCard 组外分段：首/末圆角、中间直角、
    // 接缝外延）；点击/长按落在行上，同 BasicComponent 行几何
    // （最小行高 56、InsideMargin 16）。
    SettingsCard(position = position, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowLeadingIcon(MiuixIcons.Symbol.Import, enabled = true)
            // RowLeadingIcon 自带 8dp（BasicComponent 场景另加 8）；
            // 本行非 BasicComponent，补齐图标→标题 16dp。
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (disabled) {
                        Spacer(Modifier.width(8.dp))
                        DisabledSourceTag()
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.url,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            val rowSpatialSpec = motionSpatialSpec<Float>()
            val rowEffectsSpec = motionEffectsSpec<Float>()
            AnimatedContent(
                targetState = manageMode,
                transitionSpec = {
                    (fadeIn(animationSpec = rowEffectsSpec) +
                        scaleIn(initialScale = 0.7f, animationSpec = rowSpatialSpec))
                        .togetherWith(fadeOut(animationSpec = rowEffectsSpec))
                },
                label = "configRowControl",
            ) { managing ->
                if (managing) {
                    Checkbox(
                        state = if (selected) ToggleableState.On else ToggleableState.Off,
                        onClick = { onClick() },
                    )
                } else {
                    SettingsSwitch(checked = active, onCheckedChange = onCheckedChange)
                }
            }
        }
    }
}

@Composable
private fun DisabledSourceTag() {
    Text(
        text = stringResource(Res.string.config_source_disabled_tag),
        style = MiuixTheme.textStyles.footnote2,
        color = MiuixTheme.colorScheme.onErrorContainer,
        modifier = Modifier
            .squircleBackground(
                color = MiuixTheme.colorScheme.errorContainer,
                cornerRadius = 8.dp,
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
private fun AddSubscribeDialog(
    title: String,
    urlSupportingText: String,
    initialName: String,
    initialUrl: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onPickFile: (onPicked: (name: String, api: String) -> Unit) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var url by remember { mutableStateOf(initialUrl) }
    val urlHint: (@Composable () -> Unit)? = if (urlSupportingText.isEmpty()) {
        null
    } else {
        {
            Text(
                text = urlSupportingText,
                style = MiuixTheme.textStyles.footnote2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
    AVBoxAlertDialog(
        title = title,
        confirmText = stringResource(Res.string.common_save),
        onConfirm = { onSave(name.trim(), url.trim()) },
        confirmEnabled = url.isNotBlank(),
        onDismissRequest = onDismiss,
    ) {
        // 官方 title 槽为纯 String，文件选择图标移入 content
        // 顶部右对齐行（原标题行右端图标语义不变）。
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(
                    onClick = {
                        onPickFile { pickedName, pickedApi ->
                            url = pickedApi
                            if (name.isBlank()) name = pickedName
                        }
                    },
                    backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
                    cornerRadius = 20.dp,
                    minWidth = 40.dp,
                    minHeight = 40.dp,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Folder),
                        contentDescription = stringResource(Res.string.config_pick_local),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            // 对话框玻璃面官方 GlassTextField（state 版浮动标签）。
            GlassTextField(
                state = rememberHoistedTextFieldState(name) { name = it },
                modifier = Modifier.fillMaxWidth(),
                lineLimits = TextFieldLineLimits.SingleLine,
                label = stringResource(Res.string.config_field_name),
            )
            Spacer(Modifier.height(12.dp))
            GlassTextField(
                state = rememberHoistedTextFieldState(url) { url = it },
                modifier = Modifier.fillMaxWidth(),
                lineLimits = TextFieldLineLimits.SingleLine,
                label = stringResource(Res.string.config_field_url),
            )
            urlHint?.let { hint ->
                Box(modifier = Modifier.padding(start = 4.dp, top = 6.dp)) { hint() }
            }
        }
    }
}
