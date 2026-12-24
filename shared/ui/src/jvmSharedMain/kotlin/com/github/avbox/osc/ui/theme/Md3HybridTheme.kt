package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * MD3 Expressive 全规范地基（feat/md3ex 全规范批 1，2026-12-24）：
 * 原生 [MaterialExpressiveTheme] + [MotionScheme.expressive]（锁定
 * CMP 1.13.0-beta02 material3 实有此 API，javap 核过），组件形态/
 * 字阶/形状/动效全走规范；仅两项登记偏离：
 * 1. 混合配色：纯白/纯灰表面不带色调，主色 #0066FF 实心只用于
 *    主操作，选中容器 #E6EFFF，无 tertiary（tertiary 角色等同
 *    灰面）；深色主色 #4D94FF、选中容器 #1A2B4A、底 #0C0C0C、
 *    卡 #1C1C1E/#2C2C2E。色角色按 MD3 完整映射（inverse/fixed/
 *    dim/bright/tonal 五档全显式定义，不吃基线默认紫调），
 *    secondaryContainer 语义统一为选中容器（导航指示器/分段/
 *    chip 选中），通用填充面改读 surfaceContainer* 灰阶。
 * 2. 明暗分工：详情页恒深且不动、播放器恒深、其余浅深跟随
 *    （含纯黑档）。
 *
 * material3 走 Compose Multiplatform 自带 compose.material3，
 * 版本随锁定 CMP 1.13.0，不引 androidx BOM 版、不引 material-kolor
 * （历史上 material-kolor 与 Miuix utilities 冲突致启动闪退）。
 * 存量垫片读面 [com.github.avbox.osc.ui.md3.Md3Theme] 全部由
 * 本色板映射派生，不另存第二套色板。
 */

// fixed 角色不随明暗翻转：浅深两档同值（主色浅容器系/灰系）。
private val PrimaryFixed = Color(0xFFE6EFFF)
private val PrimaryFixedDim = Color(0xFFCCE0FF)
private val OnPrimaryFixed = Color(0xFF003D99)
private val OnPrimaryFixedVariant = Color(0xFF0052CC)
private val SecondaryFixed = Color(0xFFEEEEEE)
private val SecondaryFixedDim = Color(0xFFE0E0E0)
private val OnSecondaryFixed = Color(0xFF111111)
private val OnSecondaryFixedVariant = Color(0xFF666666)

private val Md3HybridLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF0066FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6EFFF),
    onPrimaryContainer = Color(0xFF003D99),
    inversePrimary = Color(0xFF4D94FF),
    secondary = Color(0xFF666666),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6EFFF),
    onSecondaryContainer = Color(0xFF003D99),
    tertiary = Color(0xFF666666),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEEEEEE),
    onTertiaryContainer = Color(0xFF111111),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF666666),
    surfaceTint = Color(0xFF0066FF),
    inverseSurface = Color(0xFF111111),
    inverseOnSurface = Color(0xFFF5F5F5),
    // tonal 五档白灰拉开：lowest/low/container/high/highest。
    surfaceDim = Color(0xFFE8E8E8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = Color(0xFFEEEEEE),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    primaryFixed = PrimaryFixed,
    primaryFixedDim = PrimaryFixedDim,
    onPrimaryFixed = OnPrimaryFixed,
    onPrimaryFixedVariant = OnPrimaryFixedVariant,
    secondaryFixed = SecondaryFixed,
    secondaryFixedDim = SecondaryFixedDim,
    onSecondaryFixed = OnSecondaryFixed,
    onSecondaryFixedVariant = OnSecondaryFixedVariant,
    tertiaryFixed = SecondaryFixed,
    tertiaryFixedDim = SecondaryFixedDim,
    onTertiaryFixed = OnSecondaryFixed,
    onTertiaryFixedVariant = OnSecondaryFixedVariant,
    outline = Color(0xFFB8B8B8),
    outlineVariant = Color(0xFFEEEEEE),
    error = Color(0xFFE94634),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDF6F4),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
)

