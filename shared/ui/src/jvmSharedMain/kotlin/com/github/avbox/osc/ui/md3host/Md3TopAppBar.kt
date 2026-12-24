package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 顶栏默认（全规范批 3，MD3 small top app bar：
 * 栏高 64、横距 16、钮触控 48，容器 tonal 实色）。 */
object Md3TopAppBarDefaults {
    val HorizontalPadding: Dp = 16.dp
    val ButtonSize: Dp = 48.dp
    val BandOverhang: Dp = 0.dp
    val BarHeight: Dp = 64.dp

    @Composable
    @ReadOnlyComposable
    fun buttonFill(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

    @Composable
    fun buttonMaterial(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainerHigh)

    @Composable
    @ReadOnlyComposable
    fun buttonStroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.SmallLight,
        dark = EdgeStrokes.SmallDark,
    )

    /** 顶栏色带 brush：容器色到透明的纵向渐变（内容滚入栏下时遮罩）。 */
    fun bandBrush(containerColor: Color): Brush = Brush.verticalGradient(
        colors = listOf(containerColor, containerColor.copy(alpha = 0f)),
    )
}

/**
 * 顶栏垫片：签名对位 rc06 `Md3TopAppBar`，material3
 * LargeTopAppBar 语义——64dp 栏行（navigationIcon/
 * actions 48dp 触控钮、titleLarge 标题随折叠淡入），[expandable]
 * 时大标题区随 [scrollBehavior] 折叠（heightOffsetLimit
 * 由大标题区实测高度回填），[subtitle] 在大标题下。
 * [bandBrush] 色带垫在栏体后（含 [bandOverhang] 下延），
 * [backgroundAlpha]/[titleAlpha] 由宿主滚动协调驱动。
 * 向子树提供 header context 供 TonalIconButton 继承钮面。
 * progressiveBlur/backdrop/titleBlurRadius 仅兼容参数，
 * tonal 实色不采样。
 */
@Composable
fun Md3TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    expandable: Boolean = true,
    progressiveBlur: Boolean = false,
    largeTitle: String = title,
    subtitle: String = "",
    scrollBehavior: ScrollBehavior? = null,
    bandBrush: Brush? = null,
    bandOverhang: Dp = Md3TopAppBarDefaults.BandOverhang,
    titleBlurRadius: Dp = 8.dp,
    style: TonalStyle = TonalDefaults.style(isDarkTheme()),
    material: TonalMaterial? = null,
    alpha: Float = 1f,
    buttonSize: Dp = Md3TopAppBarDefaults.ButtonSize,
    buttonShape: Shape? = null,
    fill: Color = Md3TopAppBarDefaults.buttonFill(),
    stroke: EdgeStroke? = Md3TopAppBarDefaults.buttonStroke(),
    buttonShadow: TonalShadow? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titleAlpha: () -> Float = { 1f },
    backgroundAlpha: Float = 1f,
    centerObstructionStart: Dp = Dp.Unspecified,
    // 折叠标题左对齐起点（设置精致化⑩，与大标题左 16 同线，
    // 不再居中跳位）；有返回钮时宿主传 16+钮宽+8。
    titleStartInset: Dp = 16.dp,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    Md3TopAppBarImpl(
        title = title,
        modifier = modifier,
        contentModifier = contentModifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        scrollBehavior = scrollBehavior,
        collapsedFractionOverride = null,
        bandBrush = bandBrush,
        bandOverhang = bandOverhang,
        style = style,
        material = material,
        alpha = alpha,
        buttonSize = buttonSize,
        fill = fill,
        stroke = stroke,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        titleAlpha = titleAlpha,
        backgroundAlpha = backgroundAlpha,
        centerObstructionStart = centerObstructionStart,
        titleStartInset = titleStartInset,
        navigationIcon = navigationIcon,
        actions = actions,
        bottomContent = bottomContent,
    )
}

/** isContentScrolled 版重载（对位 rc06 第二重载）：以动画折叠进度代替 scrollBehavior。 */
@Composable
fun Md3TopAppBar(
    title: String,
    isContentScrolled: Boolean,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    expandable: Boolean = true,
    progressiveBlur: Boolean = false,
    largeTitle: String = title,
    subtitle: String = "",
    bandBrush: Brush? = null,
    bandOverhang: Dp = Md3TopAppBarDefaults.BandOverhang,
    titleBlurRadius: Dp = 8.dp,
    style: TonalStyle = TonalDefaults.style(isDarkTheme()),
    material: TonalMaterial? = null,
    alpha: Float = 1f,
    buttonSize: Dp = Md3TopAppBarDefaults.ButtonSize,
    buttonShape: Shape? = null,
    fill: Color = Md3TopAppBarDefaults.buttonFill(),
    stroke: EdgeStroke? = Md3TopAppBarDefaults.buttonStroke(),
    buttonShadow: TonalShadow? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titleAlpha: () -> Float = { 1f },
    backgroundAlpha: Float = 1f,
    centerObstructionStart: Dp = Dp.Unspecified,
    titleStartInset: Dp = 16.dp,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    val collapsedFraction by animateFloatAsState(
        targetValue = if (isContentScrolled) 1f else 0f,
        animationSpec = Md3Motion.defaultSpatial(),
        label = "glassTopBarCollapsed",
    )
    Md3TopAppBarImpl(
        title = title,
        modifier = modifier,
        contentModifier = contentModifier,
        expandable = expandable,
        largeTitle = largeTitle,
        subtitle = subtitle,
        scrollBehavior = null,
        collapsedFractionOverride = collapsedFraction,
        bandBrush = bandBrush,
        bandOverhang = bandOverhang,
        style = style,
        material = material,
        alpha = alpha,
        buttonSize = buttonSize,
        fill = fill,
        stroke = stroke,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        titleAlpha = titleAlpha,
        backgroundAlpha = backgroundAlpha,
        centerObstructionStart = centerObstructionStart,
        titleStartInset = titleStartInset,
        navigationIcon = navigationIcon,
        actions = actions,
        bottomContent = bottomContent,
    )
}

