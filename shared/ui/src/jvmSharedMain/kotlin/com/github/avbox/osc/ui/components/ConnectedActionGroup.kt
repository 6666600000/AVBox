package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

data class ConnectedActionItem(
    val icon: VariableSymbol,
    val contentDescription: String,
    val checked: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * 连体动作组（feat/miuix）：原 M3 ButtonGroup 换成 Miuix 玻璃胶囊
 * 容器（bar 档、无 backdrop 不透明）+ tonal 分段；选中段按官方
 * TabRow 形态取 surfaceContainer 白卡 + onSurfaceContainer 字。
 * 签名与数据类不变；原溢出菜单（空间不足折叠）随 ButtonGroup
 * 一并退役，分段等宽平分。
 */
@Composable
fun ConnectedActionGroup(
    items: List<ConnectedActionItem>,
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
    checkedContainerColor: Color? = null,
    checkedContentColor: Color? = null,
) {
    val checkedContainer = checkedContainerColor ?: MiuixTheme.colorScheme.surfaceContainer
    val checkedContent = checkedContentColor ?: MiuixTheme.colorScheme.onSurfaceContainer
    Row(
        modifier = modifier
            .fillMaxWidth()
            .miuixGlassBar(cornerRadius = 999.dp, fallbackColor = containerColor)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val segmentColor = if (item.checked) checkedContainer else Color.Transparent
            val segmentContent = if (item.checked) checkedContent else contentColor
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(segmentColor)
                    .clickable(role = Role.Button, onClick = item.onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberSymbolPainter(item.icon),
                    contentDescription = item.contentDescription,
                    tint = segmentContent,
                    // M3 Icon 默认 24dp，换 Miuix Icon 后显式钉住尺寸不变。
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
