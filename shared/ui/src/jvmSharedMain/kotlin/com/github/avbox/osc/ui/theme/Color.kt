package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val ColorScheme.cardContainer: Color
    get() = surfaceBright

val SuccessGreen: Color = Color(0xFF4CAF50)

fun ColorScheme.toPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainer = Color.Black,
    surfaceContainerLow = Color(0xFF060606),
    surfaceContainerHigh = Color(0xFF0B0B0B),
    surfaceContainerHighest = Color(0xFF121212),
    surfaceBright = Color(0xFF141414),
    surfaceVariant = Color(0xFF1A1A1A),
    surfaceTint = Color.Black,
)

/**
 * 筛选 chip 统一配色（MD3 FilterChip 规范）：选中 primary/onPrimary，
 * 未选透明容器 + onSurfaceVariant 标签，描边见 [filterChipBorder]。
 * [containerColor] 仅在调用方确需非透明未选容器时传入。
 */
@Composable
fun ColorScheme.filterChipColors(containerColor: Color? = null): SelectableChipColors =
    FilterChipDefaults.filterChipColors(
        containerColor = containerColor ?: Color.Transparent,
        labelColor = onSurfaceVariant,
        selectedContainerColor = primary,
        selectedLabelColor = onPrimary,
    )

/** 筛选 chip 描边：未选 outline，选中无描边（透明占位保持尺寸不变）。 */
@Composable
fun ColorScheme.filterChipBorder(selected: Boolean): BorderStroke =
    BorderStroke(1.dp, if (selected) Color.Transparent else outline)
