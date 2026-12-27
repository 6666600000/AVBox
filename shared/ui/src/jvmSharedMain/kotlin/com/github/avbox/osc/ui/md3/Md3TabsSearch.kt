package com.github.avbox.osc.ui.md3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider as M3HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.OutlinedTextField as M3OutlinedTextField
import androidx.compose.material3.TextField as M3TextField
import androidx.compose.material3.TextFieldDefaults as M3TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.ui.md3host.Md3Motion

/**
 * SegmentedButton / SearchBar / InputField / TextField 垫片
 * （全规范批 2）：分段走原生 SingleChoiceSegmentedButtonRow
 * （高 40、相邻共边 outline、无轨道、选中 secondaryContainer
 * + 勾、labelLarge），搜索输入走原生 SearchBarDefaults.InputField
 * （栏高 A48 真源钳制、surfaceContainerHigh、bodyLarge），文本输入走原生
 * filled TextField（+ outlined 变体），floating label/supporting/
 * error/state layer 全原生。存量签名保留，几何参数
 * （cornerRadius/itemSpacing/insideMargin 等）保留签名面，
 * 规范值优先于旧传参。
 */

/**
 * 分段 A（2026-12-25 用户拍板）：容器面轨道 h44 r22
 * 内距 4，选中内缩 pill h36 secondaryContainer、仅选中
 * 带勾（未选无勾占位），无描边共边。记录/配置/播放器
 * 参数同真源统一。
 */
