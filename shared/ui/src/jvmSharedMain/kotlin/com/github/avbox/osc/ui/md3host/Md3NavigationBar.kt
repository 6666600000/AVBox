package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 导航项（对位 rc06 NavigationItem）。 */
data class NavigationItem(
    val icon: ImageVector,
    val label: String? = null,
    val contentDescription: String? = null,
    val badge: String? = null,
)

/** 底导航默认（全规范批 3，MD3 navigation bar：栏高 80、
 * 指示器 64x32 secondaryContainer、图标 24、标签
 * labelMedium 12/16；容器 surfaceContainer 与指示器
 * 选中容器拉开，指示器可见）。 */
object Md3NavigationBarDefaults {
    val Height: Dp = 80.dp
    val ActionSpacing: Dp = 12.dp
    val IconSize: Dp = 24.dp
    val SelectedIconSize: Dp = 24.dp
    val IndicatorWidth: Dp = 64.dp
    val IndicatorHeight: Dp = 32.dp
    val LabelSize: Float = 12f
    val LargeLabelSize: Float = 16f
    val ContentPaddingVertical: Dp = 12.dp
    val LabelSpacing: Dp = 4.dp
    val IndicatorPaddingVertical: Dp = 12.dp
    val ContentPaddingHorizontal: Dp = 8.dp
    val IndicatorOverhang: Dp = 0.dp
    val PressedAlpha: Float = 0.6f

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.surfaceContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorColor(): Color = MaterialTheme.colorScheme.secondaryContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorPressedColor(): Color =
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PressedAlpha)
}

/**
 * 浮动底导航垫片：签名对位 rc06 `Md3NavigationBar`，
 * material3 NavigationBar 语义（选中指示器 pill 滑动、
 * 图标+标签纵排、badge、Role.Tab 语义），容器 tonal
 * 实色胶囊。[trailingAction] 为胶囊外独立钮（搜索），
 * 间距 ActionSpacing。底部边距下限 24dp 与 navigationBars
 * inset 取大（同存量 NavMetrics 口径），横向避 cutout。
 * [visible]=false 下滑淡出且不可点。
 */
@Composable
fun Md3NavigationBar(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    defaultWindowInsetsPadding: Boolean = true,
    style: TonalStyle = TonalDefaults.style(isDarkTheme()),
    shape: Shape = RoundedCornerShape(999.dp),
    alpha: Float = 1f,
    visible: Boolean = true,
    stroke: EdgeStroke? = Md3NavigationBarDefaults.stroke(),
    shadow: TonalShadow? = TonalShadows.Regular,
    height: Dp = Md3NavigationBarDefaults.Height,
    material: TonalMaterial? = Md3NavigationBarDefaults.material(),
    indicatorColor: Color = Md3NavigationBarDefaults.indicatorColor(),
    indicatorPressedColor: Color = Md3NavigationBarDefaults.indicatorPressedColor(),
    selectedColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailingAction: @Composable (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    val navBottomInset = WindowInsets.navigationBars.getBottom(density)
    val bottomPadding = if (defaultWindowInsetsPadding) {
        maxOf(with(density) { navBottomInset.toDp() }, 24.dp)
    } else {
        0.dp
    }
    val containerColor = material?.containerColor
        ?.takeIf { it != Color.Unspecified }
        ?: MaterialTheme.colorScheme.surfaceContainer
    val visibilityProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = Md3Motion.navShowHide(),
        label = "glassNavBarVisible",
    )
    Row(
        modifier = modifier
            .then(
                if (defaultWindowInsetsPadding) {
                    Modifier.windowInsetsPadding(WindowInsets.displayCutout)
                } else {
                    Modifier
                },
            )
            .padding(bottom = bottomPadding)
            .graphicsLayer {
                this.alpha = (alpha * visibilityProgress).coerceIn(0f, 1f)
                translationY = (1f - visibilityProgress) * size.height
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .then(
                    if (shadow != null) {
                        Modifier.shadow(
                            elevation = (shadow.radius / 8f).coerceIn(0f, 12f).dp,
                            shape = shape,
                            clip = false,
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(shape)
                .background(containerColor)
                .then(
                    if (stroke != null) {
                        Modifier.border(stroke.width, stroke.color, shape)
                    } else {
                        Modifier
                    },
                ),
        ) {
            val itemCount = items.size.coerceAtLeast(1)
            val slotWidth = (maxWidth -
                Md3NavigationBarDefaults.ContentPaddingHorizontal * 2) / itemCount
            // 指示器 64x32 药丸居中于选中槽、压图标行
            // （标签在其下）；槽宽不足 64 时钳到槽宽。
            val indicatorWidth = minOf(
                Md3NavigationBarDefaults.IndicatorWidth,
                slotWidth,
            )
            val indicatorOffset by animateDpAsState(
                targetValue = Md3NavigationBarDefaults.ContentPaddingHorizontal +
                    slotWidth * selectedIndex.coerceIn(0, itemCount - 1) +
                    (slotWidth - indicatorWidth) / 2,
                animationSpec = Md3Motion.navIndicator(),
                label = "glassNavIndicator",
            )
            var pressedIndex by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(-1)
            }
            Box(
                modifier = Modifier
                    .offset(
                        x = indicatorOffset,
                        y = Md3NavigationBarDefaults.IndicatorPaddingVertical,
                    )
                    .width(indicatorWidth)
                    .height(Md3NavigationBarDefaults.IndicatorHeight)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (pressedIndex == selectedIndex) {
                            indicatorPressedColor
                        } else {
                            indicatorColor
                        },
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(
                        horizontal =
                            Md3NavigationBarDefaults.ContentPaddingHorizontal,
                    ),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val itemColor = if (selected) selectedColor else unselectedColor
                    val itemInteraction = remember { MutableInteractionSource() }
                    val itemPressed by itemInteraction.collectIsPressedAsState()
                    androidx.compose.runtime.LaunchedEffect(itemPressed) {
                        pressedIndex = if (itemPressed) index else -1
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = itemInteraction,
                                indication = ripple(),
                                enabled = visible,
                                onClick = { onSelect(index) },
                            )
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                                contentDescription =
                                    item.contentDescription ?: item.label.orEmpty()
                            }
                            .padding(
                                vertical =
                                    Md3NavigationBarDefaults.ContentPaddingVertical,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout
                            .Arrangement.Center,
                    ) {
                        if (item.badge != null) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor =
                                            MaterialTheme.colorScheme.error,
                                        contentColor =
                                            MaterialTheme.colorScheme.onError,
                                    ) {
                                        Text(text = item.badge)
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = itemColor,
                                    modifier = Modifier.size(
                                        if (selected) {
                                            Md3NavigationBarDefaults.SelectedIconSize
                                        } else {
                                            Md3NavigationBarDefaults.IconSize
                                        },
                                    ),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = itemColor,
                                modifier = Modifier.size(
                                    if (selected) {
                                        Md3NavigationBarDefaults.SelectedIconSize
                                    } else {
                                        Md3NavigationBarDefaults.IconSize
                                    },
                                ),
                            )
                        }
                        if (item.label != null) {
                            Spacer(
                                modifier = Modifier.height(
                                    Md3NavigationBarDefaults.LabelSpacing,
                                ),
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = itemColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        if (trailingAction != null) {
            Spacer(modifier = Modifier.width(Md3NavigationBarDefaults.ActionSpacing))
            trailingAction()
        }
    }
}
