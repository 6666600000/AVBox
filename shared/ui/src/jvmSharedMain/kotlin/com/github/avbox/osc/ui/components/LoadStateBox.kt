package com.github.avbox.osc.ui.components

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
import androidx.compose.runtime.Immutable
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

/** 错误态恢复路径行（屏 04 分组列表）。 */
@Immutable
data class LoadStateRecoveryAction(
    val icon: VariableSymbol,
    val title: String,
    val subtitle: String? = null,
    val onClick: () -> Unit,
)

/**
 * 全站唯一加载/空/错误三态（纯规范版批 5，屏 02/03/04）：
 * 加载 = ContainedLoadingIndicator 形变 88 + 标题/说明
 * （骨架屏由页面 loadingContent 承接同形占位）；
 * 空态 = Arch 拱形容器 96 primaryContainer + 实心图标 +
 * 标题 + 说明 + filled 主操作 + text 次操作；
 * 错误态 = Cookie 异形徽标 96 errorContainer + cloud_off
 * + 标题 + 说明 + 恢复路径分组列表（段落圆角）。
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
    /** 额外恢复路径（备用配置等存量动作）；重试行恒在末尾。 */
    errorRecoveryActions: List<LoadStateRecoveryAction> = emptyList(),
    loadingContent: (@Composable () -> Unit)? = null,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (state) {
            LoadState.Loading -> if (loadingContent != null) {
                loadingContent()
            } else {
                LoadingColumn(loadingText, loadingSupportingText, compact)
            }

            LoadState.Empty -> StateColumn(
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

            is LoadState.Error -> StateColumn(
                icon = errorIcon ?: Md3Icons.Symbol.CloudOff,
                headline = errorText.ifEmpty { state.message.orEmpty() },
                supporting = errorSupportingText
                    ?: state.message?.takeIf { errorText.isNotEmpty() },
                isError = true,
                compact = compact,
            ) {
                val recovery = errorRecoveryActions + listOfNotNull(
                    onRetry?.let { retry ->
                        LoadStateRecoveryAction(
                            icon = Md3Icons.Symbol.Refresh,
                            title = retryText,
                            onClick = retry,
                        )
                    },
                )
                if (recovery.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    RecoveryGroup(recovery)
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
        launch { fade.animateTo(1f, Md3Motion.fadeIn()) }
        appear.animateTo(1f, Md3Motion.scaleIn())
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

/** 恢复路径分组列表（段落圆角 28/4、段间 2、ric 三色轮换）。 */
@Composable
private fun RecoveryGroup(actions: List<LoadStateRecoveryAction>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val shape = when {
                actions.size <= 1 -> RoundedCornerShape(28.dp)
                index == 0 -> RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = 4.dp,
                    bottomEnd = 4.dp,
                )
                index == actions.lastIndex -> RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 4.dp,
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp,
                )
                else -> RoundedCornerShape(4.dp)
            }
            val scheme = Md3Theme.colorScheme
            val (container, content) = when (index % 3) {
                0 -> scheme.primaryContainer to scheme.onPrimaryContainer
                1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
                else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(scheme.surfaceContainerLow)
                    .clickable(onClick = action.onClick)
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(action.icon),
                        contentDescription = null,
                        tint = content,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = action.title,
                        style = androidx.compose.material3.MaterialTheme
                            .typography.bodyLargeEmphasized,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (action.subtitle != null) {
                        Text(
                            text = action.subtitle,
                            style = androidx.compose.material3.MaterialTheme
                                .typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
