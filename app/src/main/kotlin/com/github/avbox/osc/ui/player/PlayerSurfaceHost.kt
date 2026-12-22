package com.github.avbox.osc.ui.player

import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.viewinterop.AndroidView
import com.github.avbox.osc.player.controller.VideoPlayerController
import com.github.avbox.osc.player.core.PlayState
import com.github.avbox.osc.player.state.VideoRect
import com.github.avbox.osc.ui.settings.AppThemeHost
import com.github.avbox.osc.util.PlayerTime
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun PlayerSurfaceHost(controller: VideoPlayerController) {
    val cfg = controller.playerConfig
    val codecFlow = controller.videoCodecFlow
    val decodeFlow = remember(cfg, codecFlow) { controller.config.decodeChoiceFlow(cfg) }
    val decodeChoice by decodeFlow.collectAsState(
        initial = remember(cfg) { controller.config.decodeChoiceNow(cfg) },
    )
    val videoRect = controller.state.videoRect
    val danmuAspect = if (videoRect.empty) 0f else videoRect.width.toFloat() / videoRect.height
    AppThemeHost(manageStatusBarIcons = false) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .onSizeChanged { controller.onHostSizeChanged(it.width, it.height) },
        ) {
            DanmuCanvas(
                items = controller.state.danmuItems,
                contentAspect = danmuAspect,
                clock = {
                    DanmuClockSample(
                        positionMs = controller.danmuPositionMs(),
                        advancing = controller.state.playState == PlayState.PLAYING,
                        speed = controller.danmuSpeed(),
                    )
                },
                settings = controller.state.danmuSettings,
                visible = controller.state.danmuVisible && !controller.state.inlineMode,
                modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.videoRectLayout(controller.state.videoRect)) {
                AndroidView(
                    factory = { adopt(controller.subtitleView) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                )
            }
            AndroidView(
                factory = { adopt(controller.exoSubtitleView) },
                modifier = Modifier.videoRectLayout(controller.state.videoRect),
            )
            AndroidView(
                factory = { adopt(controller.lyricView) },
                modifier = Modifier.fillMaxSize(),
            )
            PlayerOverlay(
                state = controller.state,
                actions = controller.actions,
                decodeChoice = decodeChoice,
                gestureHandler = controller.gestureHandler,
                gestureSession = { w, h, sw, y ->
                    controller.gestureActions.beginSession(w, h, sw, y)
                },
                onTapPending = { controller.onGestureTapPending() },
                subtitleSheet = { sheet, onDismiss -> SubtitleSheet(sheet, onDismiss) },
                subtitleSearchSheet = { sheet, onDismiss -> SubtitleSearchSheet(sheet, onDismiss) },
            )
            SeekPreviewWindow(controller, maxWidth.value, maxHeight.value)
        }
    }
}

/**
 * AndroidView 会复用同一批 View 实例，重新挂载前先脱离旧 parent，
 * 否则抛 "The specified child already has a parent"。
 */
private fun <T : View> adopt(view: T): T {
    (view.parent as? ViewGroup)?.removeView(view)
    return view
}

private fun Modifier.videoRectLayout(rect: VideoRect): Modifier = layout { measurable, constraints ->
    val hostWidth = constraints.maxWidth
    val hostHeight = constraints.maxHeight
    if (rect.empty) {
        val placeable = measurable.measure(constraints)
        return@layout layout(hostWidth, hostHeight) { placeable.place(0, 0) }
    }
    val placeable = measurable.measure(Constraints.fixed(rect.width, rect.height))
    layout(hostWidth, hostHeight) { placeable.place(rect.left, rect.top) }
}

@Composable
private fun SeekPreviewWindow(
    controller: VideoPlayerController,
    hostWidthDp: Float,
    hostHeightDp: Float,
) {
    val state = controller.state
    if (!state.seekPreviewMounted || !state.dragging || state.duration <= 0) return
    val density = LocalDensity.current
    val windowWidthDp = hostWidthDp / 3f
    val windowHeightDp = windowWidthDp * 9f / 16f
    val fraction = (state.seekPreviewPositionMs.toFloat() / state.duration).coerceIn(0f, 1f)
    val thumbCenterDp = with(density) {
        (state.seekBarLeftPx + fraction * state.seekBarWidthPx).toDp().value
    }
    val centerDp = if (state.seekPreviewCentered || state.seekBarWidthPx <= 0f) {
        hostWidthDp / 2f
    } else {
        thumbCenterDp
    }
    val leftDp = (centerDp - windowWidthDp / 2f)
        .coerceIn(8f, (hostWidthDp - windowWidthDp - 8f).coerceAtLeast(8f))
    val bottomBarDp = with(density) { state.bottomBarHeightPx.toDp().value }
    val seekBarTopDp = with(density) { state.seekBarTopPx.toDp().value }
    val anchorTopDp = if (seekBarTopDp > 0f) seekBarTopDp else hostHeightDp - bottomBarDp
    val labelHeightDp = 32f
    val topDp = (anchorTopDp - labelHeightDp - windowHeightDp - 10f)
        .coerceAtLeast(8f)
    Column(
        modifier = Modifier
            .offset(x = leftDp.dp, y = topDp.dp)
            .alpha(if (state.seekPreviewVisible) 1f else 0f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .width(windowWidthDp.dp)
                .height(windowHeightDp.dp)
                .squircleClip(10.dp)
                .background(Color.Black)
                .squircleBorder(width = 2.dp, color = Color.White, cornerRadius = 10.dp),
        ) {
            AndroidView(
                factory = { adopt(controller.seekPreviewTextureView()) },
                update = { controller.attachSeekPreviewSurface() },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = PlayerTime.stringForTime(state.seekPreviewPositionMs.toInt()) +
                " / " + PlayerTime.stringForTime(state.duration),
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier
                .padding(top = 6.dp)
                .squircleBackground(color = Color.Black.copy(alpha = 0.65f), cornerRadius = 8.dp)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}
