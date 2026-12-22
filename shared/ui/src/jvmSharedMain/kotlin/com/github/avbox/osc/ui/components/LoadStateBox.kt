package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.squircle.squircleClip

// 徽章几何与全站 SettingsIconBadge 同档（官方 Icon 默认 24dp、
// 盒 40dp、圆角 12dp）；旧 96/40/28 无官方出处已退役，
// 卡内/面板内空态也因此可直接复用本组件。
private val EmptyIconContainerSize = 40.dp

private val EmptyIconSize = 24.dp

private val EmptyIconCornerRadius = 12.dp

private const val EmptyIconEnterScale = 0.8f

sealed interface LoadState {
    data object Loading : LoadState
    data object Empty : LoadState
    data class Error(val message: String? = null) : LoadState
}

/**
 * 全站唯一空/加载/错误形态（Miuix 无官方空态组件，部件全官方）：
 * 加载 = 官方 CircularProgressIndicator 默认 30dp 环；
 * 空/错误 = 图标徽章（默认 NoContent/Error1）+ body1 摘要色文案
 * + 可选主色 Button。入场只走官方 folme 预设
 * （GlassMotion.scaleIn/fadeIn），无旋转、无自创弹簧参数。
 */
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
    loadingContent: @Composable () -> Unit = { PlatformLoadingIndicator() },
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (state) {
            LoadState.Loading -> loadingContent()

            LoadState.Empty -> StateColumn(
                icon = emptyIcon ?: MiuixIcons.Symbol.NoContent,
                text = emptyText,
                action = emptyAction,
            )

            is LoadState.Error -> StateColumn(
                icon = errorIcon ?: MiuixIcons.Symbol.Error1,
                text = state.message ?: errorText,
                action = onRetry?.let { retry ->
                    { LoadStateActionButton(text = retryText, onClick = retry) }
                },
            )
        }
    }
}

@Composable
private fun StateColumn(
    icon: VariableSymbol,
    text: String,
    action: (@Composable () -> Unit)?,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EmptyIconBadge(icon)
        Text(
            text = text,
            style = MiuixTheme.textStyles.body1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}

@Composable
private fun EmptyIconBadge(icon: VariableSymbol) {
    val appear = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { fade.animateTo(1f, GlassMotion.fadeIn()) }
        appear.animateTo(1f, GlassMotion.scaleIn())
    }
    Box(
        modifier = Modifier.size(EmptyIconContainerSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = EmptyIconEnterScale + (1f - EmptyIconEnterScale) * appear.value
                    scaleX = scale
                    scaleY = scale
                    alpha = fade.value
                }
                .squircleClip(EmptyIconCornerRadius)
                // 填充角色 surfaceContainerHigh（卡内嵌灰），
                // dividerLine 只作分隔/描边，不作填充。
                .background(MiuixTheme.colorScheme.surfaceContainerHigh),
        )
        Icon(
            painter = rememberSymbolPainter(icon, weight = SymbolWeights.Max),
            contentDescription = null,
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
            modifier = Modifier.size(EmptyIconSize),
        )
    }
}

/** 空/错误态统一主按钮（官方 primary Button），不再空态 TextButton、错误 Button 两档。 */
@Composable
fun LoadStateActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColorsPrimary(),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.button,
        )
    }
}
