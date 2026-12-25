package com.github.avbox.osc.ui

import android.app.Activity
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.github.avbox.osc.R
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import com.github.avbox.osc.util.DefaultConfig
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private var splashShownInProcess = false

private const val SPLASH_DURATION_MS = 2400f

/** 入场相位：delay 后 1s 内 cubic ease-out（HTML sp-in）。 */
private fun enterPhase(elapsedMs: Float, delayMs: Float): Float {
    val raw = ((elapsedMs - delayMs) / 1000f).coerceIn(0f, 1f)
    return 1f - (1f - raw) * (1f - raw) * (1f - raw)
}

private fun Modifier.enter(elapsedMs: Float, delayMs: Float, scale: Float): Modifier {
    val phase = enterPhase(elapsedMs, delayMs)
    return this.graphicsLayer {
        alpha = phase
        translationY = (1f - phase) * 14f * scale * density
        val s = 0.96f + 0.04f * phase
        scaleX = s
        scaleY = s
    }
}

@Composable
fun SplashOverlay() {
    var visible by remember { mutableStateOf(!splashShownInProcess) }
    if (!visible) return
    val context = LocalContext.current
    // reduced-motion：系统动画时长缩放为 0（无障碍「移除动画」）
    // 时不播启动动画，直接进主界面。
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

    // 恒深 navy 底：系统栏图标在显示期间强制浅色（深底可读），
    // 消失时按 App 主题恢复（与 MainActivity.applyStatusBarAppearance 同口径）。
    val systemDark = isSystemInDarkTheme()
    val appDark = LocalThemeConfig.current.isDark(systemDark)
    val view = LocalView.current
    DisposableEffect(view, appDark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !appDark
            controller?.isAppearanceLightNavigationBars = !appDark
        }
    }

    val versionName = remember { DefaultConfig.appVersionName(context)?.takeIf { it.isNotBlank() } }
    val ms = elapsed.value
    // 末段 180ms 淡出（总时长 2.4s，多出的 0.6s 给图标浮动）。
    val fadeOut = 1f - ((ms - (SPLASH_DURATION_MS - 180f)) / 180f).coerceIn(0f, 1f)
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fadeOut)
            .background(Color(0xFF070E1E))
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
                        // 跳过淡出：M3 duration short4=200ms + standard easing。
                        tween(durationMillis = 200, easing = com.github.avbox.osc.ui.md3host.Md3Motion.standardEasing),
                    )
                    visible = false
                }
            },
    ) {
        // 390×844 基准等比缩放；横屏/小高度收至 0.62 并隐藏 chip，
        // 光环允许被屏边裁切，优先保图标+标题与底部 foot 不重叠。
        val scale = min(maxWidth.value / 390f, maxHeight.value / 700f).coerceIn(0.62f, 1f)
        val compact = maxHeight < 560.dp || fontScale > 1.3f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.37f)
            // 全屏 navy 径向渐变（HTML 120% 72% at 50% 34% 的圆形近似）。
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to Color(0xFF1A3766),
                        0.34f to Color(0xFF0E2044),
                        0.68f to Color(0xFF070E1E),
                        1f to Color(0xFF04070E),
                    ),
                    center = Offset(size.width / 2f, size.height * 0.34f),
                    radius = max(size.width * 1.2f, size.height * 0.72f),
                ),
            )
            // 光环：径向渐变本身即柔边，低 API 不依赖 RenderEffect 模糊。
            val haloRadius = 194.dp.toPx() * scale
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to Color(0xFF3AA0FF).copy(alpha = 0.5f),
                        0.36f to Color(0xFF4FD8FF).copy(alpha = 0.2f),
                        0.68f to Color.Transparent,
                        1f to Color.Transparent,
                    ),
                    center = center,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = center,
            )
            // 三圈 ring：268 实线 / 322 虚线慢转（80s 一圈）/ 382 实线。
            val ringColor = Color(0xFF78C8FF)
            drawCircle(
                color = ringColor.copy(alpha = 0.28f),
                radius = 134.dp.toPx() * scale,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            withTransform({
                rotate(degrees = (ms / 1000f) * (360f / 80f), pivot = center)
            }) {
                drawCircle(
                    color = ringColor.copy(alpha = 0.2f),
                    radius = 161.dp.toPx() * scale,
                    center = center,
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(3.dp.toPx(), 5.dp.toPx()),
                        ),
                    ),
                )
            }
            drawCircle(
                color = ringColor.copy(alpha = 0.1f),
                radius = 191.dp.toPx() * scale,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        val iconSize = 128.dp * scale
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * 0.37f - iconSize / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 图标入场 sp-in + 轻浮动（float1 6s alternate，启动时长内只走一小段）。
            val floatOffset = -8f * scale * sin((PI / 2 * (ms / 6000f)).toFloat())
            val iconShape = RoundedCornerShape(38.dp * scale)
            Image(
                painter = painterResource(R.drawable.onebox_icon),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .enter(ms, 0f, scale)
                    .offset(y = floatOffset.dp)
                    .size(iconSize)
                    .shadow(
                        elevation = 24.dp * scale,
                        shape = iconShape,
                        clip = false,
                        ambientColor = Color(0xFF3AA0FF),
                        spotColor = Color(0xFF3AA0FF),
                    )
                    .clip(iconShape)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), iconShape),
            )
            Spacer(Modifier.height(30.dp * scale))
            BasicText(
                text = "OneBox",
                modifier = Modifier.enter(ms, 120f, scale),
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.1f to Color(0xFFE8EEF8),
                            0.6f to Color(0xFF8FD4FF),
                            1f to Color(0xFF4FD8FF),
                        ),
                    ),
                    fontSize = (44f * scale).sp,
                    lineHeight = (48f * scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.88f * scale).sp,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(Modifier.height(8.dp * scale))
            Text(
                text = stringResource(R.string.splash_slogan),
                modifier = Modifier.enter(ms, 200f, scale),
                color = Color(0xFFA9BBD6),
                fontSize = (14f * scale).sp,
                letterSpacing = (0.4f * scale).sp,
                textAlign = TextAlign.Center,
            )
            if (!compact) {
                Spacer(Modifier.height(22.dp * scale))
                Row(
                    modifier = Modifier.enter(ms, 280f, scale),
                    horizontalArrangement = Arrangement.spacedBy(8.dp * scale),
                ) {
                    SplashChip(stringResource(R.string.splash_chip_sources), Md3Icons.Symbol.ShortVideo, scale)
                    SplashChip(stringResource(R.string.splash_chip_danmaku), Md3Icons.Symbol.Messages, scale)
                    SplashChip(stringResource(R.string.splash_chip_trakt), Md3Icons.Symbol.Replace, scale)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 36.dp, vertical = 44.dp * scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp * scale),
        ) {
            // indeterminate 加载条：sp-load 1.5s 循环（left -42%→102%，width 40%→58%→30%）。
            val cycle = (ms % 1500f) / 1500f
            val barWidth = 152.dp * scale
            val fillLeft = (-0.42f + 1.44f * cycle) * barWidth.value
            val fillWidth = (if (cycle < 0.5f) {
                0.40f + 0.36f * cycle
            } else {
                0.58f - 0.56f * (cycle - 0.5f)
            }) * barWidth.value
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(4.dp * scale)
                    .clip(RoundedCornerShape(4.dp * scale))
                    .background(Color(0xFF8CBEFF).copy(alpha = 0.18f)),
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = fillLeft.dp)
                        .width(fillWidth.dp)
                        .height(4.dp * scale)
                        .clip(RoundedCornerShape(4.dp * scale))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF3AA0FF), Color(0xFF4FD8FF)),
                            ),
                        ),
                )
            }
            Text(
                text = stringResource(R.string.splash_restoring),
                color = Color(0xFF8FA5C4),
                fontSize = (12f * scale).sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (versionName != null) {
                    "v$versionName · Material 3 Expressive"
                } else {
                    "Material 3 Expressive"
                },
                color = Color(0xFF5F7392),
                fontSize = (11f * scale).sp,
                letterSpacing = (0.3f * scale).sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SplashChip(
    label: String,
    symbol: com.github.avbox.osc.ui.md3.VariableSymbol,
    scale: Float,
) {
    Row(
        modifier = Modifier
            .height(30.dp * scale)
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(0xFF78B4FF).copy(alpha = 0.12f))
            .border(
                1.dp,
                Color(0xFF8CC8FF).copy(alpha = 0.22f),
                RoundedCornerShape(percent = 50),
            )
            .padding(horizontal = 12.dp * scale),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp * scale),
    ) {
        Icon(
            painter = rememberSymbolPainter(symbol),
            contentDescription = null,
            tint = Color(0xFF6FD2FF),
            modifier = Modifier.size(15.dp * scale),
        )
        Text(
            text = label,
            color = Color(0xFFCFE6FF),
            fontSize = (12f * scale).sp,
        )
    }
}
