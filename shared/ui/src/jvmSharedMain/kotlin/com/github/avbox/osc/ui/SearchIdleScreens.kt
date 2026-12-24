package com.github.avbox.osc.ui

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/**
 * 搜索空闲/输入页（A 深化）：选项芯片行外露置顶；空闲态
 * 分区标题外置（历史+清空、热搜+无痕注记、联想 chip），
 * 列表收进 surfaceContainer 圆角卡；输入态联想改行式
 * 列表（搜索图标+关键词主色高亮+尾随箭头），不再 chip
 * 流式。历史行式 56+可见删除钮、热搜双列前三主色保留。
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
fun SearchIdleContent(
    history: List<String>,
    hotSearch: List<String>,
    suggest: List<String>,
    query: String,
    incognito: Boolean,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    resultLayout: SearchLayout,
    onSelectLayout: (SearchLayout) -> Unit,
    sitesSelected: Int,
    sitesTotal: Int,
    onOpenSites: () -> Unit,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveHistory: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val typing = query.isNotBlank()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .clearFocusOnDrag(focusManager),
    ) {
        SearchOptionChipRow(
            exactMatch = exactMatch,
            onExactMatchChange = onExactMatchChange,
            resultLayout = resultLayout,
            onSelectLayout = onSelectLayout,
            sitesSelected = sitesSelected,
            sitesTotal = sitesTotal,
            onOpenSites = onOpenSites,
        )
        if (typing && suggest.isNotEmpty()) {
            SearchSectionTitle(
                text = stringResource(Res.string.search_suggest_title),
            )
            SearchIdleCard {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    suggest.forEach { word ->
                        BasicComponent(
                            startAction = {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        Md3Icons.Symbol.Search,
                                    ),
                                    contentDescription = null,
                                    tint = Md3Theme.colorScheme
                                        .onSurfaceVariantSummary,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            endActions = {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        Md3Icons.Symbol.ChevronForward,
                                    ),
                                    contentDescription = null,
                                    tint = Md3Theme.colorScheme
                                        .onSurfaceVariantSummary,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            onClick = { onSearch(word) },
                        ) {
                            Text(
                                text = highlightedSuggest(word, query.trim()),
                                style = Md3Theme.textStyles.bodyLarge,
                                color = Md3Theme.colorScheme.onSurfaceContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        } else {
            SearchSectionTitle(
                text = stringResource(Res.string.search_history),
                trailing = {
                    if (!incognito && history.isNotEmpty()) {
                        TextButton(
                            text = stringResource(Res.string.common_clear),
                            onClick = onClearHistory,
                            minHeight = 48.dp,
                        )
                    }
                },
            )
            SearchIdleCard {
                if (incognito) {
                    Text(
                        text = stringResource(Res.string.search_incognito),
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                } else if (history.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_history_empty),
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                } else {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        history.forEach { word ->
                            BasicComponent(
                                startAction = {
                                    Icon(
                                        painter = rememberSymbolPainter(
                                            Md3Icons.Symbol.Recent,
                                        ),
                                        contentDescription = null,
                                        tint = Md3Theme.colorScheme
                                            .onSurfaceVariantSummary,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                                endActions = {
                                    IconButton(
                                        onClick = { onRemoveHistory(word) },
                                    ) {
                                        Icon(
                                            painter = rememberSymbolPainter(
                                                Md3Icons.Symbol.Close1,
                                            ),
                                            contentDescription = stringResource(
                                                Res.string.common_delete,
                                            ),
                                            tint = Md3Theme.colorScheme
                                                .onSurfaceVariantSummary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                },
                                onClick = { onSearch(word) },
                            ) {
                                Text(
                                    text = word,
                                    style = Md3Theme.textStyles.bodyLarge,
                                    color = Md3Theme.colorScheme
                                        .onSurfaceContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
            SearchSectionTitle(
                text = stringResource(Res.string.search_hot_rank),
                trailing = {
                    if (incognito) {
                        Text(
                            text = stringResource(Res.string.search_incognito),
                            style = Md3Theme.textStyles.labelMedium,
                            color = Md3Theme.colorScheme
                                .onSurfaceVariantSummary,
                            maxLines = 1,
                        )
                    }
                },
            )
            SearchIdleCard {
                if (hotSearch.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_hot_empty),
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                } else {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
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
                                                style = Md3Theme.textStyles
                                                    .labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (rank <= 3) {
                                                    Md3Theme.colorScheme.primary
                                                } else {
                                                    Md3Theme.colorScheme
                                                        .onSurfaceContainerVariant
                                                },
                                                modifier = Modifier.width(24.dp),
                                            )
                                        },
                                        onClick = { onSearch(title) },
                                    ) {
                                        Text(
                                            text = title,
                                            style = Md3Theme.textStyles.bodyLarge,
                                            color = Md3Theme.colorScheme
                                                .onSurfaceContainer,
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
            if (suggest.isNotEmpty()) {
                SearchSectionTitle(
                    text = stringResource(Res.string.search_suggest_chip),
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggest.forEach { word ->
                        HistoryChip(
                            word = word,
                            onClick = { onSearch(word) },
                            onLongClick = {},
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.padding(bottom = 16.dp))
    }
}

@Composable
private fun SearchSectionTitle(
    text: String,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = Md3Theme.textStyles.titleMediumEmphasized,
            color = Md3Theme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
private fun SearchIdleCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        cornerRadius = CardDefaults.CornerRadius,
        insideMargin = PaddingValues(0.dp),
        colors = CardDefaults.defaultColors(
            color = Md3Theme.colorScheme.surfaceContainer,
            contentColor = Md3Theme.colorScheme.onSurfaceContainer,
        ),
    ) {
        content()
    }
}

/** 联想词中与输入词匹配段主色高亮（大小写不敏感，首处）。 */
@Composable
private fun highlightedSuggest(word: String, query: String) =
    buildAnnotatedString {
        val start = if (query.isEmpty()) {
            -1
        } else {
            word.indexOf(query, ignoreCase = true)
        }
        if (start < 0) {
            append(word)
        } else {
            append(word.substring(0, start))
            withStyle(SpanStyle(color = Md3Theme.colorScheme.primary)) {
                append(word.substring(start, start + query.length))
            }
            append(word.substring(start + query.length))
        }
    }