@Composable
private fun SegmentedRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier,
    colors: TabRowColors,
    height: Dp,
    equalWidth: Boolean,
    minWidth: Dp,
    maxWidth: Dp,
    interactionSource: MutableInteractionSource?,
) {
    val trackColor = if (colors.backgroundColor == Color.Transparent) {
        Md3Theme.colorScheme.surfaceContainer
    } else {
        colors.backgroundColor
    }
    // 每项独立 interactionSource：存量单源全项共用会让
    // ripple/按压态全项同亮；调用方传源时仍尊重其源。
    val itemSources = remember(tabs.size) {
        List(tabs.size) { MutableInteractionSource() }
    }
    Row(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedTabIndex
            // 选中 pill/字色走 effects 过渡（颜色无过冲），
            // 勾出现/消失走 expand/shrink + fade，项宽
            // animateContentSize spatial 防跳宽。
            val pillColor by animateColorAsState(
                targetValue = if (selected) {
                    colors.selectedBackgroundColor
                } else {
                    Color.Transparent
                },
                animationSpec = Md3Motion.defaultEffects(),
                label = "segmentedPill",
            )
            val labelColor by animateColorAsState(
                targetValue = if (selected) {
                    colors.selectedContentColor
                } else {
                    colors.contentColor
                },
                animationSpec = Md3Motion.defaultEffects(),
                label = "segmentedLabel",
            )
            Row(
                modifier = Modifier
                    .then(
                        if (equalWidth) {
                            Modifier.weight(1f).widthIn(min = minWidth)
                        } else {
                            Modifier.widthIn(min = minWidth, max = maxWidth)
                        },
                    )
                    .fillMaxHeight()
                    .animateContentSize(
                        animationSpec = Md3Motion.defaultSpatial(),
                    )
                    .clip(RoundedCornerShape((height - 8.dp) / 2))
                    .background(pillColor)
                    .clickable(
                        interactionSource = interactionSource
                            ?: itemSources[index],
                        indication = ripple(),
                    ) { onTabSelected(index) }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(
                    visible = selected,
                    enter = expandHorizontally(
                        animationSpec = Md3Motion.defaultSpatial(),
                    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()),
                    exit = shrinkHorizontally(
                        animationSpec = Md3Motion.fastSpatial(),
                    ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = rememberSymbolPainter(
                                Md3Icons.Symbol.Check,
                            ),
                            contentDescription = null,
                            tint = labelColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Text(
                    text = tab,
                    style = Md3Theme.textStyles.labelLarge,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 可横滑分段（多项）：原生连接式分段 + 横向滚动。 */
@Composable
fun TabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors = TabRowDefaults.tabRowColors(),
    minWidth: Dp = TabRowDefaults.TabRowMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowMaxWidth,
    height: Dp = TabRowDefaults.TabRowHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowCornerRadius,
    itemSpacing: Dp = 0.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: androidx.compose.foundation.Indication? = null,
) {
    SegmentedRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier.horizontalScroll(rememberScrollState()),
        colors = colors,
        height = height,
        equalWidth = false,
        minWidth = minWidth,
        maxWidth = maxWidth,
        interactionSource = interactionSource,
    )
}

/** 等宽均分分段（记录/配置/搜索设置等少项分段）。 */
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: TabRowColors = TabRowDefaults.tabRowColors(),
    minWidth: Dp = TabRowDefaults.TabRowWithContourMinWidth,
    maxWidth: Dp = TabRowDefaults.TabRowWithContourMaxWidth,
    height: Dp = TabRowDefaults.TabRowWithContourHeight,
    cornerRadius: Dp = TabRowDefaults.TabRowWithContourCornerRadius,
    itemSpacing: Dp = 0.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: androidx.compose.foundation.Indication? = null,
) {
    SegmentedRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        colors = colors,
        height = height,
        equalWidth = true,
        minWidth = minWidth,
        maxWidth = maxWidth,
        interactionSource = interactionSource,
    )
}

object TabRowDefaults {
    /** 分段 A 轨道高 44（pill 36）。 */
    val TabRowHeight = 44.dp
    val TabRowWithContourHeight = 44.dp
    val TabRowCornerRadius = 20.dp
    val TabRowWithContourCornerRadius = 20.dp
    val TabRowMinWidth = 76.dp
    val TabRowWithContourMinWidth = 62.dp
    val TabRowMaxWidth = 160.dp
    val TabRowWithContourMaxWidth = 160.dp

    /**
     * MD3 分段色：未选中透明 + outline 共边、次级字；
     * 选中 secondaryContainer + onSecondaryContainer + 勾。
     * [backgroundColor] 为未选中容器（存量显式传轨道灰的
     * 调用点过渡保留，页面批次清零）。
     */
    @Composable
    fun tabRowColors(
        backgroundColor: Color = Color.Transparent,
        contentColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        selectedBackgroundColor: Color = Md3Theme.colorScheme.secondaryContainer,
        selectedContentColor: Color = Md3Theme.colorScheme.onSecondaryContainer,
    ): TabRowColors = remember(
        backgroundColor,
        contentColor,
        selectedBackgroundColor,
        selectedContentColor,
    ) {
        TabRowColors(
            backgroundColor = backgroundColor,
            contentColor = contentColor,
            selectedBackgroundColor = selectedBackgroundColor,
            selectedContentColor = selectedContentColor,
        )
    }
}

@Immutable
data class TabRowColors(
    val backgroundColor: Color,
    val contentColor: Color,
    val selectedBackgroundColor: Color,
    val selectedContentColor: Color,
)

/**
 * 搜索栏容器：inputField + 展开时 outsideEndAction（取消）+
 * 展开内容区（divider 分隔）。展开/收起由 InputField 焦点
 * 驱动 onExpandedChange；系统返回收起由宿主处理。
 * 全屏展开形变走原生 SearchBarState 的新接入在页面批次。
 */
@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = SearchBarDefaults.InsideMargin,
    expanded: Boolean = false,
    outsideEndAction: @Composable (() -> Unit)? = null,
    // false 时展开只显 outsideEndAction、不挂展开内容区：
    // 内容由宿主在栏下常驻单副本承接，避免展开槽与主体
    // 各一份同内容在切换动画期双绘重影（搜索页）。
    showExpandedContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    Column(modifier = modifier.padding(horizontal = insideMargin.width)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                inputField()
            }
            // 取消钮进出横向展开/收缩（spatial 入 default
            // / 出 fast）+ fade，搜索框宽度平滑让位不跳变。
            if (outsideEndAction != null) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandHorizontally(
                        animationSpec = motion.defaultSpatialSpec(),
                        expandFrom = Alignment.End,
                    ) + fadeIn(animationSpec = motion.defaultEffectsSpec()),
                    exit = shrinkHorizontally(
                        animationSpec = motion.fastSpatialSpec(),
                        shrinkTowards = Alignment.End,
                    ) + fadeOut(animationSpec = motion.fastEffectsSpec()),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(8.dp))
                        outsideEndAction()
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = expanded && showExpandedContent,
            enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) +
                fadeIn(animationSpec = motion.defaultEffectsSpec()),
            exit = shrinkVertically(animationSpec = motion.fastSpatialSpec()) +
                fadeOut(animationSpec = motion.fastEffectsSpec()),
        ) {
            Column {
                M3HorizontalDivider(
                    modifier = Modifier.padding(top = 8.dp),
                    color = Md3Theme.colorScheme.dividerLine,
                )
                Column(content = content)
            }
        }
    }
}

