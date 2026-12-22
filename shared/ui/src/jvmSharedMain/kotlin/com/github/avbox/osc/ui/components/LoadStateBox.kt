package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val EmptyIconContainerSize = 96.dp

private val EmptyIconSize = 40.dp

private const val EmptyIconEnterScale = 0.8f

private const val EmptyIconEnterRotationDeg = 360f

private val EmptyIconScaleSpec = spring<Float>(dampingRatio = 0.8f, stiffness = 24f)

private val EmptyIconRotateSpec = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)

sealed interface LoadState {
    data object Loading : LoadState
    data object Empty : LoadState
    data class Error(val message: String? = null) : LoadState
}

@Composable
fun LoadStateBox(
    state: LoadState,
    emptyText: String,
    errorText: String,
    retryText: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    emptyIcon: VariableSymbol? = null,
    emptyAction: (@Composable () -> Unit)? = null,
    errorIcon: VariableSymbol? = null,
    loadingContent: @Composable () -> Unit = { PlatformLoadingIndicator(Modifier.size(64.dp)) },
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (state) {
            LoadState.Loading -> loadingContent()

            LoadState.Empty -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                emptyIcon?.let { EmptyIconBadge(it) }
                StateText(emptyText)
                emptyAction?.invoke()
            }

            is LoadState.Error -> Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                errorIcon?.let { EmptyIconBadge(it) }
                StateText(state.message ?: errorText)
                if (onRetry != null) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(text = retryText)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyIconBadge(icon: VariableSymbol) {
    val effectsSpec = tween<Float>(durationMillis = 300)
    val appear = remember { Animatable(0f) }
    val rotate = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { fade.animateTo(1f, effectsSpec) }
        launch { appear.animateTo(1f, EmptyIconScaleSpec) }
        rotate.animateTo(1f, EmptyIconRotateSpec)
    }
    Box(
        modifier = Modifier.size(EmptyIconContainerSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val progress = appear.value
                    val scale = EmptyIconEnterScale + (1f - EmptyIconEnterScale) * progress
                    scaleX = scale
                    scaleY = scale
                    rotationZ = EmptyIconEnterRotationDeg * rotate.value
                    alpha = fade.value
                }
                .clip(RoundedCornerShape(28.dp))
                .background(MiuixTheme.colorScheme.surfaceContainerHigh),
        )
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
            modifier = Modifier.size(EmptyIconSize),
        )
    }
}

@Composable
private fun StateText(text: String) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.body1,
        fontWeight = FontWeight.Normal,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
    )
}
