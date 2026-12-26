package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 三态/对话框异形徽标（纯规范版批 5，屏 03/04/26）：
 * MaterialShapes 实验 API 隔离本文件，签名按
 * material3 1.5.0 缓存 AAR 核对（Arch/Cookie9Sided
 * + toShape()）。颜色只读 MaterialTheme 角色。
 */

/** 空态拱形徽标 96（屏 03：Arch + primaryContainer）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArchStateBadge(
    icon: VariableSymbol,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    iconSize: Dp = 46.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialShapes.Arch.toShape())
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Cookie 异形徽标（屏 04 错误 96 / 屏 26 对话框 52）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CookieStateBadge(
    icon: VariableSymbol,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    iconSize: Dp = 46.dp,
    containerColor: Color = MaterialTheme.colorScheme.errorContainer,
    contentColor: Color = MaterialTheme.colorScheme.onErrorContainer,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialShapes.Cookie9Sided.toShape())
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