@Composable
private fun Md3TopAppBarImpl(
    title: String,
    modifier: Modifier,
    contentModifier: Modifier,
    expandable: Boolean,
    largeTitle: String,
    subtitle: String,
    scrollBehavior: ScrollBehavior?,
    collapsedFractionOverride: Float?,
    bandBrush: Brush?,
    bandOverhang: Dp,
    style: TonalStyle,
    material: TonalMaterial?,
    alpha: Float,
    buttonSize: Dp,
    fill: Color,
    stroke: EdgeStroke?,
    defaultWindowInsetsPadding: Boolean,
    titleAlpha: () -> Float,
    backgroundAlpha: Float,
    centerObstructionStart: Dp,
    titleStartInset: Dp,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    bottomContent: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    var largeTitleHeightPx by remember { mutableStateOf(0f) }
    val state = scrollBehavior?.state
    if (state != null && expandable && largeTitleHeightPx > 0f) {
        SideEffect {
            state.heightOffsetLimit = -largeTitleHeightPx
        }
    }
    val collapsedFraction = when {
        collapsedFractionOverride != null -> collapsedFractionOverride
        !expandable -> 1f
        state != null && largeTitleHeightPx > 0f ->
            (-state.heightOffset / largeTitleHeightPx).coerceIn(0f, 1f)
        else -> 0f
    }
    val largeTitleVisibleHeight = if (expandable) {
        with(density) {
            (largeTitleHeightPx * (1f - collapsedFraction)).toDp()
        }
    } else {
        0.dp
    }
    val headerContext = remember(fill, stroke, buttonSize, style, material) {
        TopBarHeaderContext(
            fill = fill,
            stroke = stroke,
            size = buttonSize,
            style = style,
            material = material,
        )
    }
    // 折叠实底 surface（设置精致化⑩）：渐变色带透字与
    // scrolledContainer 灰档一并退役，底描边随折叠淡入。
    val scrolledContainer = MaterialTheme.colorScheme.surface
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (bandBrush == null) {
                    Modifier.background(
                        scrolledContainer.copy(
                            alpha = scrolledContainer.alpha * backgroundAlpha.coerceIn(0f, 1f),
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .graphicsLayer { this.alpha = alpha.coerceIn(0f, 1f) },
    ) {
        // 色带背景：栏体 + overhang 下延，滚入内容渐隐遮罩。
        if (bandBrush != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .layout { measurable, constraints ->
                        val overhangPx = bandOverhang.roundToPx()
                        val placeable = measurable.measure(
                            constraints.copy(
                                maxHeight = constraints.maxHeight + overhangPx,
                            ),
                        )
                        layout(placeable.width, constraints.maxHeight) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                    .graphicsLayer { this.alpha = backgroundAlpha.coerceIn(0f, 1f) }
                    .background(bandBrush),
            )
        }
        Column(
            modifier = contentModifier
                .fillMaxWidth()
                .then(
                    if (defaultWindowInsetsPadding) {
                        Modifier.windowInsetsPadding(
                            WindowInsets.statusBars
                                .union(WindowInsets.displayCutout)
                                .union(WindowInsets.navigationBars),
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            CompositionLocalProvider(
                LocalTopBarHeaderContext provides headerContext,
                LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            ) {
                // 紧凑栏行：左 navigationIcon、居中小标题、右 actions。
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Md3TopAppBarDefaults.BarHeight),
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = Md3TopAppBarDefaults.HorizontalPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        navigationIcon()
                    }
                    val obstructionPadding =
                        if (centerObstructionStart == Dp.Unspecified) {
                            0.dp
                        } else {
                            centerObstructionStart
                        }
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(
                                start = titleStartInset + obstructionPadding,
                                end = 16.dp,
                            )
                            .graphicsLayer {
                                this.alpha =
                                    (collapsedFraction * titleAlpha()).coerceIn(0f, 1f)
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = Md3TopAppBarDefaults.HorizontalPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        actions()
                    }
                }
                // 大标题区：高度随折叠进度收起，内容上移淡出。
                if (expandable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (largeTitleHeightPx > 0f) {
                                    Modifier.height(largeTitleVisibleHeight)
                                } else {
                                    Modifier.graphicsLayer { this.alpha = 0f }
                                },
                            )
                            .clipToBounds(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged {
                                    if (it.height > 0) {
                                        largeTitleHeightPx = it.height.toFloat()
                                    }
                                }
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 4.dp,
                                    bottom = 12.dp,
                                )
                                .graphicsLayer {
                                    translationY =
                                        -largeTitleHeightPx * collapsedFraction * 0.5f
                                    this.alpha = (1f - collapsedFraction).coerceIn(0f, 1f)
                                },
                        ) {
                            Text(
                                text = largeTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subtitle.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                bottomContent()
            }
        }
        // 折叠底描边 1dp outlineVariant，随折叠进度淡入（⑩）。
        if (bandBrush == null && collapsedFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = collapsedFraction.coerceIn(0f, 1f),
                        ),
                    ),
            )
        }
    }
}