/**
 * 搜索输入体：官方 SearchBar 形态 token 自组胶囊
 * （BasicTextField 垂直居中）：容器恒 56、全胶囊、
 * surfaceContainerHigh、占位 bodyLarge、leading 24 图标。
 * 官方 SearchBarState 全屏展开未接入（偏差
 * D-SearchBar实现），展开/取消语义由宿主承接。
 * [color] 传 Transparent 时容器透明透出宿主面；其余值作
 * 容器色。trailing 未自定义且有 query 时默认清除钮（48 触控）。
 * 聚焦只上报展开（true），失焦不上报收起——主搜索提交先
 * clearFocus 再延迟收起，失焦报 false 会误触发取消清词。
 * 展开态系统返回由 SearchField 宿主承接（主搜索同取消）；
 * 抽屉/侧栏筛选不截获，返回归宿主。
 */
@Composable
fun InputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    enabled: Boolean = true,
    textStyle: TextStyle? = null,
    color: Color = Md3Theme.colorScheme.surfaceContainerHigh,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = Md3Theme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val source = interactionSource ?: remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SearchBarDefaults.InputFieldMinHeight)
            .clip(RoundedCornerShape(SearchBarDefaults.InputFieldMinHeight / 2))
            .background(color)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
            ) { focusRequester.requestFocus() }
            .padding(start = SearchBarDefaults.LeadingIconStartPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        } else {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                contentDescription = null,
                tint = colors.onSurfaceVariantSummary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty() && label.isNotEmpty()) {
                Text(
                    text = label,
                    style = Md3Theme.textStyles.bodyLarge,
                    color = colors.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { state ->
                        if (state.isFocused && !expanded) {
                            onExpandedChange(true)
                        }
                    },
                enabled = enabled,
                textStyle = (textStyle ?: Md3Theme.textStyles.bodyLarge.copy(
                    fontSize = SearchBarDefaults.InputFieldFontSize,
                )).copy(
                    color = if (enabled) {
                        colors.onSurface
                    } else {
                        colors.onSurfaceVariantSummary
                    },
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { onSearch(query) },
                ),
                singleLine = true,
                cursorBrush = SolidColor(colors.primary),
                interactionSource = source,
            )
        }
        when {
            trailingIcon != null -> trailingIcon()
            else -> {
                // 默认清除钮与尾距占位反向展开/收缩，
                // 输入区宽度平滑过渡不跳变。
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = expandHorizontally(
                        animationSpec = Md3Motion.defaultSpatial(),
                        expandFrom = Alignment.End,
                    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()),
                    exit = shrinkHorizontally(
                        animationSpec = Md3Motion.fastSpatial(),
                        shrinkTowards = Alignment.End,
                    ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
                ) {
                    SearchClearButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.padding(
                            end = SearchBarDefaults.TrailingIconEndPadding - 8.dp,
                        ),
                    )
                }
                AnimatedVisibility(
                    visible = query.isEmpty(),
                    enter = expandHorizontally(
                        animationSpec = Md3Motion.defaultSpatial(),
                        expandFrom = Alignment.End,
                    ),
                    exit = shrinkHorizontally(
                        animationSpec = Md3Motion.fastSpatial(),
                        shrinkTowards = Alignment.End,
                    ),
                ) {
                    Spacer(
                        modifier = Modifier.width(
                            SearchBarDefaults.TrailingIconEndPadding,
                        ),
                    )
                }
            }
        }
    }
}

object SearchBarDefaults {
    val InsideMargin = DpSize(16.dp, 0.dp)

    /**
     * 搜索栏高真源：官方 MD3 SearchBar 56（纯规范版批 2
     * 屏 05/14，旧 A48 偏离已删）：首页入口/搜索页/站点
     * 抽屉同高，图标 24、占位 bodyLarge、容器
     * surfaceContainerHigh。InputField 为 token 自组面
     * （官方 SearchBarState 全屏展开与搜索页单副本主体
     * 冲突，偏差 D-SearchBar实现登记），形态数值全官方。
     */
    val InputFieldMinHeight = 56.dp
    val InputFieldFontSize = 16.sp
    val LeadingIconStartPadding = 16.dp
    val LeadingIconEndPadding = 8.dp
    val TrailingIconStartPadding = 8.dp
    val TrailingIconEndPadding = 16.dp
}

