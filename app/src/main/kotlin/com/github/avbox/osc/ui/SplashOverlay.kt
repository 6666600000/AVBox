package com.github.avbox.osc.ui

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.R
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.LinearProgressIndicator
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import kotlinx.coroutines.launch

private var splashShownInProcess = false

// 首帧停留：官方 splash 不强 hold，短停 + 淡出；
// 旧恒深 navy 2.4s 长动画形态删除（纯规范版批 6 屏 01）。
private const val SPLASH_DURATION_MS = 1200f

/**
 * 首帧启动屏（纯规范版批 6 屏 01，跟随主题）：surface 底、
 * primary 异形徽标（CookieBadge + play_arrow）、OneBox
 * 字标、副题、tertiaryContainer 芯片、官方波浪进度 +
 * 恢复进度文案。系统 splash（Android 12+）只图标+背景，
 * 背景随浅/深 surface 与本帧连续。点按跳过；系统
 * 「移除动画」时直接进主界面。
 */
@Composable
fun SplashOverlay() {
    var visible by remember { mutableStateOf(!splashShownInProcess) }
    if (!visible) return
    val context = LocalContext.current
    val reducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val elapsed = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        splashShownInProcess = true
        if (reducedMotion) {
            visible = false
            return@LaunchedEffect
        }
        elapsed.animateTo(
            SPLASH_DURATION_MS,
            tween(durationMillis = SPLASH_DURATION_MS.toInt(), easing = LinearEasing),
        )
        visible = false
    }
    if (reducedMotion) return

    val colors = MaterialTheme.colorScheme
    val ms = elapsed.value
    val fadeOut = 1f - ((ms - (SPLASH_DURATION_MS - 180f)) / 180f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fadeOut)
            .background(colors.surface)
            .semantics {
                role = Role.Button
                contentDescription = "Skip splash"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                scope.launch {
                    elapsed.animateTo(
                        SPLASH_DURATION_MS,
                        tween(
                            durationMillis = 200,
                            easing = com.github.avbox.osc.ui.md3host.Md3Motion.standardEasing,
                        ),
                    )
                    visible = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 36.dp),
        ) {
            CookieBadge(
                size = 104.dp,
                containerColor = colors.primary,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(52.dp),
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = "OneBox",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.splash_slogan),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SplashChip(stringResource(R.string.splash_chip_sources))
                SplashChip(stringResource(R.string.splash_chip_live))
                SplashChip(stringResource(R.string.splash_chip_following))
            }
            Spacer(modifier = Modifier.height(52.dp))
            LinearProgressIndicator(modifier = Modifier.width(240.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_restoring),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SplashChip(label: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(colors.tertiaryContainer)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onTertiaryContainer,
        )
    }
}
