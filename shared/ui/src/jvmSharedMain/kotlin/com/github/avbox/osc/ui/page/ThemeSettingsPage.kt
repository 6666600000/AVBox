package com.github.avbox.osc.ui.page

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.md3host.OfficialMenuGroup
import com.github.avbox.osc.ui.md3host.OfficialMenuPopup
import com.github.avbox.osc.ui.md3host.OfficialSelectableMenuItem
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.settings.ThemeSettingsActions
import com.github.avbox.osc.ui.theme.PaletteStyle
import com.github.avbox.osc.ui.theme.paletteStylesForSpec
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.util.ThemeContrast
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 外观设置页（MD3 纯规范版批 1，设计稿屏 22）：深浅色连接
 * 按钮组（官方 ButtonGroup + ToggleButton，浅/深/跟随系统
 * 带图标）+ 动态色开关行（wallpaper 图标 + 摘要，官方
 * ListItem + Switch）+ 种子色色板行（预置 8 色圆点、选中
 * 勾、动态色开时禁用）+ 配色风格/色彩规范选择行（标题 +
 * 「仅自定义配色时生效」+ 当前值 + 上下箭头，官方
 * 官方分组菜单选择，动态色开时禁用；默认保真 + SPEC_2021；
 * 风格菜单按所选规范过滤，没有的选项不显示）
 * + 对比度连接按钮组（标准/中/高，动态色开时禁用变灰 +
 * 「仅自定义配色时生效」副标题，与配色风格/色彩规范两行
 * 同形态；官方动态色无对比度参数，关动态恢复可选）+
 * 实时预览卡（导航指示器 secondaryContainer、选中图标
 * 实心演示，全部读当前 MaterialTheme 角色实时变化）。
 * 间距读 Md3Spacing，形状读 MaterialTheme.shapes。
 */
