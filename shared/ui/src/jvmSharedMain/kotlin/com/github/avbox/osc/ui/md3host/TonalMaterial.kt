package com.github.avbox.osc.ui.md3host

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
 * 携带实色容器色与明暗档。恒深面经 TonalDark /
 * style(true) / forTheme(isDark=true) 取深色 tonal，不随
 * 应用浅色主题洗白（播放器/详情沉浸调用点口径）。
 */
@Immutable
data class TonalStyle(
    val isDark: Boolean = false,
)

@Immutable
data class TonalMaterial(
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
data class TonalShadow(
    val color: Color,
    val offsetX: Float,
    val offsetY: Float,
    val radius: Float,
    val dispersion: Float,
)

object TonalShadows {
    private val Black = Color(0f, 0f, 0f, 0.05f)

    @Stable
    val Low: TonalShadow = TonalShadow(Black, 0f, 0f, 44f, 0.5f)

    @Stable
    val Regular: TonalShadow = TonalShadow(Black, 0f, 2f, 64f, 0.5f)

    @Stable
    val High: TonalShadow = TonalShadow(Black, 0f, 4f, 80f, 0.5f)

    @Stable
    val ExtraHigh: TonalShadow = TonalShadow(Black, 0f, 70f, 96f, 0.5f)

    @Stable
    val Float: TonalShadow = TonalShadow(Black, 0f, 0f, 24f, 0.5f)
}

/** 玻璃全局默认（数值对位 rc06 TonalDefaults）。 */
object TonalDefaults {
    val CornerRadius: Dp = 24.dp
    val Smoothing: Float = 1f
    val SourceDensity: Float = 3f
    val NoiseCoefficient: Float = 0.0045f
    val Overspill: Float = 3f

    /** 默认档（浅色低光档的 tonal 等价：跟随主题取色）。 */
    val Style: TonalStyle = TonalStyle(isDark = false)

    @Stable
    fun style(isDark: Boolean): TonalStyle = TonalStyle(isDark = isDark)
}

private fun edgeStroke(color: Color, primaryAlpha: Float, secondaryAlpha: Float): EdgeStroke =
    EdgeStroke(
        width = 0.8.dp,
        bevel = 1.2.dp,
        color = color,
        primary = EdgeLightSource(0.2f, 0.5f, 0f, Color(1f, 1f, 1f, primaryAlpha)),
        secondary = EdgeLightSource(0.7f, 0.8f, 0f, Color(1f, 1f, 1f, secondaryAlpha)),
    )

/** 描边档位（数值对位 rc06 EdgeStrokes；渲染为实色 hairline）。 */
object EdgeStrokes {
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
object TonalMaterials {
    @Stable
    val TonalLight: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val TonalDark: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val PopupTonalLight: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val PopupTonalDark: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val DialogTonalLight: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFFFFFFFF), isDark = false)

    @Stable
    val DialogTonalDark: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    val ActionBarMaskLight: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFFF5F5F5), isDark = false)

    @Stable
    val ActionBarMaskDark: TonalMaterial =
        TonalMaterial(containerColor = Color(0xFF1C1C1E), isDark = true)

    @Stable
    fun forTheme(isDark: Boolean, light: TonalMaterial, dark: TonalMaterial): TonalMaterial =
        if (isDark) dark else light

    @Stable
    fun tonalThin(isDark: Boolean): TonalMaterial =
        forTheme(isDark, TonalLight, TonalDark)

    @Stable
    fun popupTonal(isDark: Boolean): TonalMaterial =
        forTheme(isDark, PopupTonalLight, PopupTonalDark)

    @Stable
    fun dialogTonal(isDark: Boolean): TonalMaterial =
        forTheme(isDark, DialogTonalLight, DialogTonalDark)

    @Stable
    fun actionBarMask(isDark: Boolean): TonalMaterial =
        forTheme(isDark, ActionBarMaskLight, ActionBarMaskDark)
}

/** 当前主题 tonal 材质（容器色读 MaterialTheme.colorScheme）。 */
@Composable
@ReadOnlyComposable
internal fun tonalMaterial(containerColor: Color): TonalMaterial =
    TonalMaterial(containerColor = containerColor, isDark = isDarkTheme())

/**
 * 玻璃圆角形状：CornerBasedShape 四角（smoothing 仅签名
 * 兼容，渲染为普通圆角；胶囊传大值按短边收口同 RoundedCornerShape）。
 */
@Stable
class TonalShape(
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
    ): TonalShape = TonalShape(topStart, topEnd, bottomEnd, bottomStart, smoothing)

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
        if (other !is TonalShape) return false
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
fun TonalShape(cornerRadius: Dp, smoothing: Float = TonalDefaults.Smoothing): TonalShape =
    TonalShape(
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        CornerSize(cornerRadius),
        smoothing,
    )

@Stable
fun TonalShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    smoothing: Float = TonalDefaults.Smoothing,
): TonalShape = TonalShape(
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
 * （TonalTopBar shadow=false 档）；[shading] 无采样面可
 * 着色，忽略。
 */
@Stable
fun Modifier.tonalPanel(
    shape: TonalShape,
    style: TonalStyle = TonalDefaults.Style,
    alpha: Float = 1f,
    material: TonalMaterial? = null,
    stroke: EdgeStroke? = null,
    shadow: TonalShadow? = TonalShadows.Regular,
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

/** [tonalPanel] 的描边 lambda 版（签名对位 rc06 第二重载）。 */
@Stable
fun Modifier.tonalPanel(
    shape: TonalShape,
    style: TonalStyle = TonalDefaults.Style,
    alpha: Float = 1f,
    material: TonalMaterial? = null,
    stroke: () -> EdgeStroke?,
    shadow: TonalShadow? = TonalShadows.Regular,
    shading: Boolean = true,
    fallback: Modifier? = null,
): Modifier = tonalPanel(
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
internal fun tonalContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceContainer

/** 当前主题的玻璃按钮 tonal 色（surfaceContainerHigh 灰面；secondaryContainer 只作选中容器）。 */
@Composable
@ReadOnlyComposable
internal fun tonalButtonColor(): Color =
    MaterialTheme.colorScheme.surfaceContainerHigh
