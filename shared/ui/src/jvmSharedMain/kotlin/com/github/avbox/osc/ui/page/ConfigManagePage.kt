package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateOverlay
import com.github.avbox.osc.ui.components.LoadStateOverlayData
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.SettingsTextFieldRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.configSyncRelativeText
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Checkbox
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.TabRowWithContour
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.VerticalScrollBar
import com.github.avbox.osc.ui.md3host.rememberScrollBarAdapter
import com.github.avbox.osc.ui.md3host.ExperimentalScrollBarApi
import com.github.avbox.osc.ui.md3host.overScrollVertical
import com.github.avbox.osc.ui.md3host.scrollEndHaptic
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.fadeThroughTransition
import com.github.avbox.osc.ui.components.sharedAxisXTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape

private fun badgeText(name: String, url: String, emptyText: String): String =
    if (url.isEmpty()) emptyText else configDisplayName(name, url)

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
    var deleteConfirmOpen by remember { mutableStateOf(false) }

    val isVod = mode == ConfigMode.Vod
    val isTmdb = mode == ConfigMode.Tmdb
    val currentItems = if (isVod) state.vodItems else state.liveItems

    val configOverlay = when {
        state.loadError && currentItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        currentItems.isEmpty() && !isTmdb -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(
                if (isVod) Res.string.config_empty_subscribe else Res.string.config_empty_live_source,
            ),
            emptyIcon = Md3Icons.Symbol.NoContent,
            // 空态主按钮（设置27条㉒）：primary 添加入口，
            // 不只靠顶栏图标。
            emptyActionText = stringResource(
                if (isVod) Res.string.config_add_subscribe else Res.string.config_add_live_source,
            ),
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
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(
                Md3Icons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = { if (state.manageMode) actions.exitManageMode() else onNavigateBack() },
            )
        },
        actions = {
            AnimatedContent(
                targetState = state.manageMode && currentItems.isNotEmpty() && !isTmdb,
                transitionSpec = {
                    fadeThroughTransition()
                },
                label = "configTopAction",
            ) { managing ->
                if (managing) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Edit,
                            contentDescription = stringResource(Res.string.common_edit),
                            enabled = state.selected.size == 1,
                            onClick = {
                                actions.openEdit(state.selected.firstOrNull()?.let { parseSubscribe(it) })
                            },
                        )
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.common_delete),
                            enabled = state.selected.isNotEmpty(),
                            // 删除先确认（设置27条㉒），不直删。
                            onClick = { deleteConfirmOpen = true },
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
                                    icon = Md3Icons.Symbol.Replace,
                                    contentDescription = stringResource(Res.string.config_switch_repo),
                                    onClick = { repoSheetOpen = true },
                                )
                            }
                            TopBarActionBox(
                                icon = Md3Icons.Symbol.Add,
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
        // 分段钉顶栏下（官方 bottomContent，padding top6/bottom12）。
        // 与记录页同口径：官方 TabRowWithContour 全默认（rc06
        // 高 45dp、contourPadding 5、圆角 8+5、间距 5）。
        bottomContent = {
            TabRowWithContour(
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
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                // SegmentedButton 40：无轨道灰传参。
                cornerRadius = 20.dp,
            )
        },
    ) { topPad, _ ->
        // 分段已迁入顶栏 bottomContent（M10），topPad 含其高。
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPad)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            val segmentSlidePx = with(androidx.compose.ui.platform.LocalDensity.current) {
                30.dp.roundToPx()
            }
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    sharedAxisXTransition(
                        forward = targetState.ordinal > initialState.ordinal,

                        slidePx = segmentSlidePx,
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
                                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                            )
                        }
                    }
                } else {
                    // 不跳位（设置27条㉒）：保持订阅原序，切换
                    // 在用不再把行重排到首位；在用靠整行选中底
                    // + Radio 表达。
                    val ordered = configItems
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
                            top = 16.dp,
                            bottom = 16.dp,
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
                                        .padding(horizontal = 16.dp)
                                        .animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = null,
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
                                index = index,
                                position = when {
                                    segmentCount <= 1 -> SettingsCardPosition.SINGLE
                                    segmentIndex == 0 -> SettingsCardPosition.FIRST
                                    segmentIndex == segmentCount - 1 -> SettingsCardPosition.LAST
                                    else -> SettingsCardPosition.MIDDLE
                                },
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionEffectsSpec(),
                                    ),
                                item = item,
                                // 摘要选A（第9条）：点播行有同步记录显
                                // 「N 个站点 · 同步时间」，从未同步回落
                                // URL；直播行无站点数口径恒显 URL。
                                subtitle = if (vodMode) {
                                    state.syncMeta[item.url]?.let { meta ->
                                        stringResource(
                                            Res.string.config_sites_count,
                                            meta.siteCount,
                                        ) + " · " + configSyncRelativeText(
                                            meta.syncAtMs,
                                            System.currentTimeMillis(),
                                        )
                                    } ?: item.url
                                } else {
                                    item.url
                                },
                                active = inUse,
                                disabled = item.url in state.disabledUrls,
                                manageMode = state.manageMode,
                                selected = value in state.selected,
                                onClick = {
                                    // 单交互节点（㉒）：整行承接原
                                    // Radio 语义——管理多选切换；
                                    // 直播在用行再点回跟随点播源；
                                    // 其余切换在用。
                                    when {
                                        state.manageMode -> actions.toggleSelected(value)
                                        !vodMode && inUse -> actions.followLiveNow()
                                        else -> actions.requestSwitch(item, vodMode)
                                    }
                                },
                                onLongClick = {
                                    actions.longPressSelect(value)
                                },
                            )
                        }
                        if (ordered.size <= 2 && !state.manageMode) {
                            item(key = "Config#guide") {
                                SettingsCard(
                                    position = SettingsCardPosition.SINGLE,
                                    modifier = Modifier
                                        .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.config_guide_title),
                                            style = Md3Theme.textStyles.titleMediumEmphasized,
                                            color = Md3Theme.colorScheme.onSurfaceContainer,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(Res.string.config_guide_body),
                                            style = Md3Theme.textStyles.bodyMedium,
                                            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = { addDialogOpen = true },
                                            minHeight = 48.dp,
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (vodMode) {
                                                        Res.string.config_add_subscribe
                                                    } else {
                                                        Res.string.config_add_live_source
                                                    },
                                                ),
                                                style = Md3Theme.textStyles.labelLarge,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                    VerticalScrollBar(
                        adapter = rememberScrollBarAdapter(listState),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight(),
                        trackPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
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
            onEmptyAction = { addDialogOpen = true },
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

    if (deleteConfirmOpen) {
        // 删除确认（设置27条㉒）：摘要列选中名称（数据本身，
        // 无新文案），确认走危险色。
        val selectedNames = state.selected.map { parseSubscribe(it) }
            .map { configDisplayName(it.name, it.url) }
        AVBoxAlertDialog(
            title = stringResource(Res.string.common_delete_selected),
            summary = selectedNames.take(3).joinToString("、") +
                if (selectedNames.size > 3) "…" else "",
            confirmText = stringResource(Res.string.common_delete),
            confirmDestructive = true,
            onConfirm = {
                deleteConfirmOpen = false
                actions.deleteSelected(
                    if (isVod) SubscribeMode.Vod else SubscribeMode.Live,
                )
            },
            dismissText = stringResource(Res.string.common_cancel),
            onDismiss = { deleteConfirmOpen = false },
            onDismissRequest = { deleteConfirmOpen = false },
        )
    }

    val pending = state.pendingSwitch
    if (pending != null) {
        AVBoxAlertDialog(
            title = stringResource(Res.string.dialog_source_disabled_title),
            summary = stringResource(Res.string.dialog_source_disabled_message, pending.item.name),
            confirmText = stringResource(Res.string.dialog_source_disabled_confirm),
            confirmWarning = true,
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
                    color = Md3Theme.colorScheme.surfaceContainer,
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
                                    style = Md3Theme.textStyles.footnote2,
                                    color = Md3Theme.colorScheme.onSurfaceContainerVariant,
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
    index: Int,
    position: SettingsCardPosition,
    item: SubscribeSource,
    subtitle: String,
    active: Boolean,
    disabled: Boolean,
    manageMode: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    // 配置行（纯规范版批 2 屏 07 + 第9条选A）：dns 图标
    // 容器（42、medium 圆角、primary/secondary/tertiary
    // container 三色轮换）、名称 + 摘要（站点数·同步
    // 时间，未同步回落 URL）、当前 check_circle primary、
    // 其余 chevron；管理多选保留 Checkbox。整行选中底
    // secondaryContainer。
    val highlighted = if (manageMode) selected else active
    val scheme = Md3Theme.colorScheme
    val disabledTagText = stringResource(Res.string.config_source_disabled_tag)
    SettingsCard(
        position = position,
        modifier = modifier,
        color = if (highlighted) scheme.secondaryContainer else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                // 单交互节点（㉒）：整行一个 Radio/Checkbox
                // 语义节点，勾选钮纯呈现（onClick=null）。
                .semantics(mergeDescendants = true) {
                    role = if (manageMode) Role.Checkbox else Role.RadioButton
                    this.selected = highlighted
                    if (disabled) stateDescription = disabledTagText
                }
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val (iconContainer, iconContent) = when (index % 3) {
                1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
                2 -> scheme.tertiaryContainer to scheme.onTertiaryContainer
                else -> scheme.primaryContainer to scheme.onPrimaryContainer
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconContainer, Md3Theme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Wlan),
                    contentDescription = null,
                    tint = iconContent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = configDisplayName(item.name, item.url),
                        style = Md3Theme.textStyles.titleMediumEmphasized,
                        // 禁用对比（㉒）：禁用行降到次级文字档
                        // （onSurfaceVariant，仍达可读对比），
                        // 不用 38% disabled 档糊成一片；禁用
                        // 识别另有 errorContainer 标签。
                        color = when {
                            disabled -> scheme.onSurfaceVariantSummary
                            highlighted -> scheme.onSecondaryContainer
                            else -> scheme.onSurfaceContainer
                        },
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
                    text = subtitle,
                    style = Md3Theme.textStyles.summary13,
                    color = if (highlighted && !disabled) {
                        scheme.onSecondaryContainer
                    } else {
                        scheme.onSurfaceContainerVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(16.dp))
            // 当前=check_circle primary、其余 chevron
            // （屏 07）；管理多选=Checkbox 纯呈现，点击/
            // 长按全在整行（见上单交互节点）。
            if (manageMode) {
                Checkbox(
                    state = if (selected) ToggleableState.On else ToggleableState.Off,
                    onClick = null,
                )
            } else if (active) {
                Icon(
                    painter = rememberSymbolPainter(
                        Md3Icons.Symbol.CheckCircle,
                    ),
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Icon(
                    painter = rememberSymbolPainter(
                        Md3Icons.Symbol.ChevronForward,
                    ),
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun DisabledSourceTag() {
    Text(
        text = stringResource(Res.string.config_source_disabled_tag),
        style = Md3Theme.textStyles.labelSmall,
        color = Md3Theme.colorScheme.onErrorContainer,
        modifier = Modifier
            .background(Md3Theme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

/**
 * 订阅链接校验（设置27条⑮）：scheme:// 非空（http/https/
 * clan/content/file 等本地源形态一并放行）或绝对路径；
 * 空白/控制字符/无 scheme 的裸文本判无效。宿主 commitAdd
 * 原无校验，保存前在此拦截。
 */
private fun isValidSubscribeUrl(raw: String): Boolean {
    val url = raw.trim()
    if (url.isEmpty() || url.any { it.isWhitespace() || it.isISOControl() }) return false
    if (url.startsWith("/")) return url.length > 1
    val scheme = url.substringBefore("://", missingDelimiterValue = "")
    if (scheme.isEmpty() || !scheme.first().isLetter() ||
        !scheme.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }
    ) {
        return false
    }
    val rest = url.substringAfter("://")
    return rest.isNotEmpty() && !rest.startsWith("/")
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
    var name by remember(initialName, initialUrl) { mutableStateOf(initialName) }
    var url by remember(initialName, initialUrl) { mutableStateOf(initialUrl) }
    val urlValid = isValidSubscribeUrl(url)
    val urlError = if (url.isNotBlank() && !urlValid) {
        stringResource(Res.string.thunder_error_invalid_url)
    } else {
        null
    }
    // 链接首位自动聚焦（配置管理批）：流程先粘链接，
    // Next 到名字（可选），Done 合法即保存。
    val urlFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val nameFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { urlFocus.requestFocus() }
    AVBoxAlertDialog(
        title = title,
        confirmText = stringResource(Res.string.common_save),
        onConfirm = { onSave(name.trim(), url.trim()) },
        confirmEnabled = urlValid,
        dismissText = stringResource(Res.string.common_cancel),
        onDismiss = onDismiss,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsTextFieldRow(
                label = stringResource(Res.string.config_field_url),
                value = url,
                onValueChange = { url = it },
                // 保存置灰说明：空链接 helper 明示原因，
                // 无效红字，合法后保存转 primary（footer 真源）。
                placeholder = when {
                    url.isBlank() -> stringResource(Res.string.config_url_save_hint)
                    urlSupportingText.isNotEmpty() -> urlSupportingText
                    else -> null
                },
                errorText = urlError,
                clearable = true,
                containerColor = Md3Theme.colorScheme.surfaceContainer,
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
                onKeyboardAction =
                    androidx.compose.foundation.text.input.KeyboardActionHandler {
                        nameFocus.requestFocus()
                    },
                focusRequester = urlFocus,
            )
            Spacer(Modifier.height(12.dp))
            SettingsTextFieldRow(
                label = stringResource(Res.string.config_field_name_optional),
                value = name,
                onValueChange = { name = it },
                clearable = true,
                containerColor = Md3Theme.colorScheme.surfaceContainer,
                imeAction = ImeAction.Done,
                onKeyboardAction =
                    androidx.compose.foundation.text.input.KeyboardActionHandler {
                        if (urlValid) onSave(name.trim(), url.trim())
                    },
                focusRequester = nameFocus,
            )
            Spacer(Modifier.height(16.dp))
            // 文件夹 tonal 带标签钮（不再无标签圆钮独行）。
            Button(
                onClick = {
                    onPickFile { pickedName, pickedApi ->
                        url = pickedApi
                        if (name.isBlank()) name = pickedName
                    }
                },
                minHeight = 48.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Folder),
                    contentDescription = null,
                    tint = Md3Theme.colorScheme.onSecondaryVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.config_pick_local),
                    style = Md3Theme.textStyles.labelLarge,
                )
            }
        }
    }
}
