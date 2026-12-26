package com.github.avbox.osc.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.github.avbox.osc.ui.md3.VariableSymbol

@Immutable
data class LoadStateOverlayData(
    val state: LoadState,
    val emptyText: String = "",
    val emptyIcon: VariableSymbol? = null,
    val emptySupportingText: String = "",
    val emptyActionText: String = "",
    val emptySecondaryActionText: String = "",
) {
    val contentKey: Any
        get() = when (val s = state) {
            LoadState.Loading -> "loading"
            LoadState.Empty -> "empty:$emptyText"
            is LoadState.Error -> "error:${s.message}"
        }
}

@Composable
fun LoadStateOverlay(
    data: LoadStateOverlayData?,
    modifier: Modifier = Modifier,
    errorText: String = "",
    retryText: String = "",
    onRetry: (() -> Unit)? = null,
    // 加载态内容（骨架屏）：页面按自身几何传 PosterGrid/RowList 骨架，
    // 缺省 contained LoadingIndicator。
    loadingContent: (@Composable () -> Unit)? = null,
    onEmptyAction: (() -> Unit)? = null,
    onEmptySecondaryAction: (() -> Unit)? = null,
) {
    val effectsSpec = motionEffectsSpec<Float>()
    AnimatedContent(
        targetState = data,
        modifier = modifier,
        transitionSpec = {
            fadeIn(animationSpec = effectsSpec) togetherWith fadeOut(animationSpec = effectsSpec)
        },
        contentKey = { it?.contentKey },
        label = "loadStateOverlay",
    ) { current ->
        if (current != null) {
            LoadStateBox(
                loadingContent = loadingContent,
                state = current.state,
                emptyText = current.emptyText,
                errorText = errorText,
                retryText = retryText,
                onRetry = onRetry,
                emptyIcon = current.emptyIcon,
                emptySupportingText = current.emptySupportingText.ifEmpty { null },
                emptyAction = if (current.emptyActionText.isNotEmpty() && onEmptyAction != null) {
                    { LoadStateActionButton(text = current.emptyActionText, onClick = onEmptyAction) }
                } else {
                    null
                },
                emptySecondaryAction = if (
                    current.emptySecondaryActionText.isNotEmpty() &&
                    onEmptySecondaryAction != null
                ) {
                    {
                        LoadStateSecondaryActionButton(
                            text = current.emptySecondaryActionText,
                            onClick = onEmptySecondaryAction,
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}