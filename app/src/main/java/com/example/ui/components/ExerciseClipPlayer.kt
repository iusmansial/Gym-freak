package com.example.ui.components

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.graphics.drawable.AnimatedImageDrawable
import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.ExerciseMotionType
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale

enum class ExerciseClipFormat {
    MP4_VIDEO,
    ANIMATED_WEBP
}

data class ResolvedExerciseClip(
    val assetPath: String,
    val format: ExerciseClipFormat,
    val isDarkVariant: Boolean
)

/**
 * Discovers offline looping exercise clips placed under `app/src/main/assets/exercise_clips/`.
 *
 * File naming matches lowercase [ExerciseMotionType.name]:
 * - Preferred: `<motion>_dark.mp4` (in Dark theme) or `<motion>.mp4` (hardware-decoded, API 24+, supports 0.5x/1x speed + phase scrubbing)
 * - Alternative: `<motion>_dark.webp` or `<motion>.webp` (transparent Animated WebP on API 28+)
 */
object ExerciseClipRegistry {
    const val ASSETS_DIR = "exercise_clips"

    @Volatile
    private var cachedFiles: Set<String>? = null

    fun clipBaseName(motionType: ExerciseMotionType): String =
        motionType.name.lowercase(Locale.ROOT)

    fun listClipFiles(context: Context): Set<String> {
        cachedFiles?.let { return it }
        val discovered = runCatching {
            context.assets.list(ASSETS_DIR)?.toSet().orEmpty()
        }.getOrDefault(emptySet())
        cachedFiles = discovered
        return discovered
    }

    internal fun clearCacheForTest() {
        cachedFiles = null
    }

    fun resolveFromSet(
        availableFiles: Set<String>,
        motionType: ExerciseMotionType,
        isDark: Boolean,
        sdkInt: Int = Build.VERSION.SDK_INT
    ): ResolvedExerciseClip? {
        if (availableFiles.isEmpty()) return null
        val base = clipBaseName(motionType)

        // 1. Hardware-decoded MP4 video (supports API 24+, slow-mo 0.5x, exact phase seeking, silent loop)
        if (isDark && "${base}_dark.mp4" in availableFiles) {
            return ResolvedExerciseClip("$ASSETS_DIR/${base}_dark.mp4", ExerciseClipFormat.MP4_VIDEO, isDarkVariant = true)
        }
        if ("$base.mp4" in availableFiles) {
            return ResolvedExerciseClip("$ASSETS_DIR/$base.mp4", ExerciseClipFormat.MP4_VIDEO, isDarkVariant = false)
        }

        // 2. Native Animated WebP (API 28+ ImageDecoder, supports RGBA transparency)
        if (sdkInt >= Build.VERSION_CODES.P) {
            if (isDark && "${base}_dark.webp" in availableFiles) {
                return ResolvedExerciseClip("$ASSETS_DIR/${base}_dark.webp", ExerciseClipFormat.ANIMATED_WEBP, isDarkVariant = true)
            }
            if ("$base.webp" in availableFiles) {
                return ResolvedExerciseClip("$ASSETS_DIR/$base.webp", ExerciseClipFormat.ANIMATED_WEBP, isDarkVariant = false)
            }
        }
        return null
    }

    fun resolve(
        context: Context,
        motionType: ExerciseMotionType,
        isDark: Boolean
    ): ResolvedExerciseClip? = resolveFromSet(
        availableFiles = listClipFiles(context),
        motionType = motionType,
        isDark = isDark
    )
}

/**
 * Pure scale/translation math for fitting a video cleanly inside a [TextureView] with zero distortion.
 */
internal data class FitCenterTransform(
    val scaleX: Float,
    val scaleY: Float,
    val pivotX: Float,
    val pivotY: Float
)

internal fun computeFitCenterTransform(
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
): FitCenterTransform {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) {
        return FitCenterTransform(1f, 1f, 0f, 0f)
    }
    val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    } else {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    }
    return FitCenterTransform(
        scaleX = scaleX,
        scaleY = scaleY,
        pivotX = viewWidth / 2f,
        pivotY = viewHeight / 2f
    )
}

internal fun computeSeekMillis(durationMs: Int, normalizedProgress: Float): Int {
    if (durationMs <= 0) return 0
    val clamped = normalizedProgress.coerceIn(0f, 0.99f)
    return (durationMs * clamped).toInt().coerceIn(0, (durationMs - 1).coerceAtLeast(0))
}

/**
 * Hardware-accelerated silent looping MP4 stage (`TextureView` + `MediaPlayer`).
 *
 * - Never requests audio focus and mutes output (`0f, 0f`) so the user's gym music/Spotify is never interrupted.
 * - Supports true `0.5x / 1.0x` playback speed, exact Play/Pause, and interactive Phase Pill millisecond seeking.
 * - Shows a crisp fallback poster until the first decoded video frame renders (`MEDIA_INFO_VIDEO_RENDERING_START`)
 *   so there is never a black flash when opening the Exercise Guide sheet.
 */
