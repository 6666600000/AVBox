package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 侧栏默认（数值对位 rc06 NavigationRailDefaults）。 */
object NavigationRailDefaults {
    val MinWidth: Dp = 80.dp
    val ExpandedWidth: Dp = 240.dp
    val VerticalPadding: Dp = 24.dp
    val HeaderSpacing: Dp = 24.dp
    val IconSize: Dp = 28.dp
    val IconTextSpacing: Dp = 4.dp
    val ItemVerticalPadding: Dp = 12.dp
    val LabelFontSize: Float = 12f

    @Composable
    @ReadOnlyComposable
    fun color(): Color = MaterialTheme.colorScheme.surface
}

enum class NavigationRailValue {
    Collapsed,
    Expanded,
}

/** 侧栏状态（对位 rc06 NavigationRailState）。 */
@Stable
class NavigationRailState(
    initialValue: NavigationRailValue = NavigationRailValue.Collapsed,
) {
    var currentValue by mutableStateOf(initialValue)
        internal set

    val isExpanded: Boolean
        get() = currentValue == NavigationRailValue.Expanded

    fun expand() {
        currentValue = NavigationRailValue.Expanded
    }

    fun collapse() {
        currentValue = NavigationRailValue.Collapsed
    }

    fun toggle() {
        currentValue = if (isExpanded) {
            NavigationRailValue.Collapsed
        } else {
            NavigationRailValue.Expanded
        }
    }

    companion object {
        val Saver: Saver<NavigationRailState, NavigationRailValue> = Saver(
            save = { it.currentValue },
            restore = { NavigationRailState(it) },
        )
    }
}

@Composable
fun rememberNavigationRailState(
    initialValue: NavigationRailValue = NavigationRailValue.Collapsed,
): NavigationRailState = rememberSaveable(
    saver = NavigationRailState.Saver,
) {
    NavigationRailState(initialValue)
}

/**
 * 侧栏垫片（expanded 版）：签名对位 rc06 `NavigationRail`，
 * material3 NavigationRail/WideNavigationRail 语义——
 * 宽度在 min/expanded 间动画、header 槽、内容纵滚、
 * 右侧分隔线、systemBars insets。存量 160dp 等宽用法
 * （登记偏离）原样成立。
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    header: @Composable (() -> Unit)? = null,
    color: Color = NavigationRailDefaults.color(),
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    val width by animateDpAsState(
        targetValue = if (expanded) expandedWidth else minWidth,
        animationSpec = GlassMotion.barExpand(),
        label = "navigationRailWidth",
    )
    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(width)
                .fillMaxHeight()
                .background(color)
                .then(
                    if (defaultWindowInsetsPadding) {
                        Modifier.windowInsetsPadding(WindowInsets.systemBars)
                    } else {
                        Modifier
                    },
                )
                .padding(vertical = NavigationRailDefaults.VerticalPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (header != null) {
                header()
                Spacer(modifier = Modifier.height(NavigationRailDefaults.HeaderSpacing))
            }
            content()
        }
        if (showDivider) {
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** 侧栏垫片（state 版）：toggle 钮在 header 上方，状态驱动展开。 */
@Composable
fun NavigationRail(
    state: NavigationRailState,
    modifier: Modifier = Modifier,
    header: @Composable (() -> Unit)? = null,
    color: Color = NavigationRailDefaults.color(),
    showDivider: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    NavigationRail(
        modifier = modifier,
        expanded = state.isExpanded,
        header = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { state.toggle() },
                    modifier = Modifier.background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        CircleShape,
                    ),
                ) {
                    Text(
                        text = if (state.isExpanded) "<" else ">",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                if (header != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    header()
                }
            }
        },
        color = color,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        minWidth = minWidth,
        expandedWidth = expandedWidth,
        content = content,
    )
}
