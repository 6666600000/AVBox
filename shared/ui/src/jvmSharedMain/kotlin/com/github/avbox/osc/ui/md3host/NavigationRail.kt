package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wide navigation rail 默认（全规范批 3，MD3 Expressive
 * wide rail：收起 80、展开 240、贴边 surfaceContainer）。
 * state 版重载/WideRailItem/RailToggleButton 死半已删
 * （残留全清第 2 批），现行唯一消费者是搜索左栏
 * 内容槽形态，条目行由调用方自组。
 */
object NavigationRailDefaults {
    val MinWidth: Dp = 80.dp
    val ExpandedWidth: Dp = 240.dp
    val VerticalPadding: Dp = 12.dp
    val HeaderSpacing: Dp = 12.dp

    @Composable
    @ReadOnlyComposable
    fun color(): Color = MaterialTheme.colorScheme.surfaceContainer
}

/**
 * Wide rail 核心（内容槽版）：宽度在收起/展开间以
 * Expressive spatial 动画，header 槽、内容纵滚、
 * systemBars insets。搜索左栏等自定义行走此形态。
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    header: @Composable (() -> Unit)? = null,
    color: Color = NavigationRailDefaults.color(),
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val width by animateDpAsState(
        targetValue = if (expanded) expandedWidth else minWidth,
        animationSpec = Md3Motion.defaultSpatial(),
        label = "wideRailWidth",
    )
    Column(
        modifier = modifier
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
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (header != null) {
            header()
            Spacer(modifier = Modifier.height(NavigationRailDefaults.HeaderSpacing))
        }
        content()
    }
}
