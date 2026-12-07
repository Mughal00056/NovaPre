package com.example.ui.editor

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Square
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.LayerType
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import com.example.engine.MediaMetadataHelper
import com.example.ui.screens.formatTimecode
import com.example.ui.theme.EditorClipAudio
import com.example.ui.theme.EditorClipEffect
import com.example.ui.theme.EditorClipGreen
import com.example.ui.theme.EditorClipText
import com.example.ui.theme.EditorTimelineBg
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun EditorTimelinePanel(
    project: VideoProject,
    playheadMs: Long,
    selectedClipId: String?,
    showWaveforms: Boolean,
    onSeekTo: (Long) -> Unit,
    onSelectClip: (String?) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveClip: (String, Long) -> Unit,
    onTrimClipRight: (String, Long) -> Unit,
    onCollapseToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pxPerSecond by remember { mutableFloatStateOf(72f) }
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val totalMs = project.totalDurationMs.coerceAtLeast(6000L)
    val trackWidthDp = ((totalMs / 1000f) * pxPerSecond + 220f).dp
    val headerWidth = 94.dp

    val clipsGroupedByTrack = remember(project.clips) {
        val grouped = project.clips.groupBy { it.trackIndex }
        val keys = (grouped.keys + listOf(0, 3)).distinct().sorted()
        keys.map { idx -> idx to (grouped[idx] ?: emptyList()) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorTimelineBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Timecode + Ruler Header matching Screenshots 1 & 25
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(Color(0xFF0E101E)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .width(headerWidth)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onCollapseToggle, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Collapse", tint = NovaTextSecondary, modifier = Modifier.size(18.dp))
                    }
                    Row {
                        IconButton(
                            onClick = { pxPerSecond = (pxPerSecond * 0.8f).coerceAtLeast(36f) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out timeline", tint = NovaTextSecondary, modifier = Modifier.size(15.dp))
                        }
                        IconButton(
                            onClick = { pxPerSecond = (pxPerSecond * 1.25f).coerceAtMost(180f) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in timeline", tint = NovaTextSecondary, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(scrollState)
                        .pointerInput(pxPerSecond) {
                            detectTapGestures { offset ->
                                val sec = offset.x / with(density) { pxPerSecond.dp.toPx() }
                                onSeekTo((sec * 1000f).toLong().coerceIn(0L, project.totalDurationMs))
                            }
                        }
                        .pointerInput(pxPerSecond) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val sec = change.position.x / with(density) { pxPerSecond.dp.toPx() }
                                onSeekTo((sec * 1000f).toLong().coerceIn(0L, project.totalDurationMs))
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.width(trackWidthDp).fillMaxHeight()) {
                        val pxPerSec = pxPerSecond.dp.toPx()
                        val totalSecs = (totalMs / 1000L).toInt() + 4
                        for (s in 0..totalSecs) {
                            val x = s * pxPerSec
                            drawLine(
                                color = NovaTextMuted,
                                start = Offset(x, size.height - 14.dp.toPx()),
                                end = Offset(x, size.height),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            for (sub in 1..4) {
                                val sx = x + sub * (pxPerSec / 5f)
                                drawLine(
                                    color = NovaTextMuted.copy(alpha = 0.5f),
                                    start = Offset(sx, size.height - 7.dp.toPx()),
                                    end = Offset(sx, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }
                    }
                }
            }

            if (project.clips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tap + Add below to import video, photos, audio, text, or shapes",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaTextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(clipsGroupedByTrack, key = { it.first }) { (_, clips) ->
                        if (clips.isNotEmpty()) {
                            TimelineTrackRow(
                                clips = clips,
                                selectedClipId = selectedClipId,
                                headerWidth = headerWidth,
                                trackWidthDp = trackWidthDp,
                                pxPerSecond = pxPerSecond,
                                scrollState = scrollState,
                                showWaveforms = showWaveforms,
                                onSelectClip = onSelectClip,
                                onSeekTo = onSeekTo,
                                onToggleVisibility = onToggleVisibility,
                                onToggleLock = onToggleLock,
                                onMoveClip = onMoveClip,
                                onTrimClipRight = onTrimClipRight
                            )
                        }
                    }
                }
            }
        }

        val playheadXOffsetPx = with(density) {
            val basePx = headerWidth.toPx() - scrollState.value
            val timePx = (playheadMs / 1000f) * pxPerSecond.dp.toPx()
            (basePx + timePx).roundToInt()
        }

        // Red Playhead Line matching Screenshots 1, 21, 25
        Box(
            modifier = Modifier
                .offset { IntOffset(playheadXOffsetPx.coerceAtLeast(with(density) { headerWidth.roundToPx() }), 24) }
                .width(2.dp)
                .fillMaxHeight()
                .background(NovaRed)
        )

        // Centered Timecode Pill
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1E2030),
            border = BorderStroke(1.dp, NovaBorder),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
        ) {
            Text(
                text = formatTimecode(playheadMs),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily, fontSize = 13.sp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TimelineTrackRow(
    clips: List<TimelineClip>,
    selectedClipId: String?,
    headerWidth: androidx.compose.ui.unit.Dp,
    trackWidthDp: androidx.compose.ui.unit.Dp,
    pxPerSecond: Float,
    scrollState: androidx.compose.foundation.ScrollState,
    showWaveforms: Boolean,
    onSelectClip: (String?) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveClip: (String, Long) -> Unit,
    onTrimClipRight: (String, Long) -> Unit
) {
    val leadClip = clips.firstOrNull { it.id == selectedClipId } ?: clips.first()
    val density = LocalDensity.current
    var trackExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Green track control header matching XRecorder_20261206_25 & 28
        Row(
            modifier = Modifier
                .width(headerWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                .background(if (leadClip.isVisible) Color(0xFF176037) else NovaSurface)
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = if (trackExpanded) Icons.Filled.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Expand track",
                tint = NovaGreen,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { trackExpanded = !trackExpanded }
            )
            Icon(
                imageVector = if (leadClip.isVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = "Toggle layer visibility",
                tint = if (leadClip.isVisible) NovaGreen else NovaTextMuted,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onToggleVisibility(leadClip.id) }
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.4.dp,
                        color = if (leadClip.isLocked) NovaRed else Color(0xFF6BA583),
                        shape = CircleShape
                    )
                    .background(if (leadClip.isLocked) NovaRed.copy(alpha = 0.25f) else Color.Transparent)
                    .clickable { onToggleLock(leadClip.id) },
                contentAlignment = Alignment.Center
            ) {
                if (leadClip.isLocked) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = NovaRed, modifier = Modifier.size(9.dp))
                }
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF3E6F4E)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (leadClip.type) {
                        LayerType.AUDIO -> Icons.Filled.Audiotrack
                        LayerType.TEXT -> Icons.Filled.TextFields
                        LayerType.SHAPE -> Icons.Filled.Square
                        LayerType.STICKER -> Icons.Filled.Category
                        LayerType.DRAWING -> Icons.Filled.Brush
                        LayerType.ADJUSTMENT -> Icons.Filled.Tune
                        else -> Icons.Filled.Movie
                    },
                    contentDescription = null,
                    tint = Color(0xFFE6E9EF),
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // Scrollable Clip Strip
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .horizontalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .width(trackWidthDp)
                    .fillMaxHeight()
            ) {
                clips.forEach { clip ->
                    val isSelected = clip.id == selectedClipId
                    val startDp = ((clip.timelineStartMs / 1000f) * pxPerSecond).dp
                    val widthDp = (((clip.durationMs / 1000f) * pxPerSecond).coerceAtLeast(36f)).dp
                    val bgColor = when (clip.type) {
                        LayerType.VIDEO, LayerType.IMAGE -> EditorClipGreen
                        LayerType.AUDIO -> EditorClipAudio
                        LayerType.SHAPE -> Color(0xFF8C6E29)
                        LayerType.TEXT, LayerType.STICKER, LayerType.DRAWING -> EditorClipText
                        LayerType.ADJUSTMENT -> EditorClipEffect
                    }

                    TimelineClipItem(
                        clip = clip,
                        isSelected = isSelected,
                        bgColor = bgColor,
                        pxPerSecond = pxPerSecond,
                        showWaveforms = showWaveforms,
                        modifier = Modifier
                            .offset(x = startDp)
                            .width(widthDp)
                            .fillMaxHeight()
                            .padding(vertical = 2.dp),
                        onClick = { onSelectClip(clip.id) },
                        onJumpToKeyframe = { kfLocalMs ->
                            onSelectClip(clip.id)
                            onSeekTo(clip.timelineStartMs + kfLocalMs)
                        },
                        onDragMove = { dxPx ->
                            if (!clip.isLocked) {
                                val deltaMs = ((dxPx / with(density) { pxPerSecond.dp.toPx() }) * 1000f).toLong()
                                onMoveClip(clip.id, (clip.timelineStartMs + deltaMs).coerceAtLeast(0L))
                            }
                        },
                        onDragTrimEnd = { dxPx ->
                            if (!clip.isLocked) {
                                val deltaMs = ((dxPx / with(density) { pxPerSecond.dp.toPx() }) * 1000f).toLong()
                                onTrimClipRight(clip.id, (clip.durationMs + deltaMs).coerceAtLeast(300L))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineClipItem(
    clip: TimelineClip,
    isSelected: Boolean,
    bgColor: Color,
    pxPerSecond: Float,
    showWaveforms: Boolean,
    onClick: () -> Unit,
    onJumpToKeyframe: (Long) -> Unit,
    onDragMove: (Float) -> Unit,
    onDragTrimEnd: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var thumbBitmap by remember(clip.id, clip.mediaUri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(clip.mediaUri, clip.type) {
        if ((clip.type == LayerType.VIDEO || clip.type == LayerType.IMAGE) && clip.mediaUri != null) {
            thumbBitmap = MediaMetadataHelper.getVideoFrameThumbnail(
                context = context,
                uriString = clip.mediaUri,
                timeMs = clip.trimStartMs,
                targetHeightPx = 88
            )
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 2.2.dp else 1.dp,
                color = if (isSelected) NovaGreen else NovaBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .pointerInput(clip.id, clip.isLocked) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragMove(dragAmount.x)
                }
            }
            .clickable(onClick = onClick)
    ) {
        if (thumbBitmap != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(4) {
                    Image(
                        bitmap = thumbBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(end = 1.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x55000000))
            )
        } else if (clip.type == LayerType.AUDIO && showWaveforms) {
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                val barCount = (size.width / 6.dp.toPx()).toInt().coerceIn(8, 80)
                val step = size.width / barCount
                for (i in 0 until barCount) {
                    val hRatio = (0.25f + 0.65f * kotlin.math.abs(sin(i * 0.7f + clip.id.hashCode()))).toFloat()
                    val barH = size.height * hRatio
                    drawLine(
                        color = NovaPurpleLight.copy(alpha = 0.75f),
                        start = Offset(i * step + step / 2f, (size.height - barH) / 2f),
                        end = Offset(i * step + step / 2f, (size.height + barH) / 2f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Clip Name Label
        Text(
            text = clip.name,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 10.dp)
        )

        // Keyframe diamonds & easing segment connector bar matching XRecorder_20261206_27
        if (clip.keyframes.isNotEmpty()) {
            val sortedKfs = remember(clip.keyframes) { clip.keyframes.sortedBy { it.localTimeMs } }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pxPerMs = pxPerSecond.dp.toPx() / 1000f
                val cy = size.height / 2f

                if (sortedKfs.size >= 2) {
                    val x1 = (sortedKfs.first().localTimeMs * pxPerMs).coerceIn(8f, size.width - 8f)
                    val x2 = (sortedKfs.last().localTimeMs * pxPerMs).coerceIn(8f, size.width - 8f)
                    drawLine(
                        color = Color(0xFFFFD54F).copy(alpha = 0.7f),
                        start = Offset(x1, cy),
                        end = Offset(x2, cy),
                        strokeWidth = 4.dp.toPx()
                    )
                }

                sortedKfs.forEach { kf ->
                    val kx = (kf.localTimeMs * pxPerMs).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
                    val r = 6.5.dp.toPx()
                    val diamond = Path().apply {
                        moveTo(kx, cy - r)
                        lineTo(kx + r, cy)
                        lineTo(kx, cy + r)
                        lineTo(kx - r, cy)
                        close()
                    }
                    drawPath(diamond, color = Color(0xFFFFC107))
                    drawPath(diamond, color = Color(0xFF1A1405), style = Stroke(width = 1.4.dp.toPx()))
                }
            }

            sortedKfs.forEach { kf ->
                val kfDp = ((kf.localTimeMs / 1000f) * pxPerSecond).dp - 10.dp
                Box(
                    modifier = Modifier
                        .offset(x = kfDp.coerceAtLeast(0.dp))
                        .size(20.dp)
                        .align(Alignment.CenterStart)
                        .clickable { onJumpToKeyframe(kf.localTimeMs) }
                )
            }
        }

        // Right Trim Handle when selected
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(14.dp)
                    .fillMaxHeight()
                    .background(NovaGreen)
                    .pointerInput(clip.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDragTrimEnd(dragAmount.x)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(18.dp)
                        .background(Color(0xFF0A331E), CircleShape)
                )
            }
        }
    }
}
