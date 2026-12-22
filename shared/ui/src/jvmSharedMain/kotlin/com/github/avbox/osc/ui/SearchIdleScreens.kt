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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.SettingsIconBadge
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.page.ManageActionIcon
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun SearchIdleContent(
    history: List<String>,
    hotSearch: List<String>,
    suggest: List<String>,
    query: String,
    topPad: Dp,
    incognito: Boolean,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveHistory: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val effectsSpec = motionEffectsSpec<Float>()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .clearFocusOnDrag(focusManager),
    ) {
        Spacer(Modifier.height(topPad - 20.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 12.dp),
            cornerRadius = CardDefaults.CornerRadius,
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.defaultColors(
                color = MiuixTheme.colorScheme.surfaceContainer,
                contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsIconBadge(MiuixIcons.Symbol.Recent, stringResource(Res.string.search_history))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.search_history),
                    style = MiuixTheme.textStyles.headline2,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ManageActionIcon(
                    icon = MiuixIcons.Symbol.Delete,
                    contentDescription = stringResource(Res.string.search_history_clear),
                    onClick = onClearHistory,
                )
            }
            if (incognito) {
                LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.search_incognito),
                    errorText = "",
                    retryText = "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
                        LoadStateBox(
                            state = LoadState.Empty,
                            emptyText = stringResource(Res.string.search_history_empty),
                            errorText = "",
                            retryText = "",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            list.forEach { word ->
                                HistoryChip(
                                    word = word,
                                    onClick = { onSearch(word) },
                                    onLongClick = { onRemoveHistory(word) },
                                )
                            }
                        }
                    }
                }
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            cornerRadius = CardDefaults.CornerRadius,
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.defaultColors(
                color = MiuixTheme.colorScheme.surfaceContainer,
                contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
            ),
        ) {
            val suggestTitle = if (query.isBlank()) {
                stringResource(Res.string.search_hot_rank)
            } else {
                stringResource(Res.string.search_suggest)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsIconBadge(MiuixIcons.Symbol.Promotions, suggestTitle)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = suggestTitle,
                    style = MiuixTheme.textStyles.headline2,
                    color = MiuixTheme.colorScheme.onSurface,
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
                            .padding(top = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        list.forEach { word ->
                            HistoryChip(word = word, onClick = { onSearch(word) }, onLongClick = {})
                        }
                    }
                } else if (hotSearch.isEmpty()) {
                    LoadStateBox(
                        state = LoadState.Empty,
                        emptyText = stringResource(Res.string.search_hot_empty),
                        errorText = "",
                        retryText = "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                } else {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        hotSearch.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                pair.forEachIndexed { colIdx, title ->
                                    val rank = rowIdx * 2 + colIdx + 1
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSearch(title) }
                                            // 可点行高提到官方触控档
                                            // 48dp（旧纵边距 8dp 约 36dp）。
                                            .heightIn(min = 48.dp)
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = rank.toString(),
                                            style = MiuixTheme.textStyles.body2,
                                            color = if (rank <= 3) {
                                                MiuixTheme.colorScheme.primary
                                            } else {
                                                MiuixTheme.colorScheme.onSurfaceContainerVariant
                                            },
                                            modifier = Modifier.width(20.dp),
                                        )
                                        Text(
                                            text = title,
                                            style = MiuixTheme.textStyles.body2,
                                            color = MiuixTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 10.dp),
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
