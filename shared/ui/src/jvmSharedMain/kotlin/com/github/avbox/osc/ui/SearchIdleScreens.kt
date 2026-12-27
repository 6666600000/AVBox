package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon as M3Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as M3Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.crossfadeTransition
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.toImageVector

/**
 * 搜索空闲/联想页（纯规范版批 2 屏 14）：联想为官方
 * ListItem 行（search 前导、关键词主色高亮、north_west
 * 尾箭头填充），热搜与历史为 chip 群（不做排行榜编号
 * 列表），历史组头带清空、历史 chip 长按删除（存量
 * 功能）。联想数据只有词串、无类型·年份字段，行内
 * 不自创摘要（偏差 D-联想摘要登记）。选项 chip 行
 * （范围/精准/布局）为存量功能保留置顶（设计稿未画，
 * 偏差 D-搜索选项行登记）。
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
        // 联想↔热搜/历史对称 Crossfade，输入/清词不硬切。
        AnimatedContent(
            targetState = typing && suggest.isNotEmpty(),
            transitionSpec = { crossfadeTransition() },
            label = "searchIdleSuggest",
        ) { showSuggest ->
        if (showSuggest) {
          Column {
            SearchSectionTitle(
                text = stringResource(Res.string.search_suggest_title),
            )
            suggest.forEach { word ->
                ListItem(
                    headlineContent = {
                        M3Text(
                            text = highlightedSuggest(word, query.trim()),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingContent = {
                        M3Icon(
                            imageVector = Md3Icons.Symbol.Search.toImageVector(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    trailingContent = {
                        M3Icon(
                            imageVector = Md3Icons.Symbol.NorthWest.toImageVector(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    modifier = Modifier.clickable { onSearch(word) },
                )
            }
          }
        } else {
          Column {
            SearchSectionTitle(
                text = stringResource(Res.string.search_hot_rank),
                trailing = {
                    if (incognito) {
                        Text(
                            text = stringResource(Res.string.search_incognito),
                            style = Md3Theme.textStyles.labelMedium,
                            color = Md3Theme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                },
            )
            if (hotSearch.isEmpty()) {
                SearchIdleHint(stringResource(Res.string.search_hot_empty))
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = motionSpatialSpec(),
                        )
                        .padding(horizontal = Md3Spacing.pageMargin),
                    horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                ) {
                    hotSearch.forEach { word ->
                        HistoryChip(
                            word = word,
                            onClick = { onSearch(word) },
                            onLongClick = {},
                        )
                    }
                }
            }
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
            when {
                incognito -> SearchIdleHint(
                    stringResource(Res.string.search_incognito),
                )
                history.isEmpty() -> SearchIdleHint(
                    stringResource(Res.string.search_history_empty),
                )
                else -> FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = motionSpatialSpec(),
                        )
                        .padding(horizontal = Md3Spacing.pageMargin),
                    horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                ) {
                    history.forEach { word ->
                        HistoryChip(
                            word = word,
                            onClick = { onSearch(word) },
                            onLongClick = { onRemoveHistory(word) },
                        )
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
                        .animateContentSize(
                            animationSpec = motionSpatialSpec(),
                        )
                        .padding(horizontal = Md3Spacing.pageMargin),
                    horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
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
        }
        }
        Spacer(modifier = Modifier.height(Md3Spacing.lg))
    }
}

@Composable
private fun SearchIdleHint(text: String) {
    Text(
        text = text,
        style = Md3Theme.textStyles.bodyMedium,
        color = Md3Theme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Md3Spacing.pageMargin),
    )
}

@Composable
private fun SearchSectionTitle(
    text: String,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Md3Spacing.pageMargin,
                end = Md3Spacing.pageMargin,
                top = Md3Spacing.xl,
                bottom = Md3Spacing.sm,
            ),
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
