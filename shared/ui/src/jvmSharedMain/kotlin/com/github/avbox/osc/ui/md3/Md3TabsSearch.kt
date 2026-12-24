package com.github.avbox.osc.ui.md3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * TabRow / TabRowWithContour / SearchBar / InputField /
 * SearchClearButton / TextField 垫片。
 * 形态数值（混合版效果图）：分段高 44 全胶囊、选中浅容器
 * （primaryContainer）+ onPrimaryContainer 字；搜索栏高 56
 * 全胶囊。cornerRadius 参数保留签名面，分段有效半径取
 * max(传参, 高/2)，存量 17.5 的旧传参自动成胶囊。
 */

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
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: androidx.compose.foundation.Indication? = null,
) {
    val radius = maxOf(cornerRadius, height / 2)
    val state = listState ?: rememberLazyListState()
    LazyRow(
        state = state,
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(colors.backgroundColor, RoundedCornerShape(radius))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(tabs) { index, tab ->
            SegmentedTab(
                text = tab,
                selected = index == selectedTabIndex,
                colors = colors,
                contentAlignment = contentAlignment,
                interactionSource = interactionSource,
                indication = indication,
                modifier = Modifier
                    .widthIn(min = minWidth, max = maxWidth)
                    .height(height - 8.dp),
                onClick = { onTabSelected(index) },
            )
        }
    }
}

/** 带轨道的分段：等宽均分（记录/配置/搜索设置等少项分段）。 */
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
    itemSpacing: Dp = 5.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: androidx.compose.foundation.Indication? = null,
) {
    val radius = maxOf(cornerRadius, height / 2)
    Row(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(colors.backgroundColor, RoundedCornerShape(radius))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            SegmentedTab(
                text = tab,
                selected = index == selectedTabIndex,
                colors = colors,
                contentAlignment = contentAlignment,
                interactionSource = interactionSource,
                indication = indication,
                // 等宽均分是分段语义：maxWidth 只作签名面，
                // 不截断均分宽度（否则宽容器下轨道右侧留空）。
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = minWidth)
                    .height(height - 8.dp),
                onClick = { onTabSelected(index) },
            )
        }
    }
}

@Composable
private fun SegmentedTab(
    text: String,
    selected: Boolean,
    colors: TabRowColors,
    contentAlignment: Alignment,
    interactionSource: MutableInteractionSource?,
    indication: androidx.compose.foundation.Indication?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (selected) colors.selectedBackgroundColor else Color.Transparent,
                CircleShape,
            )
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = source,
                indication = indication ?: ripple(),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        contentAlignment = contentAlignment,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 加强版分段带勾：选中项前置对勾（MD3ex
            // SegmentedButton 选中形态），未选中不占位。
            if (selected) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Ok),
                    contentDescription = null,
                    tint = colors.selectedContentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = Md3Theme.textStyles.body2,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = if (selected) colors.selectedContentColor else colors.contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

object TabRowDefaults {
    /** 分段高 44（效果图定版）。 */
    val TabRowHeight = 44.dp
    val TabRowWithContourHeight = 44.dp
    val TabRowCornerRadius = 22.dp
    val TabRowWithContourCornerRadius = 22.dp
    val TabRowMinWidth = 76.dp
    val TabRowWithContourMinWidth = 62.dp
    val TabRowMaxWidth = 98.dp
    val TabRowWithContourMaxWidth = 84.dp

    /**
     * MD3 分段色：轨道 surfaceContainerHigh、未选中次级字、
     * 选中 primaryContainer 浅容器 + onPrimaryContainer 字
     * （混合版唯一选中档）。
     */
    @Composable
    fun tabRowColors(
        backgroundColor: Color = Md3Theme.colorScheme.surfaceContainerHigh,
        contentColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        selectedBackgroundColor: Color = Md3Theme.colorScheme.primaryContainer,
        selectedContentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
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
 * 展开内容区。展开/收起由 InputField 焦点驱动 onExpandedChange，
 * 本容器只呈现 expanded 状态；系统返回收起由宿主处理
 * （存量 SearchField 注释口径）。
 */
@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = SearchBarDefaults.InsideMargin,
    expanded: Boolean = false,
    outsideEndAction: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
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
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(content = content)
        }
    }
}

