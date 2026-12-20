package com.github.avbox.osc.ui.player

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import com.github.avbox.osc.player.gesture.GestureVerdict
import com.github.avbox.osc.player.gesture.VERBOSE_GESTURE_LOG
import com.github.avbox.osc.player.gesture.VideoGestureHandler
import com.github.avbox.osc.player.gesture.VideoGestureSession
import com.github.avbox.osc.util.AppLog
import kotlinx.coroutines.withTimeoutOrNull

fun Modifier.videoGestureLayer(
    handler: VideoGestureHandler,
    sessionProvider: (IntSize, downY: Float) -> VideoGestureSession?,
    onTapPending: () -> Unit = {},
): Modifier = pointerInput(handler) {
    val slop = viewConfiguration.touchSlop
    awaitEachGesture {
        val layerSize = size
        val down = awaitFirstDown(requireUnconsumed = true)
        val snapshot = sessionProvider(layerSize, down.position.y) ?: return@awaitEachGesture
        if (handler.beginSession(snapshot, down.position.x, down.position.y) ==
            GestureVerdict.IGNORE
        ) {
            return@awaitEachGesture
        }

        var ended = false
        try {
            var firstUp = false
            val longPressWon = withTimeoutOrNull(handler.longPressTimeoutMs) {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Final)
                    val c = e.changes.firstOrNull { it.id == down.id } ?: continue
                    if (!c.pressed) {
                        firstUp = true
                        return@withTimeoutOrNull false
                    }
                    if (!c.isConsumed) handler.onMove(c.position.x, c.position.y, slop)
                    if (handler.hasMoved) return@withTimeoutOrNull false
                }
                @Suppress("UNREACHABLE_CODE") true
            }

            if (longPressWon == null && !firstUp) {
                handler.maybeLongPress()
            }

            if (!firstUp) {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Final)
                    val c = e.changes.firstOrNull { it.id == down.id } ?: continue
                    if (!c.pressed) break
                    if (!c.isConsumed) {
                        if (handler.onMove(c.position.x, c.position.y, slop)) c.consume()
                    }
                }
            }

            if (VERBOSE_GESTURE_LOG) {
                AppLog.i(
                    "echo-gesture: mode=" + handler.currentMode +
                        " fromTopBand=" + snapshot.fromTopBand,
                )
            }

            val result = handler.endSession(cancelled = false, System.currentTimeMillis())
            ended = true

            if (result == VideoGestureHandler.EndResult.TAP_PENDING) {
                onTapPending()
            }
        } finally {
            if (!ended) {
                handler.endSession(cancelled = true, System.currentTimeMillis())
            }
        }
    }
}