private val Md3HybridDark: ColorScheme = darkColorScheme(
    primary = Color(0xFF4D94FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1A2B4A),
    onPrimaryContainer = Color(0xFF99C2FF),
    inversePrimary = Color(0xFF0066FF),
    secondary = Color(0xFFA0A0A0),
    onSecondary = Color(0xFF111111),
    secondaryContainer = Color(0xFF1A2B4A),
    onSecondaryContainer = Color(0xFF99C2FF),
    tertiary = Color(0xFFA0A0A0),
    onTertiary = Color(0xFF111111),
    tertiaryContainer = Color(0xFF2C2C2E),
    onTertiaryContainer = Color(0xFFF5F5F5),
    background = Color(0xFF0C0C0C),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF0C0C0C),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFFA0A0A0),
    surfaceTint = Color(0xFF4D94FF),
    inverseSurface = Color(0xFFF5F5F5),
    inverseOnSurface = Color(0xFF111111),
    // tonal 五档灰阶拉开：底 #0C0C0C、卡 #1C1C1E、嵌层 #2C2C2E。
    surfaceDim = Color(0xFF0C0C0C),
    surfaceBright = Color(0xFF2C2C2E),
    surfaceContainerLowest = Color(0xFF0C0C0C),
    surfaceContainerLow = Color(0xFF161618),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = Color(0xFF3A3A3C),
    primaryFixed = PrimaryFixed,
    primaryFixedDim = PrimaryFixedDim,
    onPrimaryFixed = OnPrimaryFixed,
    onPrimaryFixedVariant = OnPrimaryFixedVariant,
    secondaryFixed = SecondaryFixed,
    secondaryFixedDim = SecondaryFixedDim,
    onSecondaryFixed = OnSecondaryFixed,
    onSecondaryFixedVariant = OnSecondaryFixedVariant,
    tertiaryFixed = SecondaryFixed,
    tertiaryFixedDim = SecondaryFixedDim,
    onTertiaryFixed = OnSecondaryFixed,
    onTertiaryFixedVariant = OnSecondaryFixedVariant,
    outline = Color(0xFF5A5A5C),
    outlineVariant = Color(0xFF2C2C2E),
    error = Color(0xFFF12522),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF2E0603),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

// 纯黑深色：画布/卡面压黑，嵌层逐级微亮，其余同深色档
// （inverse/fixed/选中容器不随纯黑变化）。
private val Md3HybridPureBlack: ColorScheme = Md3HybridDark.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF1A1A1A),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF121212),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF000000),
    surfaceContainer = Color(0xFF000000),
    surfaceContainerHigh = Color(0xFF0B0B0B),
    surfaceContainerHighest = Color(0xFF121212),
    outline = Color(0xFF2C2C2E),
    outlineVariant = Color(0xFF1A1A1A),
)

fun md3HybridColorScheme(dark: Boolean, pureBlack: Boolean = false): ColorScheme =
    when {
        !dark -> Md3HybridLight
        pureBlack -> Md3HybridPureBlack
        else -> Md3HybridDark
    }

// MD3 Expressive 形状阶梯：4/8/12/16/20(increased)/28/32/48。
// 卡 extraLarge 28、按钮全圆（组件默认 morph），与效果图一致。
private val Md3HybridShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

// 字阶完整走 material3 规范默认（15 档 + 15 档 emphasized，
// 含 lineHeight/letterSpacing/字重）；唯一保留加强版
// displaySmall 40 Bold 大标题（173 定版，Expressive 语言保留），
// headlineMedium 回规范 28/36（顶栏大标题批 3 改读 display 档）。
private val Md3HybridTypography: Typography = Typography().copy(
    displaySmall = TextStyle(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
    ),
    displaySmallEmphasized = TextStyle(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
    ),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Md3HybridTheme(
    dark: Boolean,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = md3HybridColorScheme(dark, pureBlack),
        motionScheme = MotionScheme.expressive(),
        shapes = Md3HybridShapes,
        typography = Md3HybridTypography,
        content = content,
    )
}
