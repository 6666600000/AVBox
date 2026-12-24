package com.github.avbox.osc.ui.md3glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 玻璃材质垫片类型：签名形态对位 miuix-material，但实现
 * tonal 实色化——不采样 backdrop、不做 shader 模糊，材质只
 * 携带实色容器色与明暗档。恒深面经 PuredThinGlassDark /
 * style(true) / forTheme(isDark=true) 取深色 tonal，不随
 * 应用浅色主题洗白（播放器/详情沉浸调用点口径）。
 */
@Immutable
data class GlassStyle(
    val isDark: Boolean = false,
)

@Immutable
data class GlassMaterial(
    /** 实色容器色；Unspecified 时由组件按主题 tonal 角色取色。 */
    val containerColor: Color = Color.Unspecified,
    val isDark: Boolean = false,
    val blurRadius: Dp = 0.dp,
)

@Immutable
data class EdgeLightSource(
    val x: Float,
    val y: Float,
    val z: Float,
    val color: Color = Color.White,
    val intensity: Float = 1f,
)

enum class EdgePeak {
    Vertical,
    Horizontal,
}

/** 描边垫片：只保留宽度与颜色（实色 hairline），光源参数仅签名兼容。 */
@Immutable
data class EdgeStroke(
    val width: Dp,
    val bevel: Dp,
    val color: Color,
    val primary: EdgeLightSource,
    val secondary: EdgeLightSource,
    val peak: EdgePeak = EdgePeak.Vertical,
)

@Immutable
data class GlassShadow(
    val color: Color,
    val offsetX: Float,
    val offsetY: Float,
    val radius: Float,
    val dispersion: Float,
)

object GlassShadows {
    private val Black = Color(0f, 0f, 0f, 0.05f)

    @Stable
    val Low: GlassShadow = GlassShadow(Black, 0f, 0f, 44f, 0.5f)

    @Stable
    val Regular: GlassShadow = GlassShadow(Black, 0f, 2f, 64f, 0.5f)

    @Stable
    val High: GlassShadow = GlassShadow(Black, 0f, 4f, 80f, 0.5f)

    @Stable
    val ExtraHigh: GlassShadow = GlassShadow(Black, 0f, 70f, 96f, 0.5f)

    @Stable
    val Float: GlassShadow = GlassShadow(Black, 0f, 0f, 24f, 0.5f)
}

/** 玻璃全局默认（数值对位 rc06 GlassDefaults）。 */
object GlassDefaults {
    val CornerRadius: Dp = 24.dp
    val Smoothing: Float = 1f
    val SourceDensity: Float = 3f
    val NoiseCoefficient: Float = 0.0045f
    val Overspill: Float = 3f

    /** 默认档（浅色低光档的 tonal 等价：跟随主题取色）。 */
    val Style: GlassStyle = GlassStyle(isDark = false)

    @Stable
    fun style(isDark: Boolean): GlassStyle = GlassStyle(isDark = isDark)
}

private fun edgeStroke(color: Color, primaryAlpha: Float, secondaryAlpha: Float): EdgeStroke =
    EdgeStroke(
        width = 0.8.dp,
        bevel = 1.2.dp,
        color = color,
        primary = EdgeLightSource(0.2f, 0.5f, 0f, Color(1f, 1f, 1f, primaryAlpha)),
        secondary = EdgeLightSource(0.7f, 0.8f, 0f, Color(1f, 1f, 1f, secondaryAlpha)),
    )

/** 描边档位（数值对位 rc06 GlassEdgeStrokes；渲染为实色 hairline）。 */
object GlassEdgeStrokes {
    @Stable
    val BigLight: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.1f), 0.6f, 0.05f)

    @Stable
    val MiddleLight: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.1f), 0.5f, 0.3f)

    @Stable
    val SmallLight: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.05f), 0.6f, 0.35f)

    @Stable
    val BigDark: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.1f), 0.4f, 0.01f)

    @Stable
    val MiddleDark: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.1f), 0.4f, 0.2f)

    @Stable
    val SmallDark: EdgeStroke = edgeStroke(Color(1f, 1f, 1f, 0.05f), 0.6f, 0.25f)

    @Stable
    fun forTheme(
        isDark: Boolean,
        light: EdgeStroke = MiddleLight,
        dark: EdgeStroke = MiddleDark,
    ): EdgeStroke = if (isDark) dark else light
}

/**
 * 材质档位：容器色取 MD3ex 混合版 tonal 值（浅 surfaceContainer
 * #F5F5F5 / 深 #1C1C1E，与 Md3HybridTheme 同源），恒深面
 * 直取 Dark 档。组件 Defaults 的 material() 在组合期以当前
 * MaterialTheme 角色覆写容器色，种子/纯黑档随主题走。
 */
object GlassMaterials {
    @Stable
    val PuredThinGlassLight: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val PuredThinGlassDark: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val PopupViewGlassLight: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val PopupViewGlassDark: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val DialogGlassLight: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFFFFFFFF), isDark = false)

    @Stable
    val DialogGlassDark: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val ActionBarMaskLight: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val ActionBarMaskDark: GlassMaterial =
        GlassMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    fun forTheme(isDark: Boolean, light: GlassMaterial, dark: GlassMaterial): GlassMaterial =
        if (isDark) dark else light

    @Stable
    fun puredThinGlass(isDark: Boolean): GlassMaterial =
        forTheme(isDark, PuredThinGlassLight, PuredThinGlassDark)

    @Stable
    fun popupViewGlass(isDark: Boolean): GlassMaterial =
        forTheme(isDark, PopupViewGlassLight, PopupViewGlassDark)

    @Stable
    fun dialogGlass(isDark: Boolean): GlassMaterial =
        forTheme(isDark, DialogGlassLight, DialogGlassDark)

    @Stable
    fun actionBarMask(isDark: Boolean): GlassMaterial =
        forTheme(isDark, ActionBarMaskLight, ActionBarMaskDark)
}