@Composable
fun ThemeSettingsScreen(
    theme: ThemeConfig,
    themeActions: ThemeSettingsActions,
    onNavigateBack: () -> Unit,
) {
    val listState = rememberScrollState()
    val dynamicColor = theme.source == ThemeSource.SYSTEM

    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_theme),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = Md3Spacing.lg),
                ),
        ) {
            Spacer(Modifier.height(expandedTopPad))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(horizontal = Md3Spacing.pageMargin),
                ) {
                    SectionLabel(stringResource(Res.string.theme_mode))
                    ConnectedToggleGroup(
                        options = listOf(
                            ToggleOption(ThemeMode.LIGHT, Res.string.theme_mode_light, Md3Icons.Symbol.LightMode),
                            ToggleOption(ThemeMode.DARK, Res.string.theme_mode_dark, Md3Icons.Symbol.DarkMode),
                            ToggleOption(
                                ThemeMode.FOLLOW_SYSTEM,
                                Res.string.theme_mode_follow_system,
                                Md3Icons.Symbol.BrightnessAuto,
                            ),
                        ),
                        selected = theme.mode,
                        onSelect = themeActions.setMode,
                    )

                    Spacer(Modifier.height(Md3Spacing.groupGap))
                    SectionLabel(stringResource(Res.string.theme_color))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        ListItem(
                            headlineContent = { Text(stringResource(Res.string.theme_dynamic_color)) },
                            supportingContent = {
                                Text(stringResource(Res.string.theme_dynamic_color_subtitle))
                            },
                            leadingContent = {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Md3Icons.Symbol.Wallpaper.toImageVector(),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            },
                            trailingContent = {
                                Switch(
                                    checked = dynamicColor,
                                    onCheckedChange = { enabled ->
                                        themeActions.setSource(
                                            if (enabled) ThemeSource.SYSTEM else ThemeSource.CUSTOM,
                                        )
                                    },
                                    thumbContent = if (dynamicColor) {
                                        {
                                            Icon(
                                                imageVector = Md3Icons.Symbol.Check.toImageVector(),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                themeActions.setSource(
                                    if (dynamicColor) ThemeSource.CUSTOM else ThemeSource.SYSTEM,
                                )
                            },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Md3Spacing.lg),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        SeedColorSection(
                            title = stringResource(Res.string.theme_seed_color),
                            subtitle = stringResource(Res.string.theme_seed_color_subtitle),
                            selectedArgb = theme.seedArgb,
                            enabled = !dynamicColor,
                            onSelect = themeActions.setSeed,
                        )
                        // 次种子色仅 CMF 双种子风格显示，其余风格不出现。
                        if (theme.style == PaletteStyle.Cmf) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = Md3Spacing.lg),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            SeedColorSection(
                                title = stringResource(Res.string.theme_secondary_seed_color),
                                subtitle = stringResource(
                                    Res.string.theme_secondary_seed_color_subtitle,
                                ),
                                selectedArgb = theme.secondarySeedArgb,
                                enabled = !dynamicColor,
                                onSelect = themeActions.setSecondarySeed,
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Md3Spacing.lg),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        ChoiceRow(
                            title = stringResource(Res.string.theme_palette_style),
                            subtitle = stringResource(Res.string.theme_custom_only_subtitle),
                            options = PaletteStyleOptions
                                .filter { it.first in paletteStylesForSpec(theme.specVersion) }
                                .map { it.first to stringResource(it.second) },
                            selected = theme.style,
                            enabled = !dynamicColor,
                            onSelect = themeActions.setStyle,
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Md3Spacing.lg),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        ChoiceRow(
                            title = stringResource(Res.string.theme_spec_version),
                            subtitle = stringResource(Res.string.theme_custom_only_subtitle),
                            options = SpecVersionOptions,
                            selected = ThemeSpecVersion.normalize(theme.specVersion),
                            enabled = !dynamicColor,
                            onSelect = themeActions.setSpecVersion,
                        )
                    }

                    Spacer(Modifier.height(Md3Spacing.groupGap))
                    SectionLabel(
                        text = stringResource(Res.string.theme_contrast),
                        subtitle = stringResource(Res.string.theme_custom_only_subtitle),
                        enabled = !dynamicColor,
                    )
                    ConnectedToggleGroup(
                        options = listOf(
                            ToggleOption(ThemeContrast.STANDARD, Res.string.theme_contrast_standard, null),
                            ToggleOption(ThemeContrast.MEDIUM, Res.string.theme_contrast_medium, null),
                            ToggleOption(ThemeContrast.HIGH, Res.string.theme_contrast_high, null),
                        ),
                        selected = theme.contrast,
                        enabled = !dynamicColor,
                        onSelect = themeActions.setContrast,
                    )

                    Spacer(Modifier.height(Md3Spacing.groupGap))
                    SectionLabel(stringResource(Res.string.theme_preview))
                    ThemePreviewCard()
                    Spacer(Modifier.height(Md3Spacing.lg))
                }
            }
        }
    }
}

private val PaletteStyleOptions: List<Pair<PaletteStyle, StringResource>> = listOf(
    PaletteStyle.Fidelity to Res.string.theme_style_fidelity,
    PaletteStyle.TonalSpot to Res.string.theme_style_tonal_spot,
    PaletteStyle.Vibrant to Res.string.theme_style_vibrant,
    PaletteStyle.Expressive to Res.string.theme_style_expressive,
    PaletteStyle.Content to Res.string.theme_style_content,
    PaletteStyle.Neutral to Res.string.theme_style_neutral,
    PaletteStyle.Monochrome to Res.string.theme_style_monochrome,
    PaletteStyle.Rainbow to Res.string.theme_style_rainbow,
    PaletteStyle.FruitSalad to Res.string.theme_style_fruit_salad,
    PaletteStyle.Cmf to Res.string.theme_style_cmf,
)

