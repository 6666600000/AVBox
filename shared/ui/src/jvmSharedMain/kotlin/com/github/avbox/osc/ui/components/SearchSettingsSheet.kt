package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 首页和搜索抽屉（2026-12-23 用户参考图照抄）：
// - 固定头行：取消胶囊 / 居中标题「首页和搜索」/ 确定胶囊；
//   海报样式、精准搜索、站点勾选全部先落草稿，点确定才
//   回调应用，取消/下滑/点遮罩直接丢弃草稿。
// - 海报样式小灰标 + 胶囊分段；精准搜索单行白卡（无副标题）；
//   搜索站点大标题 + 已选副标题，右侧蓝字全选/反选。
// - 站点单列全名白卡，行间分隔线，右侧圆角方框勾选
//   （Miuix Checkbox 为圆形，与参考不符，故本抽屉行内自绘
//   方框，整行 toggleable + Role.Checkbox 语义不变）。
// - 抽屉走柔光玻璃采样首页海报（不再纯色），白卡浮于其上；
//   深色主题卡面/文字随主题槽位走，不硬编码浅色。

@Composable
fun SearchSettingsSheet(
    sources: List<SourceBean>,
    selected: Set<String>,
    onApplySelection: (Set<String>) -> Unit,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    showPosterStyle: Boolean = true,
    homeLayout: HomeLayout = HomeLayout.Horizontal,
    onHomeLayoutChange: (HomeLayout) -> Unit = {},
) {
    val allKeys = remember(sources) { sources.map { it.key.orEmpty() }.toSet() }
    // 草稿态：打开时以当前值起步，确定前不回调父级。
    var draftSelected by remember { mutableStateOf(selected) }
    var draftExact by remember { mutableStateOf(exactMatch) }
    var draftLayout by remember { mutableStateOf(homeLayout) }
    var accepted by remember { mutableStateOf(false) }

    val maxSheetHeight = (screenHeightDp() * 0.82f).dp

    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        // 标题进固定头行与取消/确定同排，官方标题槽留空。
        title = null,
        modifier = modifier.heightIn(max = maxSheetHeight),
        headerContent = {
            val dismissAnimated = LocalSheetDismiss.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(Res.string.common_cancel),
                    onClick = { dismissAnimated() },
                    cornerRadius = 999.dp,
                    minWidth = 64.dp,
                    minHeight = 38.dp,
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        color = MiuixTheme.colorScheme.surfaceContainer,
                        textColor = MiuixTheme.colorScheme.onSurface,
                    ),
                )
                Text(
                    text = stringResource(Res.string.home_search_settings_title),
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(Res.string.common_confirm),
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            if (showPosterStyle && draftLayout != homeLayout) {
                                onHomeLayoutChange(draftLayout)
                            }
                            if (draftExact != exactMatch) {
                                onExactMatchChange(draftExact)
                            }
                            if (draftSelected != selected) {
                                onApplySelection(draftSelected)
                            }
                            dismissAnimated()
                        }
                    },
                    cornerRadius = 999.dp,
                    minWidth = 64.dp,
                    minHeight = 38.dp,
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        color = MiuixTheme.colorScheme.surfaceContainer,
                        textColor = MiuixTheme.colorScheme.onSurface,
                    ),
                )
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showPosterStyle) {
                Text(
                    text = stringResource(Res.string.search_home_poster),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                )
                TabRowWithContour(
                    tabs = listOf(
                        stringResource(Res.string.search_layout_horizontal),
                        stringResource(Res.string.search_layout_vertical),
                    ),
                    selectedTabIndex = if (draftLayout == HomeLayout.Horizontal) 0 else 1,
                    onTabSelected = { index ->
                        draftLayout = if (index == 0) {
                            HomeLayout.Horizontal
                        } else {
                            HomeLayout.Vertical
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor =
                            MiuixTheme.colorScheme.surfaceContainerHighest,
                    ),
                    cornerRadius = TabRowDefaults.TabRowWithContourHeight / 2,
                )
            }
            SettingsGroup(title = null, cardHorizontalPadding = 0.dp) {
                SettingsCard(position = SettingsCardPosition.SINGLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.search_exact),
                        checked = draftExact,
                        onCheckedChange = { draftExact = it },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 20.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.search_sites),
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (draftSelected.isEmpty()) {
                            stringResource(Res.string.search_sites_none_hint)
                        } else {
                            stringResource(
                                Res.string.search_sites_selected_all_hint,
                                draftSelected.size,
                                allKeys.size,
                            )
                        },
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Text(
                    text = stringResource(Res.string.common_select_all),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { draftSelected = allKeys }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
                Text(
                    text = stringResource(Res.string.common_invert_selection),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { draftSelected = allKeys - draftSelected }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
            if (sources.isEmpty()) {
                Text(
                    text = stringResource(Res.string.search_sites_empty),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            } else {
                SettingsGroup(
                    title = null,
                    modifier = Modifier.padding(top = 12.dp),
                    cardHorizontalPadding = 0.dp,
                ) {
                    sources.forEachIndexed { index, source ->
                        val key = source.key.orEmpty()
                        val checked = key in draftSelected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                ) { nowChecked ->
                                    draftSelected = if (nowChecked) {
                                        draftSelected + key
                                    } else {
                                        draftSelected - key
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = source.name?.takeIf { it.isNotEmpty() } ?: key,
                                style = MiuixTheme.textStyles.headline1,
                                fontWeight = FontWeight.Medium,
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (checked) {
                                            MiuixTheme.colorScheme.primary
                                        } else {
                                            MiuixTheme.colorScheme.secondaryVariant
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (checked) {
                                    Icon(
                                        painter = rememberSymbolPainter(
                                            MiuixIcons.Symbol.Ok,
                                        ),
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        if (index != sources.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MiuixTheme.colorScheme.dividerLine,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
