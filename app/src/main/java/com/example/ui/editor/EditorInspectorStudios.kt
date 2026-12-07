package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.CropDin
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BlendCategory
import com.example.domain.model.BlendModeOption
import com.example.domain.model.EvaluatedClipState
import com.example.domain.model.FillMode
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerKeyframe
import com.example.domain.model.MotionLoopType
import com.example.domain.model.TimelineClip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaDivider
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class TransformMode { POSITION, ROTATION, SCALE, SKEW }

@Composable
fun StudioLeftKeyframeRail(
    hasKeyframeAtPlayhead: Boolean,
    hasCurveAvailable: Boolean,
    onBack: () -> Unit,
    onToggleKeyframe: () -> Unit,
    onOpenCurveEditor: () -> Unit,
    onMoreClick: (() -> Unit)? = null,
    moreMenuContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .width(52.dp)
            .fillMaxHeight()
            .background(Color(0xFF0E1220))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaTextPrimary)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Keyframe diamond-plus icon matching screenshots 21, 22, 25, 29, 19
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasKeyframeAtPlayhead) Color(0x33FFC107) else Color.Transparent)
                    .clickable(onClick = onToggleKeyframe),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = 9.dp.toPx()
                    val diamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    if (hasKeyframeAtPlayhead) {
                        drawPath(diamond, color = Color(0xFFFFC107))
                    } else {
                        drawPath(diamond, color = NovaTextPrimary, style = Stroke(width = 1.8.dp.toPx()))
                        drawLine(NovaTextPrimary, Offset(cx - 4.dp.toPx(), cy), Offset(cx + 4.dp.toPx(), cy), 1.6.dp.toPx())
                        drawLine(NovaTextPrimary, Offset(cx, cy - 4.dp.toPx()), Offset(cx, cy + 4.dp.toPx()), 1.6.dp.toPx())
                    }
                }
            }

            // Bezier Curve Editor Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = hasCurveAvailable, onClick = onOpenCurveEditor),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val c = if (hasCurveAvailable) NovaTextPrimary else NovaTextMuted.copy(alpha = 0.45f)
                    drawRect(
                        color = c,
                        style = Stroke(
                            width = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
                        )
                    )
                    val path = Path().apply {
                        moveTo(2.dp.toPx(), size.height - 3.dp.toPx())
                        cubicTo(
                            size.width * 0.55f, size.height - 2.dp.toPx(),
                            size.width * 0.45f, 2.dp.toPx(),
                            size.width - 2.dp.toPx(), 3.dp.toPx()
                        )
                    }
                    drawPath(path, color = c, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                }
            }
        }

        if (onMoreClick != null) {
            Box {
                IconButton(onClick = onMoreClick, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.MoreHoriz, contentDescription = "More options", tint = NovaTextPrimary)
                }
                moreMenuContent?.invoke()
            }
        } else {
            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
fun MoveTransformStudioPanel(
    clip: TimelineClip,
    evaluated: EvaluatedClipState,
    playheadMs: Long,
    onUpdateClipKeyframeAware: ((TimelineClip) -> TimelineClip) -> Unit,
    onToggleKeyframe: () -> Unit,
    onOpenCurveEditor: () -> Unit,
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf(TransformMode.POSITION) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val localMs = (playheadMs - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
    val hasKfHere = clip.keyframes.any { kotlin.math.abs(it.localTimeMs - localMs) <= 100L }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
            .background(Color(0xFF14182B))
    ) {
        StudioLeftKeyframeRail(
            hasKeyframeAtPlayhead = hasKfHere,
            hasCurveAvailable = clip.keyframes.size >= 2,
            onBack = onBack,
            onToggleKeyframe = onToggleKeyframe,
            onOpenCurveEditor = onOpenCurveEditor,
            onMoreClick = { showMoreMenu = true },
            moreMenuContent = {
                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false },
                    containerColor = NovaSurfaceHighest
                ) {
                    DropdownMenuItem(
                        text = { Text("Reset transform", color = NovaTextPrimary) },
                        onClick = {
                            showMoreMenu = false
                            onUpdateClipKeyframeAware {
                                it.copy(offsetX = 0f, offsetY = 0f, zDepth = 0f, scale = 1f, scaleY = 1f, rotationDegrees = 0f, skewX = 0f, skewY = 0f)
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Flip horizontal", color = NovaTextPrimary) },
                        onClick = {
                            showMoreMenu = false
                            onUpdateClipKeyframeAware { it.copy(flipHorizontal = !it.flipHorizontal) }
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Flip vertical", color = NovaTextPrimary) },
                        onClick = {
                            showMoreMenu = false
                            onUpdateClipKeyframeAware { it.copy(flipVertical = !it.flipVertical) }
                        }
                    )
                }
            }
        )

        // Center Workspace with 4 L-Corner Brackets matching Screenshots 21, 22, 25, 26
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(8.dp)
        ) {
            // Subtle white-gray corner brackets around center surface
            Canvas(modifier = Modifier.fillMaxSize()) {
                val len = 10.dp.toPx()
                val stroke = 1.4.dp.toPx()
                val c = Color(0xFFA0A8B8)
                drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke)
                drawLine(c, Offset(0f, 0f), Offset(0f, len), stroke)
                drawLine(c, Offset(size.width - len, 0f), Offset(size.width, 0f), stroke)
                drawLine(c, Offset(size.width, 0f), Offset(size.width, len), stroke)
                drawLine(c, Offset(0f, size.height - len), Offset(0f, size.height), stroke)
                drawLine(c, Offset(0f, size.height), Offset(len, size.height), stroke)
                drawLine(c, Offset(size.width - len, size.height), Offset(size.width, size.height), stroke)
                drawLine(c, Offset(size.width, size.height - len), Offset(size.width, size.height), stroke)
            }

            when (mode) {
                TransformMode.POSITION -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AxisValuePill("X", KeyframeEvaluator.formatSignedDecimal(evaluated.offsetX * 100f), highlight = true)
                            AxisValuePill("Y", KeyframeEvaluator.formatSignedDecimal(evaluated.offsetY * 100f), highlight = true)
                            AxisValuePill("Z", KeyframeEvaluator.formatSignedDecimal(evaluated.zDepth), highlight = false)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(clip.id) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        onUpdateClipKeyframeAware {
                                            it.copy(
                                                offsetX = (evaluated.offsetX + drag.x / 240f).coerceIn(-1.5f, 1.5f),
                                                offsetY = (evaluated.offsetY + drag.y / 320f).coerceIn(-1.5f, 1.5f)
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Slide here to move the layer",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF9EA6B6),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                TransformMode.ROTATION -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AxisValuePill("X", "0,00", highlight = false)
                            AxisValuePill("Y", "0,00", highlight = false)
                            AxisValuePill("Z", KeyframeEvaluator.formatSignedDecimal(evaluated.rotationDegrees), highlight = true, tealPill = true)
                        }

                        // Circular 360 Rotary Dial matching Screenshot 22
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .pointerInput(clip.id) {
                                    detectDragGestures { change, _ ->
                                        change.consume()
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val dx = change.position.x - cx
                                        val dy = change.position.y - cy
                                        val angleDeg = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f + 360f) % 360f
                                        onUpdateClipKeyframeAware {
                                            it.copy(rotationDegrees = angleDeg)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f - 10.dp.toPx()
                                val center = Offset(size.width / 2f, size.height / 2f)
                                drawCircle(color = Color(0xFF646C7E), radius = r, center = center, style = Stroke(width = 1.6.dp.toPx()))
                                for (i in 0 until 24) {
                                    val a = Math.toRadians((i * 15 - 90).toDouble())
                                    val innerR = if (i % 6 == 0) r - 9.dp.toPx() else r - 5.dp.toPx()
                                    drawLine(
                                        color = Color(0xFF646C7E),
                                        start = Offset(center.x + (innerR * cos(a)).toFloat(), center.y + (innerR * sin(a)).toFloat()),
                                        end = Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat()),
                                        strokeWidth = if (i % 6 == 0) 2.dp.toPx() else 1.2.dp.toPx()
                                    )
                                }
                                val activeRad = Math.toRadians((evaluated.rotationDegrees - 90f).toDouble())
                                val hx = center.x + (r * cos(activeRad)).toFloat()
                                val hy = center.y + (r * sin(activeRad)).toFloat()
                                drawLine(NovaGreen.copy(alpha = 0.5f), center, Offset(hx, hy), 1.6.dp.toPx())
                                drawCircle(NovaGreen, radius = 8.dp.toPx(), center = Offset(hx, hy))
                                drawCircle(Color(0xFF14182B), radius = 3.dp.toPx(), center = Offset(hx, hy))
                            }
                            Text(
                                text = "${KeyframeEvaluator.formatSignedDecimal(evaluated.rotationDegrees)}°",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = NovaTextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }

                TransformMode.SCALE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AxisValuePill("X", KeyframeEvaluator.formatSignedDecimal(evaluated.scaleX * 100f), highlight = true)
                            AxisValuePill("Y", KeyframeEvaluator.formatSignedDecimal(evaluated.scaleY * 100f), highlight = true)
                        }

                        // Proportional toggle chip matching Screenshot 26
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Surface(
                                onClick = {
                                    onUpdateClipKeyframeAware {
                                        val nextProp = !it.proportionalScale
                                        it.copy(proportionalScale = nextProp, scaleY = if (nextProp) it.scale else it.scaleY)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (clip.proportionalScale) Color(0xFF1B3A35) else Color(0xFF22273B),
                                border = BorderStroke(1.dp, if (clip.proportionalScale) NovaGreen.copy(alpha = 0.4f) else Color.Transparent)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Link,
                                        contentDescription = "Proportional scale",
                                        tint = if (clip.proportionalScale) NovaGreen else NovaTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Proportional",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (clip.proportionalScale) NovaGreen else NovaTextSecondary
                                    )
                                }
                            }
                        }

                        // Tick-mark Ruler Slider matching Screenshot 26
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Column {
                                Text("X", style = MaterialTheme.typography.labelMedium, color = NovaTextSecondary)
                                Text("Y", style = MaterialTheme.typography.labelMedium, color = NovaTextSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF23273D))
                                    .pointerInput(clip.id, clip.proportionalScale) {
                                        detectHorizontalDragGestures { change, drag ->
                                            change.consume()
                                            onUpdateClipKeyframeAware { c ->
                                                val nextS = (c.scale + drag / 220f).coerceIn(0.15f, 4.0f)
                                                if (c.proportionalScale) c.copy(scale = nextS, scaleY = nextS)
                                                else c.copy(scale = nextS)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
                                    val ticks = 16
                                    val step = size.width / ticks
                                    for (i in 0..ticks) {
                                        val h = if (i % 4 == 0) size.height * 0.48f else size.height * 0.28f
                                        drawLine(
                                            color = Color(0xFF565E78),
                                            start = Offset(i * step, (size.height - h) / 2f),
                                            end = Offset(i * step, (size.height + h) / 2f),
                                            strokeWidth = 1.5.dp.toPx()
                                        )
                                    }
                                    val norm = ((evaluated.scaleX - 0.15f) / 3.85f).coerceIn(0f, 1f)
                                    val cx = norm * size.width
                                    drawLine(NovaGreen, Offset(cx, 2.dp.toPx()), Offset(cx, size.height - 2.dp.toPx()), 3.dp.toPx(), cap = StrokeCap.Round)
                                }
                            }
                        }
                    }
                }

                TransformMode.SKEW -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AxisValuePill("X", KeyframeEvaluator.formatSignedDecimal(evaluated.skewX), highlight = true)
                            AxisValuePill("Y", KeyframeEvaluator.formatSignedDecimal(evaluated.skewY), highlight = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(bottom = 14.dp)) {
                            CenterZeroBidirectionalSlider(
                                axis = "X",
                                value = evaluated.skewX,
                                min = -45f,
                                max = 45f,
                                onChange = { v -> onUpdateClipKeyframeAware { it.copy(skewX = v) } }
                            )
                            CenterZeroBidirectionalSlider(
                                axis = "Y",
                                value = evaluated.skewY,
                                min = -45f,
                                max = 45f,
                                onChange = { v -> onUpdateClipKeyframeAware { it.copy(skewY = v) } }
                            )
                        }
                    }
                }
            }
        }

        // Right Mode Rail matching Screenshots 21, 22, 26, 25
        Column(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight()
                .background(Color(0xFF14182B))
                .padding(vertical = 8.dp, horizontal = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TransformModeIconButton(
                icon = Icons.Filled.OpenWith,
                contentDesc = "Position",
                selected = mode == TransformMode.POSITION
            ) { mode = TransformMode.POSITION }

            TransformModeIconButton(
                icon = Icons.Filled.RotateRight,
                contentDesc = "Rotation",
                selected = mode == TransformMode.ROTATION
            ) { mode = TransformMode.ROTATION }

            TransformModeIconButton(
                icon = Icons.Filled.ZoomOutMap,
                contentDesc = "Scale",
                selected = mode == TransformMode.SCALE
            ) { mode = TransformMode.SCALE }

            TransformModeIconButton(
                icon = Icons.Filled.CropDin,
                contentDesc = "Skew",
                selected = mode == TransformMode.SKEW
            ) { mode = TransformMode.SKEW }
        }
    }
}

