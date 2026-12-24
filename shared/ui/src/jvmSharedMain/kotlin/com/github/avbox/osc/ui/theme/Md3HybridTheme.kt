package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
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
 * MD3 Expressive 混合版地基（feat/md3ex 第一批，用户 2026-12-23 定版、
 * 2026-12-24 确认按混合版开工）：组件形态走 MD3ex，配色不用完整
 * 颜色系统——纯白/纯灰表面不带色调，主色 #0066FF 实心只用于主操作，
 * 选中态只留一档浅容器 #E6EFFF，无 tertiary 第三色（tertiary 角色
 * 等同灰面）；深色主色提亮 #4D94FF、选中容器 #1A2B4A。
 * 规格真源 ~/workspace/md3-expressive-hybrid-spec.md（仓库外留档，
 * 数值在此落码）。
 *
 * material3 走 Compose Multiplatform 自带 compose.material3，
 * 版本随锁定 CMP 1.13.0，不引 androidx BOM 版、不引 material-kolor
 * （历史上 material-kolor 与 Miuix utilities 冲突致启动闪退，
 * 种子派生一律手写 token / 沿用 Miuix Monet 控制器）。
 * 过渡期与 Md3Theme 双层并存：存量组件继续读 Miuix 色板
 * （MiuixBridge 已同步换混合值），新 MD3 组件读 MaterialTheme；
 * 后续批次逐面换组件、最后摘 Miuix 依赖与玻璃引擎。
 */

private val Md3HybridLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF0066FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6EFFF),
    onPrimaryContainer = Color(0xFF003D99),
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
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F5F5),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = Color(0xFFEEEEEE),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    outline = Color(0xFFDCDCDC),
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
    surfaceContainerLowest = Color(0xFF0C0C0C),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = Color(0xFF3A3A3C),
    outline = Color(0xFF404040),
    outlineVariant = Color(0xFF2C2C2E),
    error = Color(0xFFF12522),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF2E0603),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

// 纯黑深色：画布/卡面压黑，嵌层逐级微亮，其余同深色档。
private val Md3HybridPureBlack: ColorScheme = Md3HybridDark.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF1A1A1A),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF000000),
    surfaceContainer = Color(0xFF000000),
    surfaceContainerHigh = Color(0xFF0B0B0B),
    surfaceContainerHighest = Color(0xFF121212),
    outline = Color(0xFF1A1A1A),
    outlineVariant = Color(0xFF1A1A1A),
)

fun md3HybridColorScheme(dark: Boolean, pureBlack: Boolean = false): ColorScheme =
    when {
        !dark -> Md3HybridLight
        pureBlack -> Md3HybridPureBlack
        else -> Md3HybridDark
    }

// MD3ex 大圆角：卡 extraLarge 28、按钮走全圆（组件默认），
// 与效果图 onebox-md3ex-full-v2 数值一致。
private val Md3HybridShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// 加强版字阶：display/headlineMedium 40 Bold（顶栏大标题
// 唯一读点 headlineMedium），其余档位保持 material3 默认。
private val Md3HybridTypography: Typography = Typography(
    displaySmall = TextStyle(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
    ),
)

@Composable
fun Md3HybridTheme(
    dark: Boolean,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = md3HybridColorScheme(dark, pureBlack),
        shapes = Md3HybridShapes,
        typography = Md3HybridTypography,
        content = content,
    )
}