/** 当前主题 tonal 材质（容器色读 MaterialTheme.colorScheme）。 */
@Composable
@ReadOnlyComposable
internal fun tonalMaterial(containerColor: Color): GlassMaterial =
    GlassMaterial(containerColor = containerColor, isDark = isDarkTheme())

/**
 * 玻璃圆角形状：CornerBasedShape 四角（smoothing 仅签名
 * 兼容，渲染为普通圆角；胶囊传大值按短边收口同 RoundedCornerShape）。
 */
@Stable
class GlassShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    val smoothing: Float = 1f,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): GlassShape = GlassShape(topStart, topEnd, bottomEnd, bottomStart, smoothing)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        val maxRadius = size.minDimension / 2f
        fun corner(radius: Float): CornerRadius {
            val clamped = radius.coerceIn(0f, maxRadius)
            return CornerRadius(clamped, clamped)
        }
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                topLeftCornerRadius = corner(
                    if (layoutDirection == LayoutDirection.Ltr) topStart else topEnd,
                ),
                topRightCornerRadius = corner(
                    if (layoutDirection == LayoutDirection.Ltr) topEnd else topStart,
                ),
                bottomRightCornerRadius = corner(
                    if (layoutDirection == LayoutDirection.Ltr) bottomEnd else bottomStart,
                ),
                bottomLeftCornerRadius = corner(
                    if (layoutDirection == LayoutDirection.Ltr) bottomStart else bottomEnd,
                ),
            ),
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }
}

@Stable
fun GlassShape(cornerRadius: Dp, smoothing: Float = GlassDefaults.Smoothing): GlassShape =
    GlassShape(
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        smoothing,
    )

@Stable
fun GlassShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    smoothing: Float = GlassDefaults.Smoothing,
): GlassShape = GlassShape(
    CornerSize(topStart),
    CornerSize(topEnd),
    CornerSize(bottomEnd),
    CornerSize(bottomStart),
    smoothing,
)

/**
 * 无 runtime shader 采样：恒 false。宿主 BottomSheet 以此
 * 判定容器色走 tonal 实色档而非采样底，口径不变。
 */
@Stable
fun isRuntimeShaderSupported(): Boolean = false

/**
 * 玻璃面修饰符垫片：tonal 实色填充 + hairline 描边 + 柔影，
 * 不采样 [backdrop]。填充优先级：调用方 [fallback]（存量
 * 调用点已传 clip+实色底，如播放恒深 surfaceContainer、
 * 顶栏 fallbackColor）> [material] 容器色 > 深/浅 tonal 常量
 * （按 style.isDark；非组合函数读不到 MaterialTheme，
 * 主题色由 Defaults.material() 在组合期捕获进材质）。
 * [alpha] 作用于填充与描边；[shadow] 为 null 时无影
 * （GlassTopBar shadow=false 档）；[shading] 无采样面可
 * 着色，忽略。
 */
@Stable
fun Modifier.glassPanel(
    backdrop: Backdrop?,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    material: GlassMaterial? = null,
    stroke: EdgeStroke? = null,
    shadow: GlassShadow? = GlassShadows.Regular,
    shading: Boolean = true,
    fallback: Modifier? = null,
): Modifier {
    val fill = when {
        material != null && material.containerColor != Color.Unspecified ->
            material.containerColor

        style.isDark || material?.isDark == true -> Color(0xFF1C1C1E)
        else -> Color(0xFFF5F5F5)
    }
    var result: Modifier = this
    if (shadow != null) {
        result = result.shadow(
            elevation = (shadow.radius / 8f).dp.coerceIn(0.dp, 12.dp),
            shape = shape,
            clip = false,
            ambientColor = shadow.color,
            spotColor = shadow.color,
        )
    }
    result = if (fallback != null) {
        result.then(fallback)
    } else {
        result
            .clip(shape)
            .background(fill.copy(alpha = fill.alpha * alpha.coerceIn(0f, 1f)))
    }
    if (stroke != null) {
        result = result.border(
            width = stroke.width,
            color = stroke.color.copy(alpha = stroke.color.alpha * alpha.coerceIn(0f, 1f)),
            shape = shape,
        )
    }
    return result
}

/** [glassPanel] 的描边 lambda 版（签名对位 rc06 第二重载）。 */
@Stable
fun Modifier.glassPanel(
    backdrop: Backdrop?,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    material: GlassMaterial? = null,
    stroke: () -> EdgeStroke?,
    shadow: GlassShadow? = GlassShadows.Regular,
    shading: Boolean = true,
    fallback: Modifier? = null,
): Modifier = glassPanel(
    backdrop = backdrop,
    shape = shape,
    style = style,
    alpha = alpha,
    material = material,
    stroke = stroke(),
    shadow = shadow,
    shading = shading,
    fallback = fallback,
)

/** 当前主题的玻璃容器 tonal 色（surfaceContainer）。 */
@Composable
@ReadOnlyComposable
internal fun glassContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceContainer

/** 当前主题的玻璃按钮 tonal 色（secondaryContainer）。 */
@Composable
@ReadOnlyComposable
internal fun glassButtonColor(): Color =
    MaterialTheme.colorScheme.secondaryContainer