@Composable
internal fun ExerciseVideoClipStage(
    clip: ResolvedExerciseClip,
    fallbackFrames: IllustratedExerciseFrames?,
    exerciseName: String,
    isPlaying: Boolean,
    slowMo: Boolean,
    seekRequestId: Int,
    seekTargetProgress: Float,
    cycleProgress: Float,
    isDark: Boolean,
    accentColor: Color,
    onPlaybackProgress: (Float) -> Unit,
    onPlaybackError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestSlowMo by rememberUpdatedState(slowMo)
    val latestOnProgress by rememberUpdatedState(onPlaybackProgress)
    val latestOnError by rememberUpdatedState(onPlaybackError)

    var firstFrameRendered by remember(clip.assetPath) { mutableStateOf(false) }
    var mediaPlayerRef by remember(clip.assetPath) { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember(clip.assetPath) { mutableStateOf(false) }
    var cachedDurationMs by remember(clip.assetPath) { mutableIntStateOf(0) }
    var surfaceRef by remember(clip.assetPath) { mutableStateOf<Surface?>(null) }
    var videoDims by remember(clip.assetPath) { mutableStateOf(0 to 0) }

    // Pure solid white studio backdrop matches white-studio MP4 clips seamlessly (zero inner box seam)
    val stageBackdrop = when {
        clip.isDarkVariant -> Color(0xFF13161E)
        else -> Color(0xFFFFFFFF)
    }

    fun applyTransform(tv: TextureView, vw: Int, vh: Int) {
        if (tv.width <= 0 || tv.height <= 0 || vw <= 0 || vh <= 0) return
        val t = computeFitCenterTransform(tv.width, tv.height, vw, vh)
        val matrix = Matrix().apply {
            setScale(t.scaleX, t.scaleY, t.pivotX, t.pivotY)
        }
        tv.setTransform(matrix)
    }

    fun applySpeedSafely(mp: MediaPlayer, slow: Boolean, keepPaused: Boolean = false) {
        runCatching {
            val targetSpeed = if (slow) 0.5f else 1.0f
            val params = mp.playbackParams
            if (params.speed != targetSpeed) {
                mp.playbackParams = params.setSpeed(targetSpeed)
                // On Android, setting a non-zero playback speed auto-starts a paused MediaPlayer.
                if (keepPaused && mp.isPlaying) {
                    mp.pause()
                }
            }
        }
    }

    fun releasePlayer() {
        isPrepared = false
        cachedDurationMs = 0
        firstFrameRendered = false
        val mp = mediaPlayerRef
        mediaPlayerRef = null
        if (mp != null) {
            try {
                runCatching { if (mp.isPlaying) mp.stop() }
                runCatching { mp.reset() }
            } finally {
                runCatching { mp.release() }
            }
        }
        val sf = surfaceRef
        surfaceRef = null
        runCatching { sf?.release() }
    }

    // Apply Play/Pause & Speed updates live
    LaunchedEffect(isPrepared, isPlaying, slowMo) {
        val mp = mediaPlayerRef ?: return@LaunchedEffect
        if (!isPrepared) return@LaunchedEffect
        runCatching {
            if (isPlaying) {
                applySpeedSafely(mp, slowMo, keepPaused = false)
                if (!mp.isPlaying) mp.start()
            } else {
                if (mp.isPlaying) mp.pause()
            }
        }
    }

    // Apply interactive Phase Pill millisecond seek
    LaunchedEffect(seekRequestId, isPrepared) {
        if (seekRequestId <= 0 || !isPrepared) return@LaunchedEffect
        val mp = mediaPlayerRef ?: return@LaunchedEffect
        runCatching {
            val dur = if (cachedDurationMs > 0) cachedDurationMs else mp.duration
            val targetMs = computeSeekMillis(dur, seekTargetProgress)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mp.seekTo(targetMs.toLong(), MediaPlayer.SEEK_CLOSEST)
            } else {
                mp.seekTo(targetMs)
            }
        }
    }

    // Poll real video progress at ~15 Hz (matches clip cadence without 60-120Hz main-thread Binder IPC)
    LaunchedEffect(isPrepared, isPlaying, clip.assetPath) {
        if (!isPrepared || !isPlaying) return@LaunchedEffect
        while (isActive) {
            val mp = mediaPlayerRef
            val dur = cachedDurationMs
            if (mp != null && isPrepared && dur > 0) {
                runCatching {
                    latestOnProgress((mp.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f))
                }
            }
            delay(66L)
        }
    }

    // Pause cleanly on app background & release on dispose to prevent MediaCodec leaks
    DisposableEffect(lifecycleOwner, clip.assetPath) {
        val observer = LifecycleEventObserver { _, event ->
            val mp = mediaPlayerRef ?: return@LifecycleEventObserver
            if (!isPrepared) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching { if (mp.isPlaying) mp.pause() }
                Lifecycle.Event.ON_RESUME -> runCatching {
                    if (latestIsPlaying && !mp.isPlaying) {
                        applySpeedSafely(mp, latestSlowMo)
                        mp.start()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayer()
        }
    }

    Box(
        modifier = modifier
            .background(stageBackdrop)
            .testTag("exercise_video_clip_stage"),
        contentAlignment = Alignment.Center
    ) {
        key(clip.assetPath) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (firstFrameRendered) 1f else 0f },
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = true
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                releasePlayer()
                                val sf = Surface(st)
                                surfaceRef = sf
                                val mp = MediaPlayer()
                                mediaPlayerRef = mp
                                val preparedOk = runCatching {
                                    ctx.assets.openFd(clip.assetPath).use { afd ->
                                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                    }
                                    mp.setSurface(sf)
                                    mp.isLooping = true
                                    mp.setVolume(0f, 0f)
                                    mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                        videoDims = vw to vh
                                        applyTransform(this@apply, vw, vh)
                                    }
                                    mp.setOnInfoListener { _, what, _ ->
                                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                            firstFrameRendered = true
                                        }
                                        false
                                    }
                                    mp.setOnErrorListener { failedMp, _, _ ->
                                        if (mediaPlayerRef === failedMp) {
                                            releasePlayer()
                                        } else {
                                            runCatching { failedMp.release() }
                                        }
                                        latestOnError()
                                        true
                                    }
                                    mp.setOnPreparedListener { readyMp ->
                                        if (mediaPlayerRef !== readyMp) {
                                            runCatching { readyMp.release() }
                                            return@setOnPreparedListener
                                        }
                                        isPrepared = true
                                        cachedDurationMs = runCatching { readyMp.duration }.getOrDefault(0).coerceAtLeast(0)
                                        readyMp.setVolume(0f, 0f)
                                        val vw = readyMp.videoWidth
                                        val vh = readyMp.videoHeight
                                        if (vw > 0 && vh > 0) {
                                            videoDims = vw to vh
                                            applyTransform(this@apply, vw, vh)
                                        }
                                        if (latestIsPlaying) {
                                            applySpeedSafely(readyMp, latestSlowMo, keepPaused = false)
                                            runCatching { if (!readyMp.isPlaying) readyMp.start() }
                                        } else {
                                            runCatching { readyMp.seekTo(0) }
                                            firstFrameRendered = true
                                        }
                                    }
                                    mp.prepareAsync()
                                }.isSuccess
                                if (!preparedOk) {
                                    releasePlayer()
                                    latestOnError()
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                                applyTransform(this@apply, videoDims.first, videoDims.second)
                            }

                            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                releasePlayer()
                                return true
                            }

                            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {
                                if (!firstFrameRendered) firstFrameRendered = true
                            }
                        }
                    }
                },
                update = { _ -> }
            )
        }

        // Seamless instant poster frame until MediaPlayer renders frame 0 (eliminates black flash)
        if (!firstFrameRendered && fallbackFrames != null) {
            Image(
                painter = painterResource(id = fallbackFrames.poseAtZeroRes),
                contentDescription = "$exerciseName preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Subtle live progress track along the bottom edge
        val trackBg = if (clip.isDarkVariant) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.5.dp)
                .background(trackBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cycleProgress.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .background(accentColor.copy(alpha = 0.80f))
            )
        }
    }
}

