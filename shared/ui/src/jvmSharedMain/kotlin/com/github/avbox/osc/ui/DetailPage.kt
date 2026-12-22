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
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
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
    canvasColor: Color = Color.Black,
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
                // enterEmpty 全为加载失败路径（源无详情/切换
                // 回滚失败/接口 msg），走真 Error 形态+重试，
                // 不再 Empty 形态冒充。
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
                    canvasColor = canvasColor,
                )
            }
        }
    }
}
