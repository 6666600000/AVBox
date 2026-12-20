package com.github.avbox.osc.player

import android.content.Context
import android.graphics.Matrix
import android.view.TextureView
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.github.avbox.osc.util.AppLog

internal class SeekPreviewPlayer(context: Context) {

    private val appContext: Context = context.applicationContext

    val textureView: TextureView = TextureView(context)

    private var player: ExoPlayer? = null

    private var videoWidth = 0

    private var videoHeight = 0

    var onError: (() -> Unit)? = null

    var onFirstFrame: (() -> Unit)? = null

    var loadedKey: String? = null
        private set

    var hasFirstFrame: Boolean = false
        private set

    init {
        textureView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            applyCenterCrop()
        }
    }

    @OptIn(UnstableApi::class)
    fun load(key: String?, source: MediaSource?, startMs: Long): Boolean {
        return try {
            val exo = ensurePlayer()
            if (key != null && key == loadedKey) {
                exo.playWhenReady = false
                exo.setScrubbingModeEnabled(true)
                exo.seekTo(startMs.coerceAtLeast(0L))
                return true
            }
            if (source == null) return false
            exo.stop()
            exo.clearMediaItems()
            hasFirstFrame = false
            loadedKey = key
            exo.setMediaSource(source, startMs.coerceAtLeast(0L))
            exo.playWhenReady = false
            exo.setScrubbingModeEnabled(true)
            exo.prepare()
            true
        } catch (e: Exception) {
            AppLog.e("echo-seek-preview-load-fail: ${e.message}")
            loadedKey = null
            false
        }
    }

    @OptIn(UnstableApi::class)
    fun suspend() {
        player?.let {
            it.playWhenReady = false
            it.setScrubbingModeEnabled(false)
        }
    }

    fun seekTo(targetMs: Long) {
        player?.seekTo(targetMs.coerceAtLeast(0L))
    }

    @OptIn(UnstableApi::class)
    fun stop() {
        player?.let {
            it.setScrubbingModeEnabled(false)
            it.stop()
            it.clearMediaItems()
        }
        loadedKey = null
        hasFirstFrame = false
        videoWidth = 0
        videoHeight = 0
    }

    fun attachSurface() {
        player?.setVideoTextureView(textureView)
    }

    fun release() {
        stop()
        player?.release()
        player = null
    }

    private fun ensurePlayer(): ExoPlayer {
        player?.let { return it }
        val trackSelector = DefaultTrackSelector(appContext)
        trackSelector.parameters = trackSelector.buildUponParameters()
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .setMaxVideoSize(854, 480)
            .build()
        val renderersFactory = DefaultRenderersFactory(appContext)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(1_000, 6_000, 250, 250)
            .build()
        val exo = ExoPlayer.Builder(appContext, renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build()
        exo.volume = 0f
        exo.playWhenReady = false
        exo.setSeekParameters(SeekParameters.CLOSEST_SYNC)
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                AppLog.e("echo-seek-preview-error: ${error.errorCodeName}")
                onError?.invoke()
            }

            override fun onRenderedFirstFrame() {
                hasFirstFrame = true
                onFirstFrame?.invoke()
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
                applyCenterCrop()
            }
        })
        player = exo
        return exo
    }

    private fun applyCenterCrop() {
        val viewWidth = textureView.width
        val viewHeight = textureView.height
        if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
        val viewAspect = viewWidth.toFloat() / viewHeight
        val videoAspect = videoWidth.toFloat() / videoHeight
        val matrix = Matrix()
        if (videoAspect > viewAspect) {
            val scaleX = videoAspect / viewAspect
            matrix.setScale(scaleX, 1f, viewWidth / 2f, viewHeight / 2f)
        } else if (videoAspect < viewAspect) {
            val scaleY = viewAspect / videoAspect
            matrix.setScale(1f, scaleY, viewWidth / 2f, viewHeight / 2f)
        }
        textureView.setTransform(matrix)
    }
}
