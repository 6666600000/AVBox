package com.github.avbox.osc.ui.page

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.settingsCardColor
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.settings.ThemeSettingsActions
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

/**
 * 主题页：Light/Dark 双预览卡（selectableGroup + RadioButton
 * 语义，描边包整体含标签）+ 自动开关卡 + 深色组（纯黑）。
 * 色板固定混合版，不再提供种子色/主题色设置，存储层
 * source/seed/style 字段保留兼容旧数据、不再消费。
 * 设置精致化（27 条 ⑥–⑩）：内容 max 640 居中、预览卡封顶
 * 168 且插图 4:3、自动时选中描边中性、单行开关卡圆角 20。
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
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        // 轨道顶与内容垫高同取展开高（非实时 topPad）。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 16.dp),
                )
                .padding(bottom = 16.dp),
        ) {
            Spacer(Modifier.height(expandedTopPad))
            // ⑨ 宽屏内容封顶 640 居中，不随窗口拉满。
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        // ⑨ 预览卡封顶 168：窄屏两卡均分（边距 16×2
                        // + 间距 12），宽屏不再长大、整行居中。
                        val cardWidth = minOf((maxWidth - 44.dp) / 2, 168.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                                .selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(
                                12.dp,
                                Alignment.CenterHorizontally,
                            ),
                        ) {
                            ThemeModePreview(
                                title = stringResource(Res.string.theme_mode_light),
                                dark = false,
                                isSelected = !isDark,
                                // ⑦ 自动（跟随系统）时选中只是
                                // 系统结果、非用户手选：描边/标签
                                // 走中性色，不冒充手动选中。
                                neutralSelection = isSystem,
                                onClick = { themeActions.setMode(ThemeMode.LIGHT) },
                                modifier = Modifier.width(cardWidth),
                            )
                            ThemeModePreview(
                                title = stringResource(Res.string.theme_mode_dark),
                                dark = true,
                                isSelected = isDark,
                                neutralSelection = isSystem,
                                onClick = { themeActions.setMode(ThemeMode.DARK) },
                                modifier = Modifier.width(cardWidth),
                            )
                        }
                    }

                    // ⑩ 单行开关卡圆角 20（分组多行卡仍 28）。
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        cornerRadius = 20.dp,
                        colors = CardDefaults.defaultColors(
                            color = settingsCardColor(),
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

                    // ⑥ 组名由「主题颜色」改「深色」：组内只有
                    // 纯黑一项，与颜色无关。单行卡圆角 20 故不走
                    // SettingsGroup（其卡圆角固定 28），SmallTitle
                    // 间距与 SettingsGroup 内一致（16/8/8）。
                    // 纯黑摘要「仅深色生效」无现有 string 资源，
                    // 待 strings 新增 theme_pure_black_subtitle
                    // 后挂 subtitle（见汇报，不硬编码文案）。
                    SmallTitle(
                        text = stringResource(Res.string.theme_mode_dark),
                        insideMargin = PaddingValues(start = 16.dp, top = 8.dp, bottom = 8.dp),
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        colors = CardDefaults.defaultColors(
                            color = settingsCardColor(),
                        ),
                    ) {
                        SettingsSwitchRow(
                            title = stringResource(Res.string.theme_pure_black),
                            subtitle = stringResource(Res.string.theme_pure_black_subtitle),
                            checked = theme.pureBlack,
                            onCheckedChange = themeActions.setPureBlack,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 预览卡（⑦⑧）：描边包整体（插图 + 标签），手动选中 2dp
 * primary、自动选中 2dp outline 中性、未选中 1dp dividerLine；
 * 标签色与描边同档。透明卡面，圆角 28。
 */
@Composable
private fun ThemeModePreview(
    title: String,
    dark: Boolean,
    isSelected: Boolean,
    neutralSelection: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        isSelected && !neutralSelection -> Md3Theme.colorScheme.primary
        isSelected -> Md3Theme.colorScheme.outline
        else -> Md3Theme.colorScheme.dividerLine
    }
    Card(
        modifier = modifier
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(28.dp),
            )
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                selected = isSelected
            },
        cornerRadius = 28.dp,
        insideMargin = PaddingValues(8.dp),
        colors = CardDefaults.defaultColors(color = Color.Transparent),
        onClick = onClick,
    ) {
        ThemeModeIllustration(dark = dark)
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
            color = when {
                isSelected && !neutralSelection -> Md3Theme.colorScheme.primary
                isSelected -> Md3Theme.colorScheme.onSurface
                else -> Md3Theme.colorScheme.onSurfaceSecondary
            },
            style = Md3Theme.textStyles.labelLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 预览插图（⑧⑨）：4:3，680 基准网格。色阶拉开——浅：底
 * 白→#F5F5F5、面板 #EEEEEE + #DEDEDE 描边、线条主色不降
 * 透明；深：底 #0C0C0C→#1C1C1E、面板 #2C2C2E + #3A3A3C
 * 描边、线条 #4D94FF 不降透明。面板/底色不再同值糊成一片。
 */
@Composable
private fun ThemeModeIllustration(
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(20.dp))
            .drawWithCache {
                val bgBrush = Brush.verticalGradient(
                    if (dark) ThemeIllustrationDarkColors else ThemeIllustrationLightColors,
                )
                val panelColor = if (dark) Color(0xFF2C2C2E) else Color(0xFFEEEEEE)
                val panelStroke = if (dark) Color(0xFF3A3A3C) else Color(0xFFDEDEDE)
                val lineColor = if (dark) Color(0xFF4D94FF) else Color(0xFF0066FF)
                onDrawBehind {
                    drawRect(brush = bgBrush)
                    val unitX = size.width / 680f
                    val unitY = size.height / 680f
                    val cornerUnit = minOf(unitX, unitY)
                    val panelSize = Size(584f * unitX, 176f * unitY)
                    val panelCorner = CornerRadius(44f * cornerUnit)
                    val lineCorner = CornerRadius(12f * cornerUnit)
                    val lineX = 112f * unitX
                    val lineH = 24f * unitY
                    for (i in ThemeIllustrationRowTops.indices) {
                        val top = ThemeIllustrationRowTops[i]
                        val panelTopLeft = Offset(48f * unitX, top * unitY)
                        drawRoundRect(
                            color = panelColor,
                            topLeft = panelTopLeft,
                            size = panelSize,
                            cornerRadius = panelCorner,
                        )
                        drawRoundRect(
                            color = panelStroke,
                            topLeft = panelTopLeft,
                            size = panelSize,
                            cornerRadius = panelCorner,
                            style = Stroke(width = 1.dp.toPx()),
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
private val ThemeIllustrationLightColors = listOf(Color(0xFFFFFFFF), Color(0xFFF5F5F5))
private val ThemeIllustrationDarkColors = listOf(Color(0xFF0C0C0C), Color(0xFF1C1C1E))
private val ThemeIllustrationRowTops = floatArrayOf(148f, 356f)
private val ThemeIllustrationLineOffsets = floatArrayOf(52f, 100f)
private val ThemeIllustrationLineWidths = floatArrayOf(460f, 312f)
