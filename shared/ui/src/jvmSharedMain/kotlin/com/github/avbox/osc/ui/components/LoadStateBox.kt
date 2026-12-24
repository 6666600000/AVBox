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
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.LoadingIndicator
import kotlinx.coroutines.launch
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.SymbolWeights
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.Md3Theme

// 空/错误态大 cookie 徽章（全规范批 4，效果图记录页
// 空态）：cookie 96、图标 40、选中容器色；错误态
// errorContainer 语义色。
private val EmptyIconContainerSize = 96.dp

private val EmptyIconSize = 40.dp

private const val EmptyIconEnterScale = 0.92f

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
 * （Md3Motion.scaleIn/fadeIn），无旋转、无自创弹簧参数。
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
    /** 行内紧凑档（分区空/错误）：cookie 56、图标 24、titleMedium。 */
    compact: Boolean = false,
    emptySupportingText: String? = null,
    errorSupportingText: String? = null,
    loadingContent: @Composable () -> Unit = {
        LoadingIndicator(contained = true)
    },
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (state) {
            LoadState.Loading -> loadingContent()

            LoadState.Empty -> StateColumn(
                icon = emptyIcon ?: Md3Icons.Symbol.NoContent,
                headline = emptyText,
                supporting = emptySupportingText,
                isError = false,
                action = emptyAction,
                compact = compact,
            )

            is LoadState.Error -> StateColumn(
                icon = errorIcon ?: Md3Icons.Symbol.Error1,
                headline = errorText.ifEmpty { state.message.orEmpty() },
                supporting = errorSupportingText
                    ?: state.message?.takeIf { errorText.isNotEmpty() },
                isError = true,
                action = onRetry?.let { retry ->
                    { LoadStateActionButton(text = retryText, onClick = retry) }
                },
                compact = compact,
            )
        }
    }
}

@Composable
private fun StateColumn(
    icon: VariableSymbol,
    headline: String,
    supporting: String?,
    isError: Boolean,
    action: (@Composable () -> Unit)?,
    compact: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
    ) {
        EmptyIconBadge(icon, isError, compact)
        Text(
            text = headline,
            style = if (compact) {
                androidx.compose.material3.MaterialTheme.typography.titleMedium
            } else {
                androidx.compose.material3.MaterialTheme.typography.titleLarge
            },
            color = Md3Theme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (!supporting.isNullOrEmpty()) {
            Text(
                text = supporting,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
            )
        }
        if (action != null) {
            Box(modifier = Modifier.padding(top = 8.dp)) {
                action()
            }
        }
    }
}

@Composable
private fun EmptyIconBadge(icon: VariableSymbol, isError: Boolean, compact: Boolean = false) {
    val appear = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { fade.animateTo(1f, Md3Motion.fadeIn()) }
        appear.animateTo(1f, Md3Motion.scaleIn())
    }
    val containerColor = if (isError) {
        Md3Theme.colorScheme.errorContainer
    } else {
        Md3Theme.colorScheme.secondaryContainer
    }
    val iconTint = if (isError) {
        Md3Theme.colorScheme.onErrorContainer
    } else {
        Md3Theme.colorScheme.onSecondaryContainer
    }
    CookieBadge(
        size = if (compact) 56.dp else EmptyIconContainerSize,
        containerColor = containerColor,
        modifier = Modifier.graphicsLayer {
            val scale = EmptyIconEnterScale + (1f - EmptyIconEnterScale) * appear.value
            scaleX = scale
            scaleY = scale
            alpha = fade.value
        },
    ) {
        Icon(
            painter = rememberSymbolPainter(
                icon,
                weight = SymbolWeights.Max,
                defaultSize = if (compact) 24.dp else EmptyIconSize,
            ),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(if (compact) 24.dp else EmptyIconSize),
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
            style = Md3Theme.textStyles.button,
        )
    }
}