/**
 * Native API 28+ Animated WebP stage using Android's built-in [android.graphics.ImageDecoder]
 * (supports transparent RGBA cutouts with zero third-party decoder bloat).
 */
@Composable
internal fun ExerciseAnimatedWebpStage(
    clip: ResolvedExerciseClip,
    exerciseName: String,
    isPlaying: Boolean,
    isDark: Boolean,
    accentColor: Color,
    cycleProgress: Float,
    onPlaybackError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestOnError by rememberUpdatedState(onPlaybackError)
    val drawable = remember(clip.assetPath) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val source = android.graphics.ImageDecoder.createSource(context.assets, clip.assetPath)
                android.graphics.ImageDecoder.decodeDrawable(source)
            }.getOrNull()
        } else {
            null
        }
    }

    LaunchedEffect(drawable) {
        if (drawable == null) {
            latestOnError()
        }
    }

    DisposableEffect(drawable) {
        onDispose {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
                drawable.stop()
            }
        }
    }

    LaunchedEffect(drawable, isPlaying) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
            if (isPlaying) {
                if (!drawable.isRunning) drawable.start()
            } else {
                if (drawable.isRunning) drawable.stop()
            }
        }
    }

    Box(
        modifier = modifier.testTag("exercise_webp_clip_stage"),
        contentAlignment = Alignment.Center
    ) {
        if (drawable != null) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        contentDescription = "$exerciseName animated demonstration"
                        setImageDrawable(drawable)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable && isPlaying) {
                            drawable.start()
                        }
                    }
                },
                update = { iv ->
                    if (iv.drawable !== drawable) {
                        iv.setImageDrawable(drawable)
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cycleProgress.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .background(accentColor.copy(alpha = 0.72f))
            )
        }
    }
}
