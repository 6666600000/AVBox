package com.github.avbox.osc.ui.page

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.settings.ThemeSettingsActions
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border

/**
 * 主题页（官方 example ThemeSettingsPage 形态）：Light/Dark
 * 双预览卡（selectableGroup + RadioButton 语义、选中 3dp
 * primary squircle 描边）+ Follow System 开关卡；色板固定
 * HyperOS 原生色，不再提供种子色/主题色/Monet 设置，存储层
 * source/seed/style 字段保留兼容旧数据、不再消费。纯黑模式
 * 为本站既有项，落官方分组卡（SmallTitle + 单卡）。
 */
@Composable
fun ThemeSettingsScreen(
    theme: ThemeConfig,
    themeActions: ThemeSettingsActions,
    onNavigateBack: () -> Unit,
) {
    val listState = rememberScrollState()
    val isSystem = theme.mode == ThemeMode.FOLLOW_SYSTEM
    val systemDark = isSystemInDarkTheme()
    val isDark = when (theme.mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        else -> systemDark
    }

    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_theme),
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(listState, PaddingValues(top = topPad, bottom = 16.dp))
                .padding(bottom = 16.dp),
        ) {
            Spacer(Modifier.height(topPad))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 600.dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ThemeModePreview(
                        title = stringResource(Res.string.theme_mode_light),
                        dark = false,
                        wide = wide,
                        isSelected = !isDark,
                        onClick = { themeActions.setMode(ThemeMode.LIGHT) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeModePreview(
                        title = stringResource(Res.string.theme_mode_dark),
                        dark = true,
                        wide = wide,
                        isSelected = isDark,
                        onClick = { themeActions.setMode(ThemeMode.DARK) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                cornerRadius = CardDefaults.CornerRadius,
                colors = CardDefaults.defaultColors(
                    color = Md3Theme.colorScheme.surfaceContainer,
                ),
            ) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.theme_mode_auto),
                    checked = isSystem,
                    onCheckedChange = { followSystem ->
                        themeActions.setMode(
                            when {
                                followSystem -> ThemeMode.FOLLOW_SYSTEM
                                isDark -> ThemeMode.DARK
                                else -> ThemeMode.LIGHT
                            },
                        )
                    },
                )
            }

            SettingsGroup(title = stringResource(Res.string.theme_color)) {
                SettingsCard(SettingsCardPosition.SINGLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.theme_pure_black),
                        checked = theme.pureBlack,
                        onCheckedChange = themeActions.setPureBlack,
                    )
                }
            }
        }
    }
}

/** 官方 example ThemeModePreview：透明卡 26dp 圆角、内距竖 6、选中描边 3dp primary。 */
@Composable
private fun ThemeModePreview(
    title: String,
    dark: Boolean,
    wide: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.RadioButton
            selected = isSelected
        },
        cornerRadius = 28.dp,
        insideMargin = PaddingValues(vertical = 8.dp),
        colors = CardDefaults.defaultColors(color = Color.Transparent),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 2.dp, color = if (isSelected) Md3Theme.colorScheme.primary else Color.Transparent, shape = RoundedCornerShape(28.dp))
                .padding(8.dp),
        ) {
            ThemeModeIllustration(dark = dark, wide = wide)
        }
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            color = if (isSelected) {
                Md3Theme.colorScheme.primary
            } else {
                Md3Theme.colorScheme.onSurfaceSecondary
            },
            style = Md3Theme.textStyles.labelLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

/** 官方 example ThemeModeIllustration 参数原样（680 基准网格、渐变/面板/线条色）。 */
@Composable
private fun ThemeModeIllustration(
    dark: Boolean,
    wide: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(if (wide) 2f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .drawWithCache {
                val bgBrush = Brush.verticalGradient(
                    if (dark) ThemeIllustrationDarkColors else ThemeIllustrationLightColors,
                )
                val panelColor = if (dark) Color(0xFF1C1C1E) else Color(0xFFF5F5F5)
                val lineColor = if (dark) Color(0xFF4D94FF).copy(alpha = 0.7f) else Color(0xFF0066FF).copy(alpha = 0.55f)
                onDrawBehind {
                    drawRect(brush = bgBrush)
                    val illustrationWidth = size.width * if (wide) 0.7f else 1f
                    val start = (size.width - illustrationWidth) / 2f
                    val unitX = illustrationWidth / 680f
                    val unitY = size.height / 680f
                    val cornerUnit = minOf(unitX, unitY)
                    val panelSize = Size(584f * unitX, 176f * unitY)
                    val panelCorner = CornerRadius(44f * cornerUnit)
                    val lineCorner = CornerRadius(12f * cornerUnit)
                    val lineX = start + 112f * unitX
                    val lineH = 24f * unitY
                    for (i in ThemeIllustrationRowTops.indices) {
                        val top = ThemeIllustrationRowTops[i]
                        drawRoundRect(
                            color = panelColor,
                            topLeft = Offset(start + 48f * unitX, top * unitY),
                            size = panelSize,
                            cornerRadius = panelCorner,
                        )
                        for (j in ThemeIllustrationLineOffsets.indices) {
                            drawRoundRect(
                                color = lineColor,
                                topLeft = Offset(lineX, (top + ThemeIllustrationLineOffsets[j]) * unitY),
                                size = Size(ThemeIllustrationLineWidths[j] * unitX, lineH),
                                cornerRadius = lineCorner,
                            )
                        }
                    }
                }
            },
    )
}

// 混合配色预览：浅白灰 + #0066FF、深 #0C0C0C + #4D94FF。
private val ThemeIllustrationLightColors = listOf(Color(0xFFFFFFFF), Color(0xFFEEEEEE))
private val ThemeIllustrationDarkColors = listOf(Color(0xFF0C0C0C), Color(0xFF1C1C1E))
private val ThemeIllustrationRowTops = floatArrayOf(148f, 356f)
private val ThemeIllustrationLineOffsets = floatArrayOf(52f, 100f)
private val ThemeIllustrationLineWidths = floatArrayOf(460f, 312f)