private val SpecVersionOptions: List<Pair<Int, String>> = listOf(
    ThemeSpecVersion.SPEC_2021 to "SPEC_2021",
    ThemeSpecVersion.SPEC_2025 to "SPEC_2025",
    ThemeSpecVersion.SPEC_2026 to "SPEC_2026",
)

/**
 * 分组卡选择行（用户截图形态）：标题 + 副标题，右侧当前值
 * + 上下箭头，点开官方 Expressive 分组菜单，选中项带勾。
 * 动态取色开时禁用（与种子色板同口径，整行降透明）。
 */
@Composable
private fun <T> ChoiceRow(
    title: String,
    subtitle: String,
    options: List<Pair<T, String>>,
    selected: T,
    enabled: Boolean,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second.orEmpty()
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = {
            // 锚点只包右侧当前值 + 箭头：官方菜单按
            // 父 Box 锚定，包整行会贴屏幕左缘展开（规范是锚定
            // 触发元素）；锚在值区，菜单在值下方靠右展开，
            // 整行点击仍打开。
            Box {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = Md3Icons.Symbol.UnfoldMore.toImageVector(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                OfficialMenuPopup(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    OfficialMenuGroup {
                        options.forEachIndexed { index, (value, label) ->
                            OfficialSelectableMenuItem(
                                text = label,
                                selected = value == selected,
                                index = index,
                                count = options.size,
                                onClick = {
                                    onSelect(value)
                                    expanded = false
                                },
                            )
                        }
                    }
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled) { expanded = true },
    )
}

/**
 * 分组标题，可带副标题；禁用时整组降透明（与种子色行/
 * 选择行同口径 0.38，动态色开时对比度组用）。
 */
@Composable
private fun SectionLabel(
    text: String,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Column(modifier = Modifier.padding(bottom = Md3Spacing.sm)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
                .copy(alpha = if (enabled) 1f else 0.38f),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
                    .copy(alpha = if (enabled) 1f else 0.38f),
            )
        }
    }
}

private data class ToggleOption(
    val value: Int,
    val label: StringResource,
    val icon: VariableSymbol?,
)

/**
 * 官方连接按钮组：ButtonGroup + ToggleButton，首/中/尾
 * connected shapes，选中胶囊变宽（animateWidth 由
 * ButtonGroup 按压交互承担），溢出菜单同官方形态。
 */
@Composable
private fun ConnectedToggleGroup(
    options: List<ToggleOption>,
    selected: Int,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit,
) {
    // ButtonGroup content 非 @Composable 上下文，文案先在此解析。
    val labels = options.map { stringResource(it.label) }
    ButtonGroup(
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState)
        },
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, option ->
            val label = labels[index]
            customItem(
                buttonGroupContent = {
                    // 等宽连接组选中变宽 flex 1.35（同
                    // ConnectedSegmentGroup 口径）。
                    val flex by animateFloatAsState(
                        targetValue = if (selected == option.value) {
                            1.35f
                        } else {
                            1f
                        },
                        animationSpec = Md3Motion.defaultSpatial(),
                        label = "connectedFlex",
                    )
                    ToggleButton(
                        checked = selected == option.value,
                        onCheckedChange = { checked ->
                            if (checked) onSelect(option.value)
                        },
                        enabled = enabled,
                        modifier = Modifier.weight(flex),
                        shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        icon = option.icon?.let { symbol ->
                            {
                                Icon(
                                    imageVector = symbol.toImageVector(),
                                    contentDescription = null,
                                )
                            }
                        },
                    ) {
                        Text(label, maxLines = 1)
                    }
                },
                menuContent = { state ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        enabled = enabled,
                        onClick = {
                            onSelect(option.value)
                            state.dismiss()
                        },
                    )
                },
            )
        }
    }
}

private data class SeedPreset(val argb: Int, val label: StringResource)

