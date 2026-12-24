package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.SettingsIconBadge
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.page.ManageActionIcon
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun SearchIdleContent(
    history: List<String>,
    hotSearch: List<String>,
    suggest: List<String>,
    query: String,
    incognito: Boolean,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveHistory: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val effectsSpec = motionEffectsSpec<Float>()
    // 内距单层化：Card insideMargin 归零，标题/热搜行走官方
    // BasicComponent 默认 InsideMargin(16dp)，chip/空态自带
    // 16dp 横向内距对齐之；不再 Card 16 + BasicComponent 16
    // 叠成 32dp。历史/热搜标题同为 headline1 Medium。
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .clearFocusOnDrag(focusManager),
    ) {
        // 空闲页由官方 SearchBar content 槽（展开态）或其
        // 下方结果区（收起态）承接，顶距只剩与搜索框的
        // 12dp 间距，不再叠顶栏 topPad 几何。
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            cornerRadius = CardDefaults.CornerRadius,
            insideMargin = PaddingValues(0.dp),
            colors = CardDefaults.defaultColors(
                color = Md3Theme.colorScheme.surfaceContainer,
                contentColor = Md3Theme.colorScheme.onSurfaceContainer,
            ),
        ) {
            BasicComponent(
                startAction = {
                    SettingsIconBadge(Md3Icons.Symbol.Recent, stringResource(Res.string.search_history))
                },
                endActions = {
                    ManageActionIcon(
                        icon = Md3Icons.Symbol.Delete,
                        contentDescription = stringResource(Res.string.search_history_clear),
                        onClick = onClearHistory,
                    )
                },
            ) {
                Text(
                    text = stringResource(Res.string.search_history),
                    style = Md3Theme.textStyles.section,
                    color = Md3Theme.colorScheme.onSurfaceContainer,
                )
            }
            if (incognito) {
                Text(
                    text = stringResource(Res.string.search_incognito),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            } else {
                AnimatedContent(
                    targetState = history,
                    contentKey = { it.isEmpty() },
                    transitionSpec = {
                        (
                            fadeIn(animationSpec = effectsSpec) togetherWith
                                fadeOut(animationSpec = effectsSpec)
                            ).using(SizeTransform(clip = false))
                    },
                    label = "searchHistory",
                ) { list ->
                    if (list.isEmpty()) {
                        Text(
                    text = stringResource(Res.string.search_history_empty),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                    } else {
                        // MD3 SearchBar 展开态建议行式：ListItem
                        // 一行高 56、leading 历史图标 24、bodyLarge
                        // 单行省略、trailing 删除 IconButton 触控
                        // 48（不再 chip 流式排布、长按删除隐藏
                        // 入口改为可见删除钮）。
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            list.forEach { word ->
                                BasicComponent(
                                    startAction = {
                                        Icon(
                                            painter = rememberSymbolPainter(Md3Icons.Symbol.Recent),
                                            contentDescription = null,
                                            tint = Md3Theme.colorScheme.onSurfaceVariantSummary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    endActions = {
                                        IconButton(onClick = { onRemoveHistory(word) }) {
                                            Icon(
                                                painter = rememberSymbolPainter(Md3Icons.Symbol.Close1),
                                                contentDescription = stringResource(Res.string.common_delete),
                                                tint = Md3Theme.colorScheme.onSurfaceVariantSummary,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    },
                                    onClick = { onSearch(word) },
                                ) {
                                    Text(
                                        text = word,
                                        style = Md3Theme.textStyles.bodyLarge,
                                        color = Md3Theme.colorScheme.onSurfaceContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp),
            cornerRadius = CardDefaults.CornerRadius,
            insideMargin = PaddingValues(0.dp),
            colors = CardDefaults.defaultColors(
                color = Md3Theme.colorScheme.surfaceContainer,
                contentColor = Md3Theme.colorScheme.onSurfaceContainer,
            ),
        ) {
            val suggestTitle = if (query.isBlank()) {
                stringResource(Res.string.search_hot_rank)
            } else {
                stringResource(Res.string.search_suggest)
            }
            BasicComponent(
                startAction = {
                    SettingsIconBadge(Md3Icons.Symbol.Promotions, suggestTitle)
                },
            ) {
                Text(
                    text = suggestTitle,
                    style = Md3Theme.textStyles.section,
                    color = Md3Theme.colorScheme.onSurfaceContainer,
                )
            }
            AnimatedContent(
                targetState = suggest,
                contentKey = { it.isEmpty() },
                transitionSpec = {
                    (
                        fadeIn(animationSpec = effectsSpec) togetherWith
                            fadeOut(animationSpec = effectsSpec)
                        ).using(SizeTransform(clip = false))
                },
                label = "searchSuggest",
            ) { list ->
                if (list.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        list.forEach { word ->
                            HistoryChip(word = word, onClick = { onSearch(word) }, onLongClick = {})
                        }
                    }
                } else if (hotSearch.isEmpty()) {
                    Text(
                    text = stringResource(Res.string.search_hot_empty),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                } else {
                    Column {
                        hotSearch.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                pair.forEachIndexed { colIdx, title ->
                                    val rank = rowIdx * 2 + colIdx + 1
                                    BasicComponent(
                                        modifier = Modifier.weight(1f),
                                        startAction = {
                                            Text(
                                                text = rank.toString(),
                                                style = Md3Theme.textStyles.labelMedium,
                                                color = if (rank <= 3) {
                                                    Md3Theme.colorScheme.primary
                                                } else {
                                                    Md3Theme.colorScheme.onSurfaceContainerVariant
                                                },
                                                modifier = Modifier.width(24.dp),
                                            )
                                        },
                                        onClick = { onSearch(title) },
                                    ) {
                                        Text(
                                            text = title,
                                            style = Md3Theme.textStyles.bodyLarge,
                                            color = Md3Theme.colorScheme.onSurfaceContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
