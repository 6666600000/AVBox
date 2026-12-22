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
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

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
    // Small 描边、无 mask、sizing 全官方（宽 200-288dp、
    // maxHeight 416dp 超出滚动）。行用官方 GlassPopupItem
    // （项高 44dp、内边距 20/10dp、按压内缩 7dp/圆角 15dp、
    // 选中勾 16dp 常驻槽位、选中文字/勾 primary），无分隔线、
    // 无实色行底（玻璃面透出），同官方 GlassDropdownPreference。
    AnchoredMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        sizing = GlassPopupSizing(),
    ) {
        Column(
            // 调用方 modifier 落到菜单面板（此前参数被忽略）；
            // 官方 sizing 宽度档在其后钳制。
            modifier = modifier.widthIn(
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
        // 官方 IconButton：40dp 触控面 + 默认 24dp 图标
        // （旧自绘 22dp 图标 + 4dp padding = 30dp 触控面退役）。
        IconButton(
            onClick = { expanded = true },
            cornerRadius = 20.dp,
            minWidth = 40.dp,
            minHeight = 40.dp,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                contentDescription = contentDescription,
                tint = MiuixTheme.colorScheme.onSurface,
            )
        }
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
    val startAction = RowStartAction(
        icon = icon,
        leadingIcon = leadingIcon,
        title = title,
        enabled = enabled,
        iconContainerColor = iconContainerColor,
        iconTint = iconTint,
    )
    if (valueText == null || valueText == options.getOrNull(selectedIndex)) {
        // 官方 GlassDropdownPreference：value + CallOutMenu
        // 上下箭头（DropdownArrowEndAction）、Role.DropdownList、
        // holdDownState 随弹窗挂载、禁用标题/摘要/value/箭头
        // 一并置灰、空选项自动禁用。弹窗走官方默认
        // renderInRootScaffold=true 注册根 Scaffold
        // popupStates（排在 dialogStates 之后，抽屉内下拉亦
        // 在抽屉之上；官方 PopupEntry 消费层挡外点穿透，
        // 行本身在弹窗打开期间不可再点，不双触发）；backdrop
        // 取页级录制层（同 AnchoredMenu 发起点捕获，弹窗不在
        // 录制层内，不自采样），无注入时官方不透明回退。
        // 徽章/前置图标经 startAction 原样保留。
        GlassDropdownPreference(
            onSelectedIndexChange = onSelect,
            items = options,
            selectedIndex = selectedIndex,
            title = title,
            backdrop = LocalSheetBackdrop.current ?: LocalGlassBackdrop.current,
            modifier = modifier,
            enabled = enabled,
            showValue = valueText != null,
            summary = subtitle,
            startAction = startAction,
        )
        return
    }
    // 官方 GlassDropdownPreference 只能显示 items[selectedIndex]，
    // 无自定义 valueText 参数：当前值不在选项内（未知解码器/
    // 缩放档、DoH 索引越界显示「关闭」）时保留原值显示，
    // 行形态逐项同官方组件内部实现（BasicComponent +
    // value body2 右距 8dp + DropdownArrowEndAction
    // CallOutMenu、Role.DropdownList、holdDownState=expanded、
    // 禁用置灰、打开 ContextClick 触觉），弹窗走既有
    // AnchoredMenu 官方 GlassPopup/GlassPopupItem 管线。
    var expanded by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val actionColor = if (enabled) {
        MiuixTheme.colorScheme.onSurfaceVariantActions
    } else {
        MiuixTheme.colorScheme.disabledOnSecondaryVariant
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
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = actionColor,
                        textAlign = TextAlign.End,
                    )
                    DropdownArrowEndAction(actionColor = actionColor)
                }
            },
            onClick = {
                // 只开不 toggle：菜单打开期间外点由官方
                // PopupEntry 消费层拦截关闭，行点击若再 toggle
                // 会与外点关闭双触发（关后立刻重开）。同官方
                // GlassDropdownPreference 的实际可达语义。
                if (!expanded) {
                    expanded = true
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                }
            },
            role = Role.DropdownList,
            holdDownState = expanded,
            enabled = enabled,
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
