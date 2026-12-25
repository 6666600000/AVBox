package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3host.Md3MenuDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuItem
import com.github.avbox.osc.ui.md3host.Md3MenuSizing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.DropdownArrowEndAction
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.Md3DropdownPreference
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

@Composable
fun AVBoxOptionMenu(
    expanded: Boolean,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    // 锚点对齐/纵偏移透传（设置27条⑯）：设置下拉回退路径
    // 传 End/0 与 Md3DropdownPreference 同锚（行右缘对齐、
    // 面板顶=行底+4）；默认 Start/8 保详情等存量调用不变。
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    anchorOffset: Dp = 8.dp,
) {
    // Md3MenuPopup（经 AnchoredMenu 根宿主）：tonal 实色容器、
    // 无 mask、sizing Md3MenuDefaults（宽 224-280dp、
    // maxHeight 416dp 超出滚动、SafeMargin 12、圆角 16）。
    // 行用 Md3MenuItem（项高 48dp、横内距 12/纵 8、按压
    // 内缩 4dp/圆角 12dp、选中勾 18dp 常驻槽+勾后距 8、
    // 选中底 secondaryContainer），无分隔线，
    // 同 Md3DropdownPreference 弹窗。
    AnchoredMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        sizing = Md3MenuSizing(),
        anchorOffset = anchorOffset,
        horizontalAlignment = horizontalAlignment,
    ) {
        Column(
            // 调用方 modifier 落到菜单面板；sizing 宽度档
            // （224-280dp）在其后钳制。
            modifier = modifier.widthIn(
                min = Md3MenuDefaults.MinWidth,
                max = Md3MenuDefaults.MaxWidth,
            ),
        ) {
            options.forEachIndexed { index, option ->
                Md3MenuItem(
                    text = option,
                    selected = index == selectedIndex,
                    position = Md3MenuDefaults.itemPosition(index, options.size),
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
    tint: Color? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        // IconButton：40dp 触控面 + 24dp 图标。
        IconButton(
            onClick = { expanded = true },
            // 空选项置灰禁用（⑭），不打开空菜单。
            enabled = options.isNotEmpty(),
            cornerRadius = 20.dp,
            minWidth = 40.dp,
            minHeight = 40.dp,
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.More),
                contentDescription = contentDescription,
                tint = if (options.isNotEmpty()) {
                    tint ?: Md3Theme.colorScheme.onSurface
                } else {
                    Md3Theme.colorScheme.disabledOnSecondaryVariant
                },
            )
        }
        // 锚点标记对齐图标底末角：面板在图标下方 4dp 展开、
        // 右缘与图标右缘对齐（End，⑯），不覆盖图标。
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
                horizontalAlignment = Alignment.End,
                anchorOffset = 0.dp,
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
    val startAction = RowStartAction(
        icon = icon,
        leadingIcon = leadingIcon,
        title = title,
        // 空选项徽章/前置图标一并置灰（⑭）。
        enabled = enabled && options.isNotEmpty(),
        iconContainerColor = iconContainerColor,
        iconTint = iconTint,
    )
    if (valueText == null || valueText == options.getOrNull(selectedIndex)) {
        // Md3DropdownPreference：value + UnfoldMore 上下箭头、
        // Role.DropdownList、禁用/空选项标题/摘要/value/箭头
        // 一并置灰，行几何同 BasicComponent（56/64、x72，①）。
        // 弹窗经根 overlay 栈注册（排 dialog 之后，抽屉内下拉
        // 亦在抽屉之上），外点消费层挡穿透，打开期间行不可
        // 再点不双触发。徽章/前置图标经 startAction 原样保留。
        Md3DropdownPreference(
            onSelectedIndexChange = onSelect,
            items = options,
            selectedIndex = selectedIndex,
            title = title,
            modifier = modifier,
            enabled = enabled,
            showValue = valueText != null,
            summary = subtitle,
            startAction = startAction,
        )
        return
    }
    // Md3DropdownPreference 只能显示 items[selectedIndex]，
    // 无自定义 valueText 参数：当前值不在选项内（未知解码器/
    // 缩放档、DoH 索引越界显示「关闭」）时保留原值显示，
    // 行形态同官方路径（BasicComponent 56/64、x72 +
    // value bodyMedium 右距箭头 8dp + DropdownArrowEndAction
    // UnfoldMore 20dp、Role.DropdownList、holdDownState、
    // 禁用/空选项置灰、打开 ContextClick 触觉），弹窗走
    // AnchoredMenu Md3MenuPopup/Md3MenuItem 管线且同锚（⑯）。
    var expanded by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    // 未知值显原值（⑭）：valueText 原样显示不回落选项；
    // 空选项整行置灰禁用（同 Md3DropdownPreference rowEnabled），
    // 不打开空菜单。行几何走 BasicComponent 与官方路径同高
    // （无摘要 56/有摘要 64、标题 x72，①）。
    val rowEnabled = enabled && options.isNotEmpty()
    val actionColor = if (rowEnabled) {
        Md3Theme.colorScheme.onSurfaceVariantActions
    } else {
        Md3Theme.colorScheme.disabledOnSecondaryVariant
    }
    Box(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = subtitle,
            startAction = startAction,
            endActions = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = valueText,
                        modifier = Modifier.padding(end = 8.dp),
                        // 同官方路径值区 bodyMedium 单行省略（①）。
                        style = Md3Theme.textStyles.body2,
                        color = actionColor,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DropdownArrowEndAction(actionColor = actionColor)
                }
            },
            onClick = {
                // 只开不 toggle：菜单打开期间外点由官方
                // PopupEntry 消费层拦截关闭，行点击若再 toggle
                // 会与外点关闭双触发（关后立刻重开）。同官方
                // Md3DropdownPreference 的实际可达语义。
                if (!expanded) {
                    expanded = true
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                }
            },
            role = Role.DropdownList,
            holdDownState = expanded,
            enabled = rowEnabled,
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
                // 两路径同锚（⑯）：面板右缘对行右缘、顶=行底+4，
                // 同 Md3DropdownPreference（anchor=整行、End）。
                horizontalAlignment = Alignment.End,
                anchorOffset = 0.dp,
            )
        }
    }
}
