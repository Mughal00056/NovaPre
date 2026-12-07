package com.example.ui.editor

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.domain.model.AnimationType
import com.example.domain.model.BlendModeOption
import com.example.domain.model.DrawingStroke
import com.example.domain.model.FillMode
import com.example.domain.model.FilterPreset
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerType
import com.example.domain.model.NormalizedPoint
import com.example.domain.model.PreviewQuality
import com.example.domain.model.ShapeType
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import com.example.ui.theme.EditorCanvasBg
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

@OptIn(UnstableApi::class)
@Composable
fun EditorPreviewCanvas(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?,
    previewQuality: PreviewQuality,
    canvasZoom: Float,
    showRuleOfThirds: Boolean,
    isDrawMode: Boolean,
    brushColorArgb: Long,
    brushWidth: Float,
    onSelectClip: (String?) -> Unit,
    onDragSelectedClip: (dxNorm: Float, dyNorm: Float) -> Unit,
    onAddDrawingStroke: (DrawingStroke) -> Unit,
    onCyclePreviewQuality: () -> Unit,
    onOpenPresetsQuick: () -> Unit,
    onOpenCompositionSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val activeVideoClip = remember(project.clips, playheadMs) {
        project.clips
            .filter { it.isVisible && it.type == LayerType.VIDEO && it.mediaUri != null }
            .firstOrNull { playheadMs in it.timelineStartMs..it.timelineEndMs }
    }

    val activeAudioClip = remember(project.clips, playheadMs) {
        project.clips
            .filter { it.isVisible && !it.isMuted && it.type == LayerType.AUDIO && it.mediaUri != null }
            .firstOrNull { playheadMs in it.timelineStartMs..it.timelineEndMs }
    }

    val videoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }
    val audioPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoPlayer.release()
            audioPlayer.release()
        }
    }

    var currentLoadedVideoUri by remember { mutableStateOf<String?>(null) }
    var currentLoadedAudioUri by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeVideoClip?.id, activeVideoClip?.mediaUri, activeVideoClip?.speed, activeVideoClip?.volume, activeVideoClip?.isMuted, isPlaying) {
        val clip = activeVideoClip
        if (clip?.mediaUri == null) {
            if (videoPlayer.isPlaying) videoPlayer.pause()
            currentLoadedVideoUri = null
        } else {
            if (currentLoadedVideoUri != clip.mediaUri) {
                currentLoadedVideoUri = clip.mediaUri
                videoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(clip.mediaUri)))
                videoPlayer.prepare()
            }
            videoPlayer.volume = if (clip.isMuted) 0f else clip.volume.coerceIn(0f, 1f)
            videoPlayer.playbackParameters = PlaybackParameters(clip.speed.coerceIn(0.25f, 4f))
            val targetPos = (clip.trimStartMs + ((playheadMs - clip.timelineStartMs) * clip.speed).toLong())
                .coerceIn(clip.trimStartMs, clip.trimEndMs)
            if (abs(videoPlayer.currentPosition - targetPos) > 160L) {
                videoPlayer.seekTo(targetPos)
            }
            if (isPlaying && !videoPlayer.isPlaying) {
                videoPlayer.play()
            } else if (!isPlaying && videoPlayer.isPlaying) {
                videoPlayer.pause()
            }
        }
    }

    LaunchedEffect(playheadMs, isPlaying) {
        val clip = activeVideoClip
        if (!isPlaying && clip?.mediaUri != null) {
            val targetPos = (clip.trimStartMs + ((playheadMs - clip.timelineStartMs) * clip.speed).toLong())
                .coerceIn(clip.trimStartMs, clip.trimEndMs)
            if (abs(videoPlayer.currentPosition - targetPos) > 80L) {
                videoPlayer.seekTo(targetPos)
            }
        }
    }

    LaunchedEffect(activeAudioClip?.id, activeAudioClip?.mediaUri, isPlaying, activeAudioClip?.volume, activeAudioClip?.speed) {
        val aClip = activeAudioClip
        if (aClip?.mediaUri == null || !isPlaying) {
            if (audioPlayer.isPlaying) audioPlayer.pause()
            if (aClip == null) currentLoadedAudioUri = null
        } else {
            if (currentLoadedAudioUri != aClip.mediaUri) {
                currentLoadedAudioUri = aClip.mediaUri
                audioPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(aClip.mediaUri)))
                audioPlayer.prepare()
            }
            audioPlayer.volume = aClip.volume.coerceIn(0f, 1f)
            audioPlayer.playbackParameters = PlaybackParameters(aClip.speed.coerceIn(0.25f, 4f))
            val targetPos = (aClip.trimStartMs + ((playheadMs - aClip.timelineStartMs) * aClip.speed).toLong())
                .coerceIn(aClip.trimStartMs, aClip.trimEndMs)
            if (abs(audioPlayer.currentPosition - targetPos) > 160L) {
                audioPlayer.seekTo(targetPos)
            }
            if (!audioPlayer.isPlaying) audioPlayer.play()
        }
    }

    var novaBadgeExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorCanvasBg)
            .clickable(enabled = !isDrawMode) { onSelectClip(null) },
        contentAlignment = Alignment.Center
    ) {
        val (outW, outH) = project.config.outputDimensions()
        val aspectRatio = (outW.toFloat() / outH.coerceAtLeast(1).toFloat()).coerceIn(0.35f, 2.5f)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val containerRatio = maxWidth / maxHeight.coerceAtLeast(1.dp)
            val frameMod = if (containerRatio > aspectRatio) {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(aspectRatio)
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
            }

            Box(
                modifier = frameMod
                    .graphicsLayer(
                        scaleX = canvasZoom,
                        scaleY = canvasZoom
                    )
                    .background(Color(project.config.backgroundOption.colorArgb))
                    .clipToBounds()
            ) {
                if (activeVideoClip != null) {
                    val vClip = activeVideoClip
                    val eval = KeyframeEvaluator.evaluateAt(vClip, playheadMs)
                    val colorMatrix = buildColorMatrix(vClip)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = eval.offsetX * size.width / 2f
                                translationY = eval.offsetY * size.height / 2f
                                scaleX = eval.scaleX * (if (vClip.flipHorizontal) -1f else 1f)
                                scaleY = eval.scaleY * (if (vClip.flipVertical) -1f else 1f)
                                rotationZ = eval.rotationDegrees
                                alpha = eval.opacity
                            }
                            .skewLayer(eval.skewX, eval.skewY)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    useController = false
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    player = videoPlayer
                                }
                            },
                            update = { pv ->
                                if (pv.player !== videoPlayer) pv.player = videoPlayer
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        if (colorMatrix != null || vClip.filterPreset != FilterPreset.NONE) {
                            val tint = presetPreviewTint(vClip.filterPreset)
                            if (tint != Color.Transparent) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(tint)
                                )
                            }
                        }
                    }
                }

                val visibleOverlays = remember(project.clips, playheadMs) {
                    project.clips
                        .filter {
                            it.isVisible &&
                                it.type != LayerType.VIDEO &&
                                it.type != LayerType.AUDIO &&
                                playheadMs in it.timelineStartMs..it.timelineEndMs
                        }
                        .sortedBy { it.trackIndex }
                }

                visibleOverlays.forEach { clip ->
                    OverlayClipPreview(
                        clip = clip,
                        playheadMs = playheadMs,
                        isPlaying = isPlaying,
                        isSelected = clip.id == selectedClipId,
                        onSelect = { onSelectClip(clip.id) },
                        onDrag = { dx, dy -> onDragSelectedClip(dx, dy) }
                    )
                }

                if (activeVideoClip != null && activeVideoClip.id == selectedClipId) {
                    Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                        LayerGizmoOverlay(
                            modifier = Modifier.fillMaxSize(),
                            onDrag = onDragSelectedClip
                        )
                    }
                }

                if (showRuleOfThirds) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridColor = Color.White.copy(alpha = 0.35f)
                        drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1.dp.toPx())
                        drawLine(gridColor, Offset(2f * size.width / 3f, 0f), Offset(2f * size.width / 3f, size.height), 1.dp.toPx())
                        drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1.dp.toPx())
                        drawLine(gridColor, Offset(0f, 2f * size.height / 3f), Offset(size.width, 2f * size.height / 3f), 1.dp.toPx())
                    }
                }

                if (isDrawMode) {
                    val livePoints = remember { mutableStateListOf<NormalizedPoint>() }
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(brushColorArgb, brushWidth) {
                                detectDragGestures(
                                    onDragStart = { pos ->
                                        livePoints.clear()
                                        livePoints.add(
                                            NormalizedPoint(
                                                (pos.x / size.width).coerceIn(0f, 1f),
                                                (pos.y / size.height).coerceIn(0f, 1f)
                                            )
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        livePoints.add(
                                            NormalizedPoint(
                                                (change.position.x / size.width).coerceIn(0f, 1f),
                                                (change.position.y / size.height).coerceIn(0f, 1f)
                                            )
                                        )
                                    },
                                    onDragEnd = {
                                        if (livePoints.size >= 2) {
                                            onAddDrawingStroke(
                                                DrawingStroke(
                                                    points = livePoints.toList(),
                                                    colorArgb = brushColorArgb,
                                                    strokeWidth = brushWidth
                                                )
                                            )
                                        }
                                        livePoints.clear()
                                    }
                                )
                            }
                    ) {
                        if (livePoints.size >= 2) {
                            val path = Path()
                            livePoints.forEachIndexed { idx, pt ->
                                val px = pt.x * size.width
                                val py = pt.y * size.height
                                if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            drawPath(
                                path = path,
                                color = Color(brushColorArgb),
                                style = Stroke(width = brushWidth.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                // White L-Corner Frame Brackets matching Screenshots 1 & 21
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val len = 10.dp.toPx()
                    val stroke = 1.5.dp.toPx()
                    val c = Color.White.copy(alpha = 0.85f)
                    drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke)
                    drawLine(c, Offset(0f, 0f), Offset(0f, len), stroke)
                    drawLine(c, Offset(size.width - len, 0f), Offset(size.width, 0f), stroke)
                    drawLine(c, Offset(size.width, 0f), Offset(size.width, len), stroke)
                    drawLine(c, Offset(0f, size.height - len), Offset(0f, size.height), stroke)
                    drawLine(c, Offset(0f, size.height), Offset(len, size.height), stroke)
                    drawLine(c, Offset(size.width - len, size.height), Offset(size.width, size.height), stroke)
                    drawLine(c, Offset(size.width, size.height - len), Offset(size.width, size.height), stroke)
                }
            }
        }

        // Top-right "Nova v" Quick Menu badge matching Screenshot 1
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Surface(
                onClick = { novaBadgeExpanded = true },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xCC1B1D24)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.GridView, contentDescription = null, tint = NovaTextPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nova", style = MaterialTheme.typography.labelMedium, color = NovaTextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(14.dp))
                }
            }
            DropdownMenu(
                expanded = novaBadgeExpanded,
                onDismissRequest = { novaBadgeExpanded = false },
                containerColor = NovaSurfaceCard
            ) {
                DropdownMenuItem(
                    text = { Text("Composition settings", color = NovaTextPrimary) },
                    onClick = { novaBadgeExpanded = false; onOpenCompositionSettings() }
                )
                DropdownMenuItem(
                    text = { Text("Browse Presets", color = NovaTextPrimary) },
                    onClick = { novaBadgeExpanded = false; onOpenPresetsQuick() }
                )
            }
        }

        // Bottom-right "1/2" Preview Quality toggle matching Screenshot 1
        Surface(
            onClick = onCyclePreviewQuality,
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC1B1D24),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Text(
                text = previewQuality.label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = NovaTextPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

private fun Modifier.skewLayer(skewXDeg: Float, skewYDeg: Float): Modifier {
    if (abs(skewXDeg) < 0.05f && abs(skewYDeg) < 0.05f) return this
    return this.drawWithContent {
        val kx = tan(Math.toRadians(skewXDeg.coerceIn(-65f, 65f).toDouble())).toFloat()
        val ky = tan(Math.toRadians(skewYDeg.coerceIn(-65f, 65f).toDouble())).toFloat()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val nc = drawContext.canvas.nativeCanvas
        nc.save()
        nc.translate(cx, cy)
        nc.skew(kx, ky)
        nc.translate(-cx, -cy)
        drawContent()
        nc.restore()
    }
}

@Composable
private fun OverlayClipPreview(
    clip: TimelineClip,
    playheadMs: Long,
    isPlaying: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDrag: (Float, Float) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "anim_${clip.id}")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    val eval = KeyframeEvaluator.evaluateAt(clip, playheadMs)
    val elapsedInClip = (playheadMs - clip.timelineStartMs).coerceAtLeast(0L)
    val inProgress = (elapsedInClip / 600f).coerceIn(0f, 1f)

    var extraAlpha = 1f
    var extraScale = 1f
    var extraRot = 0f
    var extraShiftY = 0f
    var extraShiftX = 0f

    when (clip.animationIn) {
        AnimationType.FADE_IN -> extraAlpha = inProgress
        AnimationType.SLIDE_UP -> extraShiftY = (1f - inProgress) * 0.25f
        AnimationType.ZOOM_IN -> extraScale = 0.5f + 0.5f * inProgress
        AnimationType.BOUNCE -> extraShiftY = if (isPlaying) abs(sin(animPhase * PI * 2)).toFloat() * -0.06f else 0f
        AnimationType.SPIN -> extraRot = if (isPlaying) animPhase * 360f else 0f
        AnimationType.PULSE -> extraScale = if (isPlaying) 1f + 0.08f * sin(animPhase * PI * 2).toFloat() else 1f
        AnimationType.SHAKE -> if (isPlaying) {
            extraShiftX = sin(animPhase * PI * 12).toFloat() * 0.025f
            extraShiftY = cos(animPhase * PI * 10).toFloat() * 0.02f
        }
        AnimationType.NONE -> {}
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val canvasW = maxWidth.value
        val canvasH = maxHeight.value

        if (clip.type == LayerType.ADJUSTMENT) {
            val tint = presetPreviewTint(clip.filterPreset)
            if (tint != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tint)
                )
            }
            return@BoxWithConstraints
        }

        if (clip.type == LayerType.DRAWING) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                clip.drawingStrokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path()
                        stroke.points.forEachIndexed { idx, pt ->
                            val px = pt.x * size.width
                            val py = pt.y * size.height
                            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        drawPath(
                            path = path,
                            color = Color(stroke.colorArgb).copy(alpha = eval.opacity * extraAlpha),
                            style = Stroke(width = stroke.strokeWidth.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
            return@BoxWithConstraints
        }

        val composeBlendMode = when (clip.blendMode) {
            BlendModeOption.MULTIPLY -> BlendMode.Multiply
            BlendModeOption.DARKEN, BlendModeOption.DARKER_COLOR -> BlendMode.Darken
            BlendModeOption.COLOR_BURN -> BlendMode.ColorBurn
            BlendModeOption.LIGHTEN -> BlendMode.Lighten
            BlendModeOption.SCREEN -> BlendMode.Screen
            BlendModeOption.COLOR_DODGE -> BlendMode.ColorDodge
            BlendModeOption.ADD -> BlendMode.Plus
            BlendModeOption.OVERLAY -> BlendMode.Overlay
            BlendModeOption.SOFT_LIGHT -> BlendMode.Softlight
            BlendModeOption.HARD_LIGHT -> BlendMode.Hardlight
            else -> BlendMode.SrcOver
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = (eval.offsetX + extraShiftX) * size.width / 2f
                    translationY = (eval.offsetY + extraShiftY) * size.height / 2f
                    scaleX = eval.scaleX * extraScale * (if (clip.flipHorizontal) -1f else 1f)
                    scaleY = eval.scaleY * extraScale * (if (clip.flipVertical) -1f else 1f)
                    rotationZ = eval.rotationDegrees + extraRot
                    alpha = (eval.opacity * extraAlpha).coerceIn(0f, 1f)
                    compositingStrategy = if (clip.blendMode != BlendModeOption.NORMAL) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                }
                .skewLayer(eval.skewX, eval.skewY)
                .pointerInput(clip.id) {
                    detectDragGestures(
                        onDragStart = { onSelect() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val dxNorm = dragAmount.x / (canvasW * 1.5f).coerceAtLeast(100f)
                            val dyNorm = dragAmount.y / (canvasH * 1.5f).coerceAtLeast(100f)
                            onDrag(dxNorm, dyNorm)
                        }
                    )
                }
                .clickable { onSelect() },
            contentAlignment = Alignment.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                when (clip.type) {
                    LayerType.IMAGE -> {
                        val cm = buildColorMatrix(clip)
                        AsyncImage(
                            model = Uri.parse(clip.mediaUri),
                            contentDescription = clip.name,
                            contentScale = ContentScale.Fit,
                            colorFilter = cm?.let { ColorFilter.colorMatrix(it) },
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .clip(RoundedCornerShape(clip.cornerRadius.dp))
                                .then(
                                    if (clip.borderWidth > 0f) {
                                        Modifier.border(clip.borderWidth.dp, Color(clip.borderColorArgb), RoundedCornerShape(clip.cornerRadius.dp))
                                    } else Modifier
                                )
                        )
                    }
                    LayerType.TEXT -> {
                        val fontFamily = when (clip.textFontKey) {
                            "JetBrains Mono" -> JetBrainsMonoFamily
                            "Plus Jakarta Sans" -> PlusJakartaSansFamily
                            else -> SpaceGroteskFamily
                        }
                        Surface(
                            color = Color(clip.textBgColorArgb),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = clip.textContent,
                                fontFamily = fontFamily,
                                fontSize = clip.textSizeSp.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(clip.textColorArgb),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    LayerType.SHAPE -> {
                        Box(
                            modifier = Modifier.size(106.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (clip.fillMode == FillMode.MEDIA && clip.fillMediaUri != null) {
                                AsyncImage(
                                    model = Uri.parse(clip.fillMediaUri),
                                    contentDescription = clip.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(if (clip.shapeType == ShapeType.CIRCLE) 60.dp else clip.cornerRadius.dp))
                                )
                            } else {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val path = buildComposeShapePath(clip.shapeType, size, clip.cornerRadius)
                                    when (clip.fillMode) {
                                        FillMode.NO_FILL -> Unit
                                        FillMode.SOLID -> {
                                            drawPath(
                                                path = path,
                                                color = Color(eval.fillColorArgb),
                                                blendMode = composeBlendMode
                                            )
                                        }
                                        FillMode.GRADIENT -> {
                                            drawPath(
                                                path = path,
                                                brush = Brush.linearGradient(
                                                    colors = listOf(Color(eval.fillColorArgb), Color(clip.gradientEndColorArgb))
                                                ),
                                                blendMode = composeBlendMode
                                            )
                                        }
                                        FillMode.MEDIA -> {
                                            drawPath(path = path, color = Color(eval.fillColorArgb))
                                        }
                                    }
                                    if (clip.borderWidth > 0f || clip.fillMode == FillMode.NO_FILL) {
                                        drawPath(
                                            path = path,
                                            color = Color(clip.borderColorArgb),
                                            style = Stroke(width = (if (clip.borderWidth > 0f) clip.borderWidth else 1.5f).dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }
                    LayerType.STICKER -> {
                        Text(
                            text = clip.stickerSymbol,
                            fontSize = 54.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {}
                }

                if (isSelected) {
                    val gizmoSize = if (clip.type == LayerType.SHAPE) 106.dp else 170.dp
                    LayerGizmoOverlay(
                        modifier = Modifier.size(gizmoSize),
                        onDrag = onDrag
                    )
                }
            }
        }
    }
}

@Composable
private fun LayerGizmoOverlay(
    modifier: Modifier = Modifier,
    onDrag: (Float, Float) -> Unit
) {
    // Exact bounding box gizmo from XRecorder_20261206_21..28 screenshots
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onDrag(dragAmount.x / 400f, dragAmount.y / 600f)
            }
        }
    ) {
        val w = size.width
        val h = size.height
        val strokeW = 1.3.dp.toPx()

        // Outer crisp bounding rectangle
        drawRect(
            color = Color(0xCC3B4C7A),
            style = Stroke(width = strokeW)
        )

        // Top blue stem handle
        val stemLen = 12.dp.toPx()
        drawLine(Color.White.copy(alpha = 0.7f), Offset(w / 2f, 0f), Offset(w / 2f, -stemLen), strokeW)
        drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(w / 2f, -stemLen))
        drawCircle(NovaBlue, radius = 2.dp.toPx(), center = Offset(w / 2f, -stemLen))

        // Bottom red stem handle
        drawLine(Color.White.copy(alpha = 0.7f), Offset(w / 2f, h), Offset(w / 2f, h + stemLen), strokeW)
        drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(w / 2f, h + stemLen))
        drawCircle(NovaRed, radius = 2.dp.toPx(), center = Offset(w / 2f, h + stemLen))

        // Right green stem handle
        drawLine(Color.White.copy(alpha = 0.7f), Offset(w, h / 2f), Offset(w + stemLen, h / 2f), strokeW)
        drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(w + stemLen, h / 2f))
        drawCircle(NovaGreen, radius = 2.dp.toPx(), center = Offset(w + stemLen, h / 2f))

        // 4 white corner circles with blue border
        val cornerRad = 3.8.dp.toPx()
        listOf(
            Offset(0f, 0f),
            Offset(w, 0f),
            Offset(0f, h),
            Offset(w, h)
        ).forEach { pt ->
            drawCircle(Color.White, radius = cornerRad, center = pt)
            drawCircle(NovaBlue, radius = cornerRad, center = pt, style = Stroke(width = 1.dp.toPx()))
        }

        // 4 small white mid-edge squares
        val sq = 5.5.dp.toPx()
        listOf(
            Offset(w / 2f - sq / 2f, -sq / 2f),
            Offset(w / 2f - sq / 2f, h - sq / 2f),
            Offset(-sq / 2f, h / 2f - sq / 2f),
            Offset(w - sq / 2f, h / 2f - sq / 2f)
        ).forEach { topLeft ->
            drawRect(Color.White, topLeft = topLeft, size = Size(sq, sq))
            drawRect(Color(0xFF475569), topLeft = topLeft, size = Size(sq, sq), style = Stroke(width = 0.8.dp.toPx()))
        }

        // Center yellow pivot crosshair + tilted small diamond
        val cx = w / 2f
        val cy = h / 2f
        drawCircle(NovaAmber, radius = 4.5.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 1.3.dp.toPx()))
        drawLine(NovaAmber, Offset(cx - 7.dp.toPx(), cy), Offset(cx + 7.dp.toPx(), cy), 1.dp.toPx())
        drawLine(NovaAmber, Offset(cx, cy - 7.dp.toPx()), Offset(cx, cy + 7.dp.toPx()), 1.dp.toPx())

        val dOff = 10.dp.toPx()
        val dr = 3.8.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx + dOff, cy + dOff - dr)
            lineTo(cx + dOff + dr, cy + dOff)
            lineTo(cx + dOff, cy + dOff + dr)
            lineTo(cx + dOff - dr, cy + dOff)
            close()
        }
        drawPath(diamond, color = Color.White)
        drawPath(diamond, color = Color(0xFF334155), style = Stroke(width = 1.dp.toPx()))
    }
}

