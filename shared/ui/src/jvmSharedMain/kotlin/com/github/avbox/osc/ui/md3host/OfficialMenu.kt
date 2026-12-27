package com.github.avbox.osc.ui.md3host

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.Check
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronRight

/**
 * 官方 Expressive 分组菜单统一入口（material3 1.5.0
 * DropdownMenuPopup + DropdownMenuGroup +
 * SelectableDropdownMenuItem）。锚点为调用点父 Box，
 * 调用方把本组件放在触发元素同 Box 内（右对齐菜单
 * 放在行/钮右端零尺寸锚点 Box 内，官方 position
 * provider 在窗口内夹紧、放不下翻向）。
 * 形态全官方：item 44、勾横展、scale 0.8 动画、
 * surfaceContainer 无 tonal/描边。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OfficialMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    above: Boolean = false,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        popupPositionProvider = MenuDefaults
            .rememberDropdownMenuPopupPositionProvider(
                if (above) {
                    MenuAnchorPosition.Above
                } else {
                    MenuAnchorPosition.Below
                },
                offset,
            ),
        content = content,
    )
}

/** 官方分组面：单组传 index=0/count=1，多组按序传。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OfficialMenuGroup(
    index: Int = 0,
    count: Int = 1,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenuGroup(
        shapes = MenuDefaults.groupShape(index, count),
        modifier = modifier,
        content = content,
    )
}

/**
 * 官方单选菜单项：选中 secondaryContainer 面 +
 * selectedLeadingIcon 勾（横展出现）。
 * [trailingCheck] 时前导保留业务图标、勾移尾部
 * （配置小弹窗形态）；[showArrow] 尾部 chevron。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OfficialSelectableMenuItem(
    text: String,
    selected: Boolean,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    trailingCheck: Boolean = false,
    showArrow: Boolean = false,
) {
    SelectableDropdownMenuItem(
        selected = selected,
        onClick = onClick,
        text = {
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        shapes = MenuDefaults.itemShape(index, count),
        modifier = modifier,
        leadingIcon = icon?.let { vector ->
            {
                Icon(imageVector = vector, contentDescription = null)
            }
        },
        selectedLeadingIcon = if (trailingCheck) {
            null
        } else {
            {
                Icon(
                    imageVector = Icons.Rounded.Filled.Check,
                    contentDescription = null,
                )
            }
        },
        trailingContent = when {
            selected && trailingCheck -> {
                {
                    Icon(
                        imageVector = Icons.Rounded.Filled.Check,
                        contentDescription = null,
                    )
                }
            }
            showArrow -> {
                {
                    Icon(
                        imageVector = Icons.Rounded.Filled.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> null
        },
        supportingText = summary?.let { value ->
            {
                Text(
                    value,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
            }
        },
        enabled = enabled,
    )
}

/** 官方动作菜单项（非单选，如配置管理入口）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OfficialMenuActionItem(
    text: String,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    showArrow: Boolean = false,
) {
    DropdownMenuItem(
        onClick = onClick,
        text = {
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        shape = MenuDefaults.itemShape(index, count).shape,
        modifier = modifier,
        leadingIcon = icon?.let { vector ->
            {
                Icon(imageVector = vector, contentDescription = null)
            }
        },
        trailingContent = if (showArrow) {
            {
                Icon(
                    imageVector = Icons.Rounded.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            null
        },
        supportingText = summary?.let { value ->
            {
                Text(
                    value,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
            }
        },
        enabled = enabled,
    )
}
