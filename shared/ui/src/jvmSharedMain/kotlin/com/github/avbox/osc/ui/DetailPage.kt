package com.github.avbox.osc.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
) {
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
                        PlatformLoadingIndicator()
                        if (loadingText != null) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = loadingText,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                },
            )

            is DetailPageState.Empty -> {
                LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = page.msg ?: stringResource(Res.string.detail_empty_source),
                    errorText = "",
                    retryText = "",
                    modifier = Modifier.fillMaxSize(),
                    emptyAction = {
                        Button(
                            onClick = host::onRetry,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text(
                                text = stringResource(Res.string.common_retry),
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                    },
                )
                if (state.currentSourceName != null ||
                    state.sourceChips.isNotEmpty() ||
                    state.sourcesSearching
                ) {
                    DetailSourceCapsule(
                        sourceChips = state.sourceChips,
                        currentSourceName = state.currentSourceName,
                        sourcesSearching = state.sourcesSearching,
                        onSourceSwitch = host::onSourceSwitch,
                        onSourceSheetOpen = host::onSourceSheetOpen,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                            .padding(top = 6.dp + topInset, end = 16.dp),
                    )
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
                )
            }
        }
    }
}
