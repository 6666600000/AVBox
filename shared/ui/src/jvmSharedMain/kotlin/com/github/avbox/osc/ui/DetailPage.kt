package com.github.avbox.osc.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun DetailPage(
    state: DetailUiState,
    host: DetailHost,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    inlineInset: Dp = 0.dp,
    loadingText: String? = null,
    detailSeed: Int? = null,
    canvasColor: Color = Color.Unspecified,
) {
    var sourceSheetOpen by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        when (val page = state.pageState) {
            DetailPageState.Loading -> LoadStateBox(
                state = LoadState.Loading,
                emptyText = "",
                errorText = "",
                retryText = "",
                modifier = Modifier.fillMaxSize(),
                loadingContent = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LoadingIndicator(contained = true)
                        if (loadingText != null) {
                            Spacer(Modifier.height(Md3Spacing.lg))
                            Text(
                                text = loadingText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )

            is DetailPageState.Empty -> {
                LoadStateBox(
                    state = LoadState.Error(page.msg),
                    emptyText = "",
                    errorText = stringResource(Res.string.detail_empty_source),
                    retryText = stringResource(Res.string.common_retry),
                    onRetry = host::onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
                if (state.currentSourceName != null ||
                    state.sourceChips.isNotEmpty() ||
                    state.sourcesSearching
                ) {
                    FilledTonalButton(
                        onClick = { sourceSheetOpen = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                            .padding(top = Md3Spacing.sm + topInset, end = Md3Spacing.lg),
                    ) {
                        Text(
                            text = state.currentSourceName
                                ?: stringResource(Res.string.detail_switch_source),
                            maxLines = 1,
                        )
                    }
                }
            }

            DetailPageState.Ready -> CompositionLocalProvider(
                LocalDetailSeed provides detailSeed,
            ) {
                DetailContent(
                    state = state,
                    host = host,
                    listState = listState,
                    topInset = topInset,
                    inlineInset = inlineInset,
                    canvasColor = canvasColor,
                )
            }
        }
    }
    if (sourceSheetOpen) {
        DetailSourceSheet(
            state = state,
            info = state.info,
            host = host,
            onDismiss = { sourceSheetOpen = false },
        )
    }
}