/**
 * 搜索输入体：56 高全胶囊，默认 leading 搜索字形、
 * trailing 未自定义且有 query 时默认清除钮。
 * color 传 Transparent 时面色透出宿主（玻璃/卡面）。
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
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val colors = Md3Theme.colorScheme
    val resolvedStyle = (textStyle ?: Md3Theme.textStyles.body1).copy(
        color = if (enabled) colors.onSurface else colors.disabledOnSurface,
    )
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SearchBarDefaults.InputFieldMinHeight)
            .onFocusChanged { focusState ->
                if (focusState.isFocused && !expanded) {
                    onExpandedChange(true)
                }
            },
        enabled = enabled,
        textStyle = resolvedStyle,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
        singleLine = true,
        cursorBrush = SolidColor(colors.primary),
        interactionSource = source,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color, CircleShape)
                    .heightIn(min = SearchBarDefaults.InputFieldMinHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.width(SearchBarDefaults.LeadingIconStartPadding))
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
                Spacer(modifier = Modifier.width(SearchBarDefaults.LeadingIconEndPadding))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty() && label.isNotEmpty()) {
                        Text(
                            text = label,
                            style = resolvedStyle,
                            color = colors.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    trailingIcon()
                } else if (query.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(SearchBarDefaults.TrailingIconStartPadding))
                    SearchClearButton(onClick = { onQueryChange("") })
                    Spacer(modifier = Modifier.width(SearchBarDefaults.TrailingIconEndPadding))
                } else {
                    Spacer(modifier = Modifier.width(SearchBarDefaults.TrailingIconEndPadding))
                }
            }
        },
    )
}

object SearchBarDefaults {
    val InsideMargin = DpSize(12.dp, 0.dp)

    /** 搜索栏高 56（效果图定版）。 */
    val InputFieldMinHeight = 56.dp
    val InputFieldFontSize = 16.sp
    val LeadingIconStartPadding = 16.dp
    val LeadingIconEndPadding = 8.dp
    val TrailingIconStartPadding = 8.dp
    val TrailingIconEndPadding = 16.dp
}

/** 清除钮：24dp 次级面圆底 + Close1 14dp（MD3 搜索清除形态）。 */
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
        containerColor = colors.surfaceContainerHighest,
        contentColor = colors.onSurfaceVariantSummary,
    ) {
        Icon(
            painter = rememberSymbolPainter(Md3Icons.Symbol.Close1),
            contentDescription = contentDescription,
            tint = colors.onSurfaceVariantSummary,
            modifier = Modifier.size(14.dp),
        )
    }
}

/**
 * 文本输入（state 版，存量主用）：MD3 filled 形态——
 * 次级面底、20 圆角、聚焦 2dp primary 边框、label 浮动小字
 * （useLabelAsPlaceholder 时只作占位）。insideMargin 为 DpSize
 * 横/纵内距。
 */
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
    textStyle: TextStyle = Md3Theme.textStyles.main,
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
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (enabled) {
                Md3Theme.colorScheme.onSurface
            } else {
                Md3Theme.colorScheme.disabledOnSurface
            },
        ),
        cursorBrush = cursorBrush,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = onTextLayout,
        interactionSource = source,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        scrollState = scrollState,
        decorator = TextFieldDecorator { innerTextField ->
            TextFieldChrome(
                label = label,
                isEmpty = state.text.isEmpty(),
                focused = focused,
                useLabelAsPlaceholder = useLabelAsPlaceholder,
                colors = colors,
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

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
    textStyle: TextStyle = Md3Theme.textStyles.main,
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
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (enabled) {
                Md3Theme.colorScheme.onSurface
            } else {
                Md3Theme.colorScheme.disabledOnSurface
            },
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = source,
        cursorBrush = cursorBrush,
        decorationBox = { innerTextField ->
            TextFieldChrome(
                label = label,
                isEmpty = value.text.isEmpty(),
                focused = focused,
                useLabelAsPlaceholder = useLabelAsPlaceholder,
                colors = colors,
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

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
    textStyle: TextStyle = Md3Theme.textStyles.main,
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
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (enabled) {
                Md3Theme.colorScheme.onSurface
            } else {
                Md3Theme.colorScheme.disabledOnSurface
            },
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = source,
        cursorBrush = cursorBrush,
        decorationBox = { innerTextField ->
            TextFieldChrome(
                label = label,
                isEmpty = value.isEmpty(),
                focused = focused,
                useLabelAsPlaceholder = useLabelAsPlaceholder,
                colors = colors,
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                innerTextField = innerTextField,
            )
        },
    )
}

@Composable
private fun TextFieldChrome(
    label: String,
    isEmpty: Boolean,
    focused: Boolean,
    useLabelAsPlaceholder: Boolean,
    colors: TextFieldColors,
    cornerRadius: Dp,
    insideMargin: DpSize,
    enabled: Boolean,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
    innerTextField: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val showFloatingLabel = label.isNotEmpty() && !useLabelAsPlaceholder && (focused || !isEmpty)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.backgroundColor, shape)
            .border(
                width = 2.dp,
                color = if (focused && enabled) colors.borderColor else Color.Transparent,
                shape = shape,
            )
            .padding(horizontal = insideMargin.width, vertical = insideMargin.height),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            if (showFloatingLabel) {
                Text(
                    text = label,
                    style = Md3Theme.textStyles.footnote1,
                    color = if (focused) colors.borderColor else colors.labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box {
                if (isEmpty && label.isNotEmpty() && !showFloatingLabel) {
                    Text(
                        text = label,
                        style = Md3Theme.textStyles.main,
                        color = colors.labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                innerTextField()
            }
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingIcon()
        }
    }
}

object TextFieldDefaults {
    val CornerRadius = 20.dp
    val InsideMargin = DpSize(16.dp, 16.dp)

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