private val SeedPresets = listOf(
    SeedPreset(0xFF0F6FD8.toInt(), Res.string.theme_seed_blue),
    SeedPreset(0xFFE53935.toInt(), Res.string.theme_seed_red),
    SeedPreset(0xFFFB8C00.toInt(), Res.string.theme_seed_orange),
    SeedPreset(0xFFF9A825.toInt(), Res.string.theme_seed_yellow),
    SeedPreset(0xFF2E7D32.toInt(), Res.string.theme_seed_green),
    SeedPreset(0xFF00838F.toInt(), Res.string.theme_seed_cyan),
    SeedPreset(0xFF6750A4.toInt(), Res.string.theme_seed_purple),
    SeedPreset(0xFFC2185B.toInt(), Res.string.theme_seed_pink),
)

/** 种子色/次种子色行：标题 + 副标题 + 八色盘，动态色开时禁用。 */
@Composable
private fun SeedColorSection(
    title: String,
    subtitle: String,
    selectedArgb: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Md3Spacing.lg, vertical = Md3Spacing.md),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
                .copy(alpha = if (enabled) 1f else 0.38f),
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
                .copy(alpha = if (enabled) 1f else 0.38f),
        )
        Spacer(Modifier.height(Md3Spacing.md))
        SeedColorRow(
            selectedArgb = selectedArgb,
            enabled = enabled,
            onSelect = onSelect,
        )
    }
}

@Composable
private fun SeedColorRow(
    selectedArgb: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .alpha(if (enabled) 1f else 0.38f),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SeedPresets.forEach { preset ->
            val color = Color(preset.argb)
            val isSelected = preset.argb == selectedArgb
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(preset.argb) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Md3Icons.Symbol.Check.toImageVector(),
                            contentDescription = stringResource(preset.label),
                            tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 实时预览卡：迷你应用骨架（顶栏/主容器卡/chip/底导航），
 * 全部读当前 MaterialTheme 角色，改深浅/动态/种子/对比度
 * 即时变化。导航选中指示器 secondaryContainer + 实心图标，
 * 未选中 onSurfaceVariant（描边字形缺口见清单 D-图标族）。
 */
@Composable
private fun ThemePreviewCard() {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(Md3Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(scheme.primary),
                )
                Spacer(Modifier.size(Md3Spacing.md))
                Column {
                    Text(
                        text = stringResource(Res.string.settings_theme),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.settings_theme_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(Md3Spacing.lg))
            Surface(
                shape = MaterialTheme.shapes.largeIncreased,
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(Md3Spacing.lg)) {
                    Text(
                        text = stringResource(Res.string.theme_preview),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(Md3Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm)) {
                        Surface(
                            shape = CircleShape,
                            color = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = Md3Spacing.md,
                                    vertical = Md3Spacing.xs,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Md3Icons.Symbol.Check.toImageVector(),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.size(Md3Spacing.xs))
                                Text(
                                    text = stringResource(Res.string.theme_dynamic_color),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = scheme.tertiaryContainer,
                            contentColor = scheme.onTertiaryContainer,
                        ) {
                            Text(
                                text = stringResource(Res.string.theme_seed_color),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(
                                    horizontal = Md3Spacing.md,
                                    vertical = Md3Spacing.xs,
                                ),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(Md3Spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                PreviewNavItem(Md3Icons.Symbol.HomeScreen, Res.string.tab_home, selected = true)
                PreviewNavItem(Md3Icons.Symbol.Movie, Res.string.tab_records, selected = false)
                PreviewNavItem(Md3Icons.Symbol.ShortVideo, Res.string.tab_following, selected = false)
                PreviewNavItem(Md3Icons.Symbol.Settings, Res.string.settings_title, selected = false)
            }
        }
    }
}

@Composable
private fun PreviewNavItem(symbol: VariableSymbol, label: StringResource, selected: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (selected) scheme.secondaryContainer else Color.Transparent,
            contentColor = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
        ) {
            Box(
                modifier = Modifier.padding(horizontal = Md3Spacing.lg, vertical = Md3Spacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = symbol.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
        )
    }
}