private fun buildComposeShapePath(type: ShapeType, size: Size, cornerRadiusDp: Float): Path {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) / 2f
    val cr = (cornerRadiusDp / 48f) * r
    val path = Path()
    when (type) {
        ShapeType.SQUARE -> {
            if (cr > 1f) {
                path.addRoundRect(RoundRect(0f, 0f, w, h, cr, cr))
            } else {
                path.addRect(Rect(0f, 0f, w, h))
            }
        }
        ShapeType.RECTANGLE -> path.addRect(Rect(0f, h * 0.15f, w, h * 0.85f))
        ShapeType.ROUNDED_RECT -> {
            val rr = maxOf(r * 0.28f, cr)
            path.addRoundRect(RoundRect(0f, h * 0.15f, w, h * 0.85f, rr, rr))
        }
        ShapeType.CIRCLE -> path.addOval(Rect(cx - r, cy - r, cx + r, cy + r))
        ShapeType.TRIANGLE -> {
            path.moveTo(cx, 0f)
            path.lineTo(w, h)
            path.lineTo(0f, h)
            path.close()
        }
        ShapeType.STAR -> {
            val inner = r * 0.44f
            for (i in 0 until 10) {
                val rad = if (i % 2 == 0) r else inner
                val a = -PI / 2 + i * PI / 5
                val px = cx + (rad * cos(a)).toFloat()
                val py = cy + (rad * sin(a)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
        }
        ShapeType.HEXAGON -> {
            for (i in 0 until 6) {
                val a = i * PI / 3
                val px = cx + (r * cos(a)).toFloat()
                val py = cy + (r * sin(a)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
        }
        ShapeType.ARROW -> {
            path.moveTo(0f, h * 0.35f)
            path.lineTo(w * 0.58f, h * 0.35f)
            path.lineTo(w * 0.58f, h * 0.12f)
            path.lineTo(w, h * 0.5f)
            path.lineTo(w * 0.58f, h * 0.88f)
            path.lineTo(w * 0.58f, h * 0.65f)
            path.lineTo(0f, h * 0.65f)
            path.close()
        }
        ShapeType.HEART -> {
            path.moveTo(cx, h * 0.92f)
            path.cubicTo(-w * 0.1f, h * 0.5f, w * 0.12f, 0f, cx, h * 0.3f)
            path.cubicTo(w * 0.88f, 0f, w * 1.1f, h * 0.5f, cx, h * 0.92f)
            path.close()
        }
    }
    return path
}

private fun buildColorMatrix(clip: TimelineClip): ColorMatrix? {
    if (clip.filterPreset == FilterPreset.NONE &&
        clip.brightness == 0f &&
        clip.contrast == 0f &&
        clip.saturation == 0f
    ) return null

    val cm = ColorMatrix()
    when (clip.filterPreset) {
        FilterPreset.BW, FilterPreset.NOIR -> cm.setToSaturation(0f)
        FilterPreset.VINTAGE -> cm.setToSaturation(0.65f)
        FilterPreset.VIVID, FilterPreset.CYBER -> cm.setToSaturation(1.45f)
        else -> if (clip.saturation != 0f) cm.setToSaturation((1f + clip.saturation).coerceIn(0f, 2f))
    }
    return cm
}

private fun presetPreviewTint(preset: FilterPreset): Color = when (preset) {
    FilterPreset.DARK_CC -> Color(0x38050610)
    FilterPreset.WARM -> Color(0x28FF7043)
    FilterPreset.COOL -> Color(0x2829B6F6)
    FilterPreset.VINTAGE -> Color(0x28A1887F)
    FilterPreset.CYBER -> Color(0x309C27B0)
    FilterPreset.DREAMY -> Color(0x22FFFFFF)
    FilterPreset.NOIR -> Color(0x30000000)
    else -> Color.Transparent
}
