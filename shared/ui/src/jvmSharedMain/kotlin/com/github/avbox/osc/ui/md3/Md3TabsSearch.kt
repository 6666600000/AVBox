package com.github.avbox.osc.ui.md3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.OutlinedTextField as M3OutlinedTextField
import androidx.compose.material3.SearchBarDefaults as M3SearchBarDefaults
import androidx.compose.material3.SegmentedButton as M3SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults as M3SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow as M3SingleChoiceSegmentedButtonRow
import androidx.compose.material3.TextField as M3TextField
import androidx.compose.material3.TextFieldDefaults as M3TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

@OptIn(ExperimentalMaterial3Api::class)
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
    val segmentedColors = M3SegmentedButtonDefaults.colors(
        activeContainerColor = colors.selectedBackgroundColor,
        activeContentColor = colors.selectedContentColor,
        activeBorderColor = Md3Theme.colorScheme.outline,
        inactiveContainerColor = colors.backgroundColor,
        inactiveContentColor = colors.contentColor,
        inactiveBorderColor = Md3Theme.colorScheme.outline,
    )
    M3SingleChoiceSegmentedButtonRow(modifier = modifier.height(height)) {
        tabs.forEachIndexed { index, tab ->
            M3SegmentedButton(
                selected = index == selectedTabIndex,
                onClick = { onTabSelected(index) },
                shape = M3SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                modifier = if (equalWidth) {
                    Modifier.weight(1f).widthIn(min = minWidth)
                } else {
                    Modifier.widthIn(min = minWidth, max = maxWidth)
                },
                colors = segmentedColors,
                border = M3SegmentedButtonDefaults.borderStroke(
                    color = Md3Theme.colorScheme.outline,
                ),
                interactionSource = interactionSource,
                // 选中带勾（加强版保留）；原生 ActiveIcon 占位
                // 防选中切换文字跳动。
                icon = {
                    M3SegmentedButtonDefaults.ActiveIcon()
                },
            ) {
                Text(
                    text = tab,
                    style = Md3Theme.textStyles.labelLarge,
                    color = if (index == selectedTabIndex) {
                        colors.selectedContentColor
                    } else {
                        colors.contentColor
                    },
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
    /** MD3 SegmentedButton 高 40。 */
    val TabRowHeight = 40.dp
    val TabRowWithContourHeight = 40.dp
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
            if (expanded && outsideEndAction != null) {
                Spacer(modifier = Modifier.width(8.dp))
                outsideEndAction()
            }
        }
        AnimatedVisibility(
            visible = expanded && showExpandedContent,
            enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) +
                fadeIn(animationSpec = motion.defaultEffectsSpec()),
            exit = shrinkVertically(animationSpec = motion.defaultSpatialSpec()) +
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
 * 搜索输入体：原生 SearchBarDefaults.InputField（栏高
 * A48 登记偏离 MD3 56，见 SearchBarDefaults 真源；
 * 全胶囊、surfaceContainer（① 与首页栏同档）、占位 15、
 * leading 22 图标）。
 * [color] 传 Transparent 时容器透明透出宿主面；其余值作
 * 容器色。trailing 未自定义且有 query 时默认清除钮（48 触控）。
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    color: Color = Md3Theme.colorScheme.surfaceContainer,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = Md3Theme.colorScheme
    M3SearchBarDefaults.InputField(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = onSearch,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        placeholder = if (label.isNotEmpty()) {
            {
                Text(
                    text = label,
                    style = Md3Theme.textStyles.bodyLarge.copy(fontSize = 15.sp),
                    color = colors.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            null
        },
        leadingIcon = leadingIcon ?: {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                contentDescription = null,
                tint = colors.onSurfaceVariantSummary,
                modifier = Modifier.size(22.dp),
            )
        },
        trailingIcon = trailingIcon ?: if (query.isNotEmpty()) {
            { SearchClearButton(onClick = { onQueryChange("") }) }
        } else {
            null
        },
        colors = M3SearchBarDefaults.inputFieldColors(
            focusedContainerColor = color,
            unfocusedContainerColor = color,
            disabledContainerColor = color,
        ),
        interactionSource = interactionSource,
    )
}

object SearchBarDefaults {
    val InsideMargin = DpSize(16.dp, 0.dp)

    /**
     * 搜索栏高真源 A48（2026-12-24 用户选定，登记偏离
     * MD3 SearchBar 56）：首页入口/搜索页/站点抽屉同高。
     * 钮面 40、图标 22、触控 48 恰满栏高。原生 InputField
     * 内部 min 56，调用方须 exact height 本值钳制（内部
     * heightIn min 被外层 max 约束收至 48），只改 min 无效。
     */
    val InputFieldMinHeight = 48.dp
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
    M3TextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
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
        interactionSource = interactionSource,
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
    M3TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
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
        interactionSource = interactionSource,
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
    M3TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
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
        interactionSource = interactionSource,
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
    focusedIndicatorColor = colors.borderColor,
    unfocusedIndicatorColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
    focusedLabelColor = colors.borderColor,
    unfocusedLabelColor = colors.labelColor,
    cursorColor = colors.borderColor,
)

object TextFieldDefaults {
    /** MD3 filled 顶部圆角 extraSmall 4（形态走原生 shape token）。 */
    val CornerRadius = 4.dp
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
