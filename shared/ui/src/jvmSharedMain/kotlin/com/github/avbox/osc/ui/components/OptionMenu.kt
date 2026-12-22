package com.github.avbox.osc.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val OptionMenuIconSize = 22.dp

@Composable
fun AVBoxOptionMenu(
    expanded: Boolean,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 官方 GlassPopup（经 AnchoredMenu 根宿主）：60dp popup 材质、
    // Small 描边、α0.4 mask、sizing 全官方（宽 200-288dp、
    // maxHeight 416dp 超出滚动）。行用官方 GlassPopupItem
    // （项高 44dp、内边距 20/10dp、按压内缩 7dp/圆角 15dp、
    // 选中勾 16dp 常驻槽位、选中文字/勾 primary），无分隔线、
    // 无实色行底（玻璃面透出），同官方 GlassDropdownPreference。
    // modifier 为存量签名兼容（heightIn 上限由官方 maxHeight 取代）。
    AnchoredMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = RoundedCornerShape(GlassPopupDefaults.CornerRadius),
        containerColor = GlassPopupDefaults.containerColor(),
        sizing = GlassPopupSizing(),
    ) {
        Column(
            modifier = Modifier.widthIn(
                min = GlassPopupDefaults.MinWidth,
                max = GlassPopupDefaults.MaxWidth,
            ),
        ) {
            options.forEachIndexed { index, option ->
                GlassPopupItem(
                    text = option,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                )
            }
        }
    }
}

@Composable
fun AVBoxOptionMenuAction(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
            contentDescription = contentDescription,
            tint = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true }
                .padding(4.dp)
                .size(OptionMenuIconSize),
        )
        // 锚点标记对齐图标底末角：面板在图标下方展开、右缘与
        // 图标右缘对齐（官方 placement 夹紧），不覆盖图标。
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            AVBoxOptionMenu(
                expanded = expanded,
                options = options,
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    expanded = false
                    onSelect(index)
                },
                onDismissRequest = { expanded = false },
            )
        }
    }
}

@Composable
fun SettingsOptionMenuRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueText: String? = null,
    icon: VariableSymbol? = null,
    leadingIcon: VariableSymbol? = null,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        SettingsRow(
            title = title,
            subtitle = subtitle,
            valueText = valueText,
            enabled = enabled,
            icon = icon,
            leadingIcon = leadingIcon,
            iconContainerColor = iconContainerColor,
            iconTint = iconTint,
            onClick = if (enabled) ({ expanded = true }) else null,
        )
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            AVBoxOptionMenu(
                expanded = expanded,
                options = options,
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    expanded = false
                    onSelect(index)
                },
                onDismissRequest = { expanded = false },
            )
        }
    }
}
