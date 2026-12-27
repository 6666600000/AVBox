package com.github.avbox.osc.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.ArchStateBadge
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.CookieStateBadge
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3host.Md3Motion
import kotlinx.coroutines.launch

sealed interface LoadState {
    data object Loading : LoadState
    data object Empty : LoadState
    data class Error(val message: String? = null) : LoadState
}

/**
 * 全站唯一加载/空/错误三态（纯规范版批 5，屏 02/03/04）：
 * 加载 = ContainedLoadingIndicator 形变 88 + 标题/说明
 * （骨架屏由页面 loadingContent 承接同形占位）；
 * 空态 = Arch 拱形容器 96 primaryContainer + 实心图标 +
 * 标题 + 说明 + filled 主操作 + text 次操作；
 * 错误态 = Cookie 异形徽标 96 errorContainer + cloud_off
 * + 标题 + 说明 + 重试行（段落圆角）。
 * 入场只走 Md3Motion 官方 token（MotionScheme）。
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
    emptySecondaryAction: (@Composable () -> Unit)? = null,
    errorIcon: VariableSymbol? = null,
    /** 行内紧凑档（分区空/错误）：徽标 56、图标 24、titleMedium。 */
    compact: Boolean = false,
    emptySupportingText: String? = null,
    errorSupportingText: String? = null,
    loadingText: String? = null,
    loadingSupportingText: String? = null,
    loadingContent: (@Composable () -> Unit)? = null,
) {
    // 三态对称 Crossfade（入 defaultEffects / 出
    // fastEffects，尺寸 defaultSpatial）：骨架/加载→空/
    // 错误不再硬切；targetState 只取态别，Error 文案变化
    // 不重播过渡。
    val stateKind = when (state) {
        LoadState.Loading -> 0
        LoadState.Empty -> 1
        is LoadState.Error -> 2
    }
    AnimatedContent(
        targetState = stateKind,
        transitionSpec = { crossfadeTransition() },
        contentAlignment = Alignment.Center,
        label = "loadState",
        modifier = modifier,
    ) { kind ->
        when (kind) {
            0 -> if (loadingContent != null) {
                loadingContent()
            } else {
                LoadingColumn(loadingText, loadingSupportingText, compact)
            }

            1 -> StateColumn(
                icon = emptyIcon ?: Md3Icons.Symbol.NoContent,
                headline = emptyText,
                supporting = emptySupportingText,
                isError = false,
                compact = compact,
            ) {
                if (emptyAction != null) {
                    Box(modifier = Modifier.padding(top = 18.dp)) { emptyAction() }
                }
                if (emptySecondaryAction != null) {
                    Box(modifier = Modifier.padding(top = 6.dp)) {
                        emptySecondaryAction()
                    }
                }
            }

            else -> {
                val error = state as? LoadState.Error
                StateColumn(
                    icon = errorIcon ?: Md3Icons.Symbol.CloudOff,
                    headline = errorText.ifEmpty { error?.message.orEmpty() },
                    supporting = errorSupportingText
                        ?: error?.message?.takeIf { errorText.isNotEmpty() },
                    isError = true,
                    compact = compact,
                ) {
                    if (onRetry != null) {
                        Spacer(Modifier.height(18.dp))
                        RetryRow(retryText, onRetry)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingColumn(
    title: String?,
    supporting: String?,
    compact: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoadingIndicator(
            contained = true,
            modifier = Modifier.size(if (compact) 56.dp else 88.dp),
        )
        if (!title.isNullOrEmpty()) {
            Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme
                    .typography.titleLargeEmphasized,
                color = Md3Theme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 28.dp),
            )
        }
        if (!supporting.isNullOrEmpty()) {
            Text(
                text = supporting,
                style = androidx.compose.material3.MaterialTheme
                    .typography.bodyMedium,
                color = Md3Theme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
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
    compact: Boolean,
    actions: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StateBadge(icon, isError, compact)
        Text(
            text = headline,
            style = if (compact) {
                androidx.compose.material3.MaterialTheme
                    .typography.titleMediumEmphasized
            } else {
                androidx.compose.material3.MaterialTheme
                    .typography.titleLargeEmphasized
            },
            color = Md3Theme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = if (compact) 16.dp else 26.dp),
        )
        if (!supporting.isNullOrEmpty()) {
            Text(
                text = supporting,
                style = androidx.compose.material3.MaterialTheme
                    .typography.bodyMedium,
                color = Md3Theme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        actions()
    }
}

@Composable
private fun StateBadge(icon: VariableSymbol, isError: Boolean, compact: Boolean) {
    val appear = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // 入场 default 档：alpha 走 effects、缩放走 spatial。
        launch { fade.animateTo(1f, Md3Motion.defaultEffects()) }
        appear.animateTo(1f, Md3Motion.defaultSpatial())
    }
    val enter = Modifier.graphicsLayer {
        val scale = 0.92f + 0.08f * appear.value
        scaleX = scale
        scaleY = scale
        alpha = fade.value
    }
    val size = if (compact) 56.dp else 96.dp
    val iconSize = if (compact) 24.dp else 46.dp
    if (isError) {
        CookieStateBadge(
            icon = icon,
            modifier = enter,
            size = size,
            iconSize = iconSize,
        )
    } else {
        ArchStateBadge(
            icon = icon,
            modifier = enter,
            size = size,
            iconSize = iconSize,
        )
    }
}

/** 错误态重试行（屏 04 单行形态：段落圆角 28、primaryContainer 图标盒）。 */
@Composable
private fun RetryRow(title: String, onClick: () -> Unit) {
    val scheme = Md3Theme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(scheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Refresh),
                contentDescription = null,
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme
                .typography.bodyLargeEmphasized,
            color = scheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = rememberSymbolPainter(
                Md3Icons.Symbol.ChevronForward,
            ),
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp),
        )
    }
}

/** 空态主操作 filled（屏 03）。 */
@Composable
fun LoadStateActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColorsPrimary(),
    ) {
        Text(text = text, style = Md3Theme.textStyles.button)
    }
}

/** 空态次操作 text（屏 03）。 */
@Composable
fun LoadStateSecondaryActionButton(text: String, onClick: () -> Unit) {
    TextButton(text = text, onClick = onClick)
}
