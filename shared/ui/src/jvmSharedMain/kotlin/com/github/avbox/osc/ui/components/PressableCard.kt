package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 海报/结果卡：官方 miuix [Card] 本体（squircle 圆角 +
 * 官方按压洗色 showIndication + 长按），不再自组
 * Surface + combinedClickable。卡面透明，海报图自带底色；
 * 内容仍以 BoxScope 承接叠加层（渐变/标题/徽标）。
 */
@Composable
fun PressableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = CardDefaults.defaultColors(
        color = Color.Transparent,
        contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
    )
    if (enabled) {
        Card(
            modifier = modifier,
            cornerRadius = cornerRadius,
            colors = colors,
            showIndication = true,
            onClick = onClick,
            onLongPress = onLongClick,
        ) {
            Box(content = content)
        }
    } else {
        Card(
            modifier = modifier,
            cornerRadius = cornerRadius,
            colors = colors,
        ) {
            Box(content = content)
        }
    }
}