@Composable
private fun AxisValuePill(
    axis: String,
    valueText: String,
    highlight: Boolean,
    tealPill: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (tealPill) Color(0xFF193C38) else Color(0xFF23273D)
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily, fontSize = 13.sp),
                color = if (highlight) NovaGreen else Color(0xFFB5BDCD),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(axis, style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary)
    }
}

@Composable
private fun TransformModeIconButton(
    icon: ImageVector,
    contentDesc: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFF202640) else Color.Transparent,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = if (selected) NovaGreen else Color(0xFFD5DBE7), modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun CenterZeroBidirectionalSlider(
    axis: String,
    value: Float,
    min: Float,
    max: Float,
    onChange: (Float) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(axis, style = MaterialTheme.typography.labelMedium, color = NovaTextSecondary)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .pointerInput(axis) {
                    detectHorizontalDragGestures { change, drag ->
                        change.consume()
                        onChange((value + drag * 0.25f).coerceIn(min, max))
                    }
                }
                .pointerInput(axis) {
                    detectTapGestures { offset ->
                        val ratio = ((offset.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
                        onChange(ratio * max)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midX = size.width / 2f
                val barH = 18.dp.toPx()
                val top = (size.height - barH) / 2f
                // Left green decorative fill & right dark track matching Screenshot 25
                drawRoundRect(
                    color = NovaGreen.copy(alpha = 0.85f),
                    topLeft = Offset(0f, top),
                    size = Size(midX - 6.dp.toPx(), barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF2B3048),
                    topLeft = Offset(midX + 6.dp.toPx(), top),
                    size = Size(midX - 6.dp.toPx(), barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                // Active thumb bar based on value
                val ratio = (value / max).coerceIn(-1f, 1f)
                val thumbX = midX + ratio * (midX - 8.dp.toPx())
                drawLine(
                    color = NovaGreen,
                    start = Offset(thumbX, 0f),
                    end = Offset(thumbX, size.height),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(NovaGreen, radius = 2.5.dp.toPx(), center = Offset(size.width - 10.dp.toPx(), size.height / 2f))
            }
        }
    }
}

@Composable
fun EasingCurveStudioPanel(
    activeKeyframe: LayerKeyframe?,
    motionLoop: MotionLoopType,
    hasCopiedCurve: Boolean,
    onUpdateCurve: (Float, Float, Float, Float, Boolean?, Boolean?) -> Unit,
    onCopyCurve: () -> Unit,
    onPasteCurve: (Boolean) -> Unit,
    onCopyFromNeighbor: (Boolean) -> Unit,
    onSelectMotionLoop: (MotionLoopType) -> Unit,
    onBack: () -> Unit
) {
    val p1x = activeKeyframe?.p1x ?: 0.25f
    val p1y = activeKeyframe?.p1y ?: 0.25f
    val p2x = activeKeyframe?.p2x ?: 0.75f
    val p2y = activeKeyframe?.p2y ?: 0.75f
    val curvedPath = activeKeyframe?.curvedPathEnabled ?: false
    val overshoot = activeKeyframe?.overshootEnabled ?: false

    var presetIdx by remember { mutableIntStateOf(0) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showMotionDialog by remember { mutableStateOf(false) }
    val presets = KeyframeEvaluator.curvePresets

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .background(Color(0xFF0B0C14))
    ) {
        // Left Rail matching XRecorder_20261206_24
        Column(
            modifier = Modifier
                .width(52.dp)
                .fillMaxHeight()
                .background(Color(0xFF101320))
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaTextPrimary)
            }
            IconButton(onClick = { showMotionDialog = true }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.Public, contentDescription = "Motion loop", tint = if (motionLoop != MotionLoopType.NONE) NovaGreen else NovaTextPrimary)
            }
            IconButton(
                onClick = {
                    onUpdateCurve(1f - p2x, 1f - p2y, 1f - p1x, 1f - p1y, null, null)
                },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = "Invert curve", tint = NovaTextPrimary)
            }
            Box {
                IconButton(onClick = { showMoreMenu = true }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.MoreHoriz, contentDescription = "Curve options", tint = NovaTextPrimary)
                }
                // Exact 8-item Menu matching XRecorder_20261206_30_ca18b228.jpg
                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false },
                    containerColor = Color(0xFF282B3A)
                ) {
                    DropdownMenuItem(
                        text = { Text("Reset to Default", color = Color.White) },
                        onClick = {
                            showMoreMenu = false
                            onUpdateCurve(0.25f, 0.25f, 0.75f, 0.75f, false, false)
                        }
                    )
                    HorizontalDivider(color = NovaDivider)
                    DropdownMenuItem(
                        text = { Text("Copy Curve", color = Color.White) },
                        onClick = { showMoreMenu = false; onCopyCurve() }
                    )
                    DropdownMenuItem(
                        enabled = hasCopiedCurve,
                        text = { Text("Paste Curve", color = if (hasCopiedCurve) Color.White else NovaTextMuted) },
                        onClick = { showMoreMenu = false; onPasteCurve(false) }
                    )
                    DropdownMenuItem(
                        enabled = hasCopiedCurve,
                        text = { Text("Paste Curve to All Keyframes", color = if (hasCopiedCurve) Color.White else NovaTextMuted) },
                        onClick = { showMoreMenu = false; onPasteCurve(true) }
                    )
                    HorizontalDivider(color = NovaDivider)
                    DropdownMenuItem(
                        text = { Text("Same as Previous Keyframe", color = Color.White) },
                        onClick = { showMoreMenu = false; onCopyFromNeighbor(true) }
                    )
                    DropdownMenuItem(
                        text = { Text("Same as Next Keyframe", color = Color.White) },
                        onClick = { showMoreMenu = false; onCopyFromNeighbor(false) }
                    )
                    HorizontalDivider(color = NovaDivider)
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (curvedPath) "Disable Curved Path" else "Enable Curved Path",
                                color = if (curvedPath) NovaGreen else Color.White
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onUpdateCurve(p1x, p1y, p2x, p2y, !curvedPath, null)
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (overshoot) "Disable Overshoot" else "Enable Overshoot",
                                color = if (overshoot) NovaGreen else Color.White
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onUpdateCurve(p1x, p1y, p2x, p2y, null, !overshoot)
                        }
                    )
                }
            }
        }

        // Center Bezier Graph + Stepper
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 6.dp)
            ) {
                var activeHandle by remember { mutableIntStateOf(0) }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(p1x, p1y, p2x, p2y) {
                            detectDragGestures(
                                onDragStart = { pos ->
                                    val pad = 12.dp.toPx()
                                    val gw = size.width - pad * 2
                                    val gh = size.height - pad * 2
                                    val h1 = Offset(pad + p1x * gw, pad + (1f - p1y) * gh)
                                    val h2 = Offset(pad + p2x * gw, pad + (1f - p2y) * gh)
                                    val d1 = (pos - h1).getDistance()
                                    val d2 = (pos - h2).getDistance()
                                    activeHandle = if (d1 <= d2) 1 else 2
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pad = 12.dp.toPx()
                                    val gw = (size.width - pad * 2).coerceAtLeast(1f)
                                    val gh = (size.height - pad * 2).coerceAtLeast(1f)
                                    val nx = ((change.position.x - pad) / gw).coerceIn(0f, 1f)
                                    val ny = (1f - ((change.position.y - pad) / gh)).coerceIn(if (overshoot) -0.25f else 0f, if (overshoot) 1.25f else 1f)
                                    if (activeHandle == 1) {
                                        onUpdateCurve(nx, ny, p2x, p2y, null, null)
                                    } else {
                                        onUpdateCurve(p1x, p1y, nx, ny, null, null)
                                    }
                                }
                            )
                        }
                ) {
                    val pad = 12.dp.toPx()
                    val gw = size.width - pad * 2
                    val gh = size.height - pad * 2

                    // Subtle grid lines
                    val gridStepX = gw / 8f
                    val gridStepY = gh / 8f
                    for (i in 0..8) {
                        drawLine(Color(0xFF1A1E2D), Offset(pad + i * gridStepX, pad), Offset(pad + i * gridStepX, pad + gh), 1.dp.toPx())
                        drawLine(Color(0xFF1A1E2D), Offset(pad, pad + i * gridStepY), Offset(pad + gw, pad + i * gridStepY), 1.dp.toPx())
                    }

                    // Dashed outer box
                    drawRect(
                        color = Color(0xFF8C94A4),
                        topLeft = Offset(pad, pad),
                        size = Size(gw, gh),
                        style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    )

                    val start = Offset(pad, pad + gh)
                    val end = Offset(pad + gw, pad)
                    val cp1 = Offset(pad + p1x * gw, pad + (1f - p1y) * gh)
                    val cp2 = Offset(pad + p2x * gw, pad + (1f - p2y) * gh)

                    // Handle tangent lines
                    drawLine(Color(0xFF94A3B8), start, cp1, 2.dp.toPx())
                    drawLine(Color(0xFF94A3B8), end, cp2, 2.dp.toPx())

                    // Emerald cubic bezier curve
                    val curve = Path().apply {
                        moveTo(start.x, start.y)
                        cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, end.x, end.y)
                    }
                    drawPath(curve, color = NovaGreen, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                    // Endpoints & Large White Control Handles
                    drawCircle(NovaGreen, radius = 4.dp.toPx(), center = end)
                    drawCircle(Color.White, radius = 10.dp.toPx(), center = cp1)
                    drawCircle(Color.White, radius = 10.dp.toPx(), center = cp2)
                }
            }

            // < CUSTOM > preset switcher + slider bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = {
                        presetIdx = (presetIdx - 1 + presets.size) % presets.size
                        val p = presets[presetIdx]
                        onUpdateCurve(p.p1x, p.p1y, p.p2x, p.p2y, null, p.overshoot)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1F2233),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev curve", tint = NovaTextSecondary)
                    }
                }

                Text(
                    text = "CUSTOM",
                    style = MaterialTheme.typography.labelMedium,
                    color = NovaTextSecondary,
                    letterSpacing = 1.sp
                )

                Surface(
                    onClick = {
                        presetIdx = (presetIdx + 1) % presets.size
                        val p = presets[presetIdx]
                        onUpdateCurve(p.p1x, p.p1y, p.p2x, p.p2y, null, p.overshoot)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1F2233),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next curve", tint = NovaTextSecondary)
                    }
                }
            }

            // Subtle curve strength dot track
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NovaGreen))
                Box(modifier = Modifier.weight(1f).height(2.dp).background(Color(0xFF282C40)))
            }
        }

        // Right 2-Column Preset Curve Thumbnails matching Screenshot 24
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .width(126.dp)
                .fillMaxHeight()
                .background(Color(0xFF131522))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(presets) { preset ->
                val isSelected = kotlin.math.abs(p1x - preset.p1x) < 0.05f && kotlin.math.abs(p2y - preset.p2y) < 0.05f
                Surface(
                    onClick = {
                        onUpdateCurve(preset.p1x, preset.p1y, preset.p2x, preset.p2y, null, preset.overshoot)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1B1E2E),
                    border = BorderStroke(1.dp, if (isSelected) NovaGreen.copy(alpha = 0.7f) else Color.Transparent),
                    modifier = Modifier.height(48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        drawRect(
                            color = if (isSelected) NovaGreen.copy(alpha = 0.5f) else Color(0xFF64748B),
                            style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
                        )
                        val p = Path().apply {
                            moveTo(0f, size.height)
                            cubicTo(
                                preset.p1x * size.width,
                                (1f - preset.p1y).coerceIn(-0.15f, 1.1f) * size.height,
                                preset.p2x * size.width,
                                (1f - preset.p2y).coerceIn(-0.15f, 1.1f) * size.height,
                                size.width,
                                0f
                            )
                        }
                        drawPath(p, color = if (isSelected) NovaGreen else Color.White, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }
    }

    // Exact Motion Modal Dialog matching XRecorder_20261206_23_d171a7b0.jpg
    if (showMotionDialog) {
        AlertDialog(
            onDismissRequest = { showMotionDialog = false },
            containerColor = Color(0xFF28272E),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Motion", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Happens after the keyframes, without adding any.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF9EA6B6)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MotionLoopType.entries.take(4).forEach { m ->
                                val selected = motionLoop == m
                                Surface(
                                    onClick = { onSelectMotionLoop(m) },
                                    shape = CircleShape,
                                    color = if (selected) NovaGreen else Color(0xFF2B2F44)
                                ) {
                                    Text(
                                        text = m.label,
                                        color = if (selected) Color(0xFF0A1F14) else Color(0xFFC8D0E0),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MotionLoopType.entries.drop(4).forEach { m ->
                                val selected = motionLoop == m
                                Surface(
                                    onClick = { onSelectMotionLoop(m) },
                                    shape = CircleShape,
                                    color = if (selected) NovaGreen else Color(0xFF2B2F44)
                                ) {
                                    Text(
                                        text = m.label,
                                        color = if (selected) Color(0xFF0A1F14) else Color(0xFFC8D0E0),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMotionDialog = false }) {
                    Text("Done", color = NovaGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        )
    }
}

@Composable
fun OpacityBlendingStudioPanel(
    clip: TimelineClip,
    evaluated: EvaluatedClipState,
    playheadMs: Long,
    onUpdateClipKeyframeAware: ((TimelineClip) -> TimelineClip) -> Unit,
    onToggleKeyframe: () -> Unit,
    onOpenCurveEditor: () -> Unit,
    onBack: () -> Unit
) {
    val localMs = (playheadMs - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
    val hasKfHere = clip.keyframes.any { kotlin.math.abs(it.localTimeMs - localMs) <= 100L }
    var expandedCategory by remember { mutableStateOf<BlendCategory?>(clip.blendMode.category) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
            .background(Color(0xFF111424))
    ) {
        StudioLeftKeyframeRail(
            hasKeyframeAtPlayhead = hasKfHere,
            hasCurveAvailable = clip.keyframes.size >= 2,
            onBack = onBack,
            onToggleKeyframe = onToggleKeyframe,
            onOpenCurveEditor = onOpenCurveEditor
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Opacity Progress Slider + % Chip matching XRecorder_20261206_29
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Overlapping double circles icon
                Canvas(modifier = Modifier.size(22.dp)) {
                    drawCircle(Color(0xFF9EA6B6), radius = 7.dp.toPx(), center = Offset(8.dp.toPx(), 11.dp.toPx()))
                    drawCircle(Color(0xFFCFD6E4), radius = 7.dp.toPx(), center = Offset(14.dp.toPx(), 11.dp.toPx()))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .pointerInput(clip.id) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val pct = (change.position.x / size.width).coerceIn(0f, 1f)
                                onUpdateClipKeyframeAware { it.copy(opacity = pct) }
                            }
                        }
                        .pointerInput(clip.id) {
                            detectTapGestures { offset ->
                                val pct = (offset.x / size.width).coerceIn(0f, 1f)
                                onUpdateClipKeyframeAware { it.copy(opacity = pct) }
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barH = 18.dp.toPx()
                        val top = (size.height - barH) / 2f
                        drawRoundRect(
                            color = Color(0xFF232840),
                            topLeft = Offset(0f, top),
                            size = Size(size.width, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        val fillW = (size.width * evaluated.opacity).coerceIn(6.dp.toPx(), size.width)
                        drawRoundRect(
                            color = NovaGreen,
                            topLeft = Offset(0f, top),
                            size = Size(fillW, barH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        val thumbX = fillW.coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                        drawLine(NovaGreen, Offset(thumbX, 0f), Offset(thumbX, size.height), 3.5.dp.toPx(), StrokeCap.Round)
                    }
                }

                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF1D2236)) {
                    Text(
                        text = "${(evaluated.opacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = NovaTextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Normal Row
            Surface(
                onClick = { onUpdateClipKeyframeAware { it.copy(blendMode = BlendModeOption.NORMAL) } },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1E2236)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Normal", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(clip.blendMode.label, style = MaterialTheme.typography.labelLarge, color = NovaGreen)
                        if (clip.blendMode == BlendModeOption.NORMAL) {
                            Box(
                                modifier = Modifier.size(22.dp).clip(CircleShape).background(NovaGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = NovaBg, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // Expandable Categories: Darken, Lighten, Contrast matching XRecorder_20261206_31
            listOf(BlendCategory.DARKEN, BlendCategory.LIGHTEN, BlendCategory.CONTRAST).forEach { cat ->
                val expanded = expandedCategory == cat
                val modes = BlendModeOption.entries.filter { it.category == cat }
                Surface(
                    onClick = { expandedCategory = if (expanded) null else cat },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E2236)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (expanded) Icons.Filled.KeyboardArrowDown else Icons.Filled.PlayArrow,
                                contentDescription = cat.label,
                                tint = NovaTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cat.label, style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        }

                        if (expanded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(modes) { mode ->
                                    val selected = clip.blendMode == mode
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(68.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onUpdateClipKeyframeAware { it.copy(blendMode = mode) } }
                                            .padding(2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(2.dp, if (selected) NovaGreen else Color.Transparent, RoundedCornerShape(12.dp))
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                // Skyline sunset preview matching Screenshot 31
                                                val skyBrush = Brush.verticalGradient(
                                                    when (mode) {
                                                        BlendModeOption.MULTIPLY -> listOf(Color(0xFF1E1B4B), Color(0xFF701A75), Color(0xFF1E293B))
                                                        BlendModeOption.COLOR_BURN -> listOf(Color(0xFF38BDF8), Color(0xFF4F46E5), Color(0xFF0F172A))
                                                        BlendModeOption.LINEAR_BURN -> listOf(Color(0xFF0F172A), Color(0xFF831843), Color(0xFF020617))
                                                        BlendModeOption.SCREEN, BlendModeOption.ADD -> listOf(Color(0xFFE0F2FE), Color(0xFFF472B6), Color(0xFF475569))
                                                        else -> listOf(Color(0xFF60A5FA), Color(0xFFEC4899), Color(0xFF334155))
                                                    }
                                                )
                                                drawRect(skyBrush)
                                                drawCircle(
                                                    color = Color(0xFFF43F5E).copy(alpha = 0.75f),
                                                    radius = size.minDimension * 0.25f,
                                                    center = Offset(size.width / 2f, size.height * 0.38f)
                                                )
                                                // City silhouette + perspective road
                                                drawRect(Color(0xFF0F172A), Offset(0f, size.height * 0.54f), Size(size.width, size.height * 0.14f))
                                                drawRect(Color(0xFF334155), Offset(0f, size.height * 0.68f), Size(size.width, size.height * 0.32f))
                                                val road = Path().apply {
                                                    moveTo(size.width * 0.44f, size.height * 0.68f)
                                                    lineTo(size.width * 0.56f, size.height * 0.68f)
                                                    lineTo(size.width * 0.78f, size.height)
                                                    lineTo(size.width * 0.22f, size.height)
                                                    close()
                                                }
                                                drawPath(road, color = Color(0xFF475569))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (selected) NovaGreen else NovaTextSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class ColorToolRail { EYEDROPPER, SLIDERS, PALETTE }

@Composable
fun ColorFillStudioPanel(
    clip: TimelineClip,
    evaluated: EvaluatedClipState,
    playheadMs: Long,
    savedPaletteColors: List<Long>,
    onSaveSwatch: (Long) -> Unit,
    onPickMediaFill: () -> Unit,
    onUpdateClipKeyframeAware: ((TimelineClip) -> TimelineClip) -> Unit,
    onToggleKeyframe: () -> Unit,
    onOpenCurveEditor: () -> Unit,
    onBack: () -> Unit
) {
    var rightTool by remember { mutableStateOf(ColorToolRail.PALETTE) }
    val localMs = (playheadMs - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
    val hasKfHere = clip.keyframes.any { kotlin.math.abs(it.localTimeMs - localMs) <= 100L }

    val activeHex = remember(evaluated.fillColorArgb, evaluated.opacity) {
        val rgb = (evaluated.fillColorArgb and 0x00FFFFFFL)
        val pct = (evaluated.opacity * 100).roundToInt()
        "#${rgb.toString(16).uppercase().padStart(6, '0')} ($pct%)"
    }
    val bannerColor = Color(evaluated.fillColorArgb)
    val bannerTextColor = if ((evaluated.fillColorArgb and 0x00FF0000L) shr 16 > 150 && (evaluated.fillColorArgb and 0x0000FF00L) shr 8 > 140) {
        Color(0xFF141418)
    } else {
        Color.White
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(242.dp)
            .background(Color(0xFF0E2125))
    ) {
        StudioLeftKeyframeRail(
            hasKeyframeAtPlayhead = hasKfHere,
            hasCurveAvailable = clip.keyframes.size >= 2,
            onBack = onBack,
            onToggleKeyframe = onToggleKeyframe,
            onOpenCurveEditor = onOpenCurveEditor
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top 4 Fill Mode Tabs matching XRecorder_20261206_19_14ee846b.jpg
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FillModeTabButton(
                    selected = clip.fillMode == FillMode.NO_FILL,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateClipKeyframeAware { it.copy(fillMode = FillMode.NO_FILL) } }
                ) {
                    Icon(Icons.Filled.Block, contentDescription = "No Fill", tint = if (clip.fillMode == FillMode.NO_FILL) NovaGreen else Color.White)
                }

                FillModeTabButton(
                    selected = clip.fillMode == FillMode.SOLID,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateClipKeyframeAware { it.copy(fillMode = FillMode.SOLID) } }
                ) {
                    Icon(Icons.Filled.FormatColorFill, contentDescription = "Solid Color", tint = if (clip.fillMode == FillMode.SOLID) NovaGreen else Color.White)
                }

                FillModeTabButton(
                    selected = clip.fillMode == FillMode.GRADIENT,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateClipKeyframeAware { it.copy(fillMode = FillMode.GRADIENT) } }
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(Color.White, Color(0xFF475569))))
                    )
                }

                FillModeTabButton(
                    selected = clip.fillMode == FillMode.MEDIA,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onUpdateClipKeyframeAware { it.copy(fillMode = FillMode.MEDIA) }
                        onPickMediaFill()
                    }
                ) {
                    Icon(Icons.Filled.Image, contentDescription = "Media Fill", tint = if (clip.fillMode == FillMode.MEDIA) NovaGreen else Color.White)
                }
            }

            // Full-width Color Hex Banner (#FFD140 (100%) + [+] button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bannerColor)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = activeHex,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = bannerTextColor,
                    fontWeight = FontWeight.Medium
                )
                Surface(
                    onClick = { onSaveSwatch(evaluated.fillColorArgb) },
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, bannerTextColor.copy(alpha = 0.45f)),
                    modifier = Modifier.align(Alignment.CenterEnd).size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, contentDescription = "Save swatch", tint = bannerTextColor, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Bottom Body: 2x7 Color Swatch Grid OR RGB Sliders
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF141724),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    when (rightTool) {
                        ColorToolRail.SLIDERS -> {
                            val r = ((evaluated.fillColorArgb shr 16) and 0xFF).toFloat()
                            val g = ((evaluated.fillColorArgb shr 8) and 0xFF).toFloat()
                            val b = (evaluated.fillColorArgb and 0xFF).toFloat()
                            Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                RgbMiniSlider("R", r, Color(0xFFEF4444)) { nr ->
                                    val next = (0xFF000000L or (nr.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
                                    onUpdateClipKeyframeAware { it.copy(fillColorArgb = next, fillMode = FillMode.SOLID) }
                                }
                                RgbMiniSlider("G", g, Color(0xFF10E810)) { ng ->
                                    val next = (0xFF000000L or (r.toLong() shl 16) or (ng.toLong() shl 8) or b.toLong())
                                    onUpdateClipKeyframeAware { it.copy(fillColorArgb = next, fillMode = FillMode.SOLID) }
                                }
                                RgbMiniSlider("B", b, Color(0xFF3B82F6)) { nb ->
                                    val next = (0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or nb.toLong())
                                    onUpdateClipKeyframeAware { it.copy(fillColorArgb = next, fillMode = FillMode.SOLID) }
                                }
                            }
                        }

                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(7),
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(savedPaletteColors) { swatch ->
                                    val selected = evaluated.fillColorArgb == swatch
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color(swatch))
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) NovaGreen else Color.White.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(7.dp)
                                            )
                                            .clickable {
                                                onUpdateClipKeyframeAware { c ->
                                                    if (c.fillMode == FillMode.GRADIENT) {
                                                        c.copy(gradientEndColorArgb = swatch)
                                                    } else {
                                                        c.copy(fillColorArgb = swatch, fillMode = FillMode.SOLID)
                                                    }
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // Right Color Tool Column (Eyedropper, Sliders, Palette)
                Column(
                    modifier = Modifier.width(48.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        onClick = {
                            rightTool = ColorToolRail.EYEDROPPER
                            onUpdateClipKeyframeAware { it.copy(fillColorArgb = 0xFFFFD140L) }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (rightTool == ColorToolRail.EYEDROPPER) Color(0xFF202A3A) else Color(0xFF1A222D),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Colorize, contentDescription = "Eyedropper", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = { rightTool = ColorToolRail.SLIDERS },
                        shape = RoundedCornerShape(10.dp),
                        color = if (rightTool == ColorToolRail.SLIDERS) Color(0xFF202A3A) else Color(0xFF1A222D),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Tune, contentDescription = "RGB Sliders", tint = if (rightTool == ColorToolRail.SLIDERS) NovaGreen else Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = { rightTool = ColorToolRail.PALETTE },
                        shape = RoundedCornerShape(10.dp),
                        color = if (rightTool == ColorToolRail.PALETTE) Color(0xFF202A3A) else Color(0xFF1A222D),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Palette, contentDescription = "Color palette", tint = if (rightTool == ColorToolRail.PALETTE) NovaGreen else Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FillModeTabButton(
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color(0xFF132D31) else Color(0xFF12262A),
        modifier = modifier.height(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .width(24.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(NovaGreen)
                )
            }
        }
    }
}

@Composable
private fun RgbMiniSlider(
    label: String,
    value: Float,
    color: Color,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary, modifier = Modifier.width(14.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.weight(1f).height(26.dp)
        )
        Text(value.roundToInt().toString(), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = NovaTextPrimary, modifier = Modifier.width(28.dp))
    }
}