/** 清除钮：48dp 触控 + 无面 Close 18dp（精致化⑬）。 */
@Composable
fun SearchClearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Clear",
) {
    val colors = Md3Theme.colorScheme
    CircleIconButton(
        onClick = onClick,
        contentDescription = contentDescription,
        modifier = modifier,
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentColor = colors.onSurfaceVariantSummary,
    ) {
        Icon(
            painter = rememberSymbolPainter(Md3Icons.Symbol.Close1),
            contentDescription = contentDescription,
            tint = colors.onSurfaceVariantSummary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * 文本输入（state 版，存量主用）：原生 MD3 filled TextField
 * （高 56、surfaceContainerHigh、底部 indicator、floating
 * label 动画、supporting/error 原生槽）。[useLabelAsPlaceholder]
 * 时 label 作 placeholder。[cornerRadius]/[insideMargin] 保留
 * 签名面，形态走规范 token。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = Md3Theme.textStyles.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = remember(colors.borderColor) { SolidColor(colors.borderColor) },
    outputTransformation: OutputTransformation? = null,
    scrollState: ScrollState = rememberScrollState(),
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    M3TextField(
        state = state,
        modifier = modifier.fillMaxWidth()
            .textFieldBorder(focused, isError, cornerRadius, colors.borderColor),
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        shape = RoundedCornerShape(cornerRadius),
        textStyle = textStyle,
        label = if (label.isNotEmpty() && !useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        placeholder = if (label.isNotEmpty() && useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = filledColors(colors),
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = onTextLayout,
        interactionSource = source,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    textStyle: TextStyle = Md3Theme.textStyles.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = remember(colors.borderColor) { SolidColor(colors.borderColor) },
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    M3TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth()
            .textFieldBorder(focused, isError, cornerRadius, colors.borderColor),
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        shape = RoundedCornerShape(cornerRadius),
        textStyle = textStyle,
        label = if (label.isNotEmpty() && !useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        placeholder = if (label.isNotEmpty() && useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = filledColors(colors),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = source,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    textStyle: TextStyle = Md3Theme.textStyles.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(colors.borderColor),
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    M3TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth()
            .textFieldBorder(focused, isError, cornerRadius, colors.borderColor),
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        shape = RoundedCornerShape(cornerRadius),
        textStyle = textStyle,
        label = if (label.isNotEmpty() && !useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        placeholder = if (label.isNotEmpty() && useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = filledColors(colors),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = source,
    )
}

/**
 * Outlined TextField（全规范批 2 新增变体）：原生 outlined
 * 形态（透明容器 + outline 边框 + floating label 切口）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutlinedTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    textStyle: TextStyle = Md3Theme.textStyles.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    scrollState: ScrollState = rememberScrollState(),
) {
    M3OutlinedTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        textStyle = textStyle,
        label = if (label.isNotEmpty() && !useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        placeholder = if (label.isNotEmpty() && useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        supportingText = supportingText?.let { { Text(text = it) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        interactionSource = interactionSource,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun filledColors(colors: TextFieldColors) = M3TextFieldDefaults.colors(
    focusedContainerColor = colors.backgroundColor,
    unfocusedContainerColor = colors.backgroundColor,
    disabledContainerColor = colors.backgroundColor,
    errorContainerColor = colors.backgroundColor,
    // 去指示线（配置管理批全站真源）：filled 直线穿 r16
    // 圆角，改全透明，聚焦靠外描边（见 textFieldBorder）。
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    errorIndicatorColor = Color.Transparent,
    focusedLabelColor = colors.borderColor,
    unfocusedLabelColor = colors.labelColor,
    errorLabelColor = Md3Theme.colorScheme.error,
    cursorColor = colors.borderColor,
    errorCursorColor = Md3Theme.colorScheme.error,
)

/** 输入框描边真源：聚焦 2dp primary、错误 2dp error、
 * 静止 1dp dividerLine，与 r16 全角同形。 */
@Composable
private fun Modifier.textFieldBorder(
    focused: Boolean,
    isError: Boolean,
    cornerRadius: Dp,
    borderColor: Color,
): Modifier {
    val scheme = Md3Theme.colorScheme
    return border(
        width = if (focused || isError) 2.dp else 1.dp,
        color = when {
            isError -> scheme.error
            focused -> borderColor
            else -> scheme.dividerLine
        },
        shape = RoundedCornerShape(cornerRadius),
    )
}

object TextFieldDefaults {
    /** 全角圆角 16（配置管理批：去指示线后四角同形）。 */
    val CornerRadius = 16.dp
    val InsideMargin = DpSize(16.dp, 8.dp)

    @Composable
    fun textFieldColors(
        backgroundColor: Color = Md3Theme.colorScheme.surfaceContainerHigh,
        labelColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        borderColor: Color = Md3Theme.colorScheme.primary,
    ): TextFieldColors = remember(backgroundColor, labelColor, borderColor) {
        TextFieldColors(
            backgroundColor = backgroundColor,
            labelColor = labelColor,
            borderColor = borderColor,
        )
    }
}

@Immutable
data class TextFieldColors(
    val backgroundColor: Color,
    val labelColor: Color,
    val borderColor: Color,
)
