package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.model.AiToolKind
import com.example.domain.model.FillMode
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerType
import com.example.domain.model.ShapeType
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object BitmapOverlayRenderer {

    fun renderOverlayBitmap(
        context: Context,
        project: VideoProject,
        width: Int,
        height: Int
    ): Bitmap? {
        val overlayClips = project.clips.filter {
            it.isVisible && (
                it.type == LayerType.TEXT ||
                    it.type == LayerType.SHAPE ||
                    it.type == LayerType.STICKER ||
                    it.type == LayerType.DRAWING ||
                    it.type == LayerType.IMAGE
                )
        }
        if (overlayClips.isEmpty()) return null

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        overlayClips.sortedBy { it.trackIndex }.forEach { clip ->
            drawClipToCanvas(context, canvas, clip, width.toFloat(), height.toFloat())
        }
        return bmp
    }

    fun renderFullFrameBitmap(
        context: Context,
        project: VideoProject,
        playheadMs: Long
    ): Bitmap {
        val (outW, outH) = project.config.outputDimensions()
        val w = outW.coerceAtMost(1080)
        val h = ((w.toFloat() / outW.toFloat()) * outH).toInt().coerceAtLeast(100)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(project.config.backgroundOption.colorArgb.toInt())

        val activeClips = project.clips
            .filter { it.isVisible && playheadMs in it.timelineStartMs..it.timelineEndMs }
            .sortedBy { it.trackIndex }

        activeClips.forEach { clip ->
            if (clip.type == LayerType.VIDEO && clip.mediaUri != null) {
                val frame = runCatching {
                    val localMs = ((playheadMs - clip.timelineStartMs) * clip.speed + clip.trimStartMs)
                        .toLong().coerceIn(clip.trimStartMs, clip.trimEndMs)
                    val retriever = android.media.MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, Uri.parse(clip.mediaUri))
                        retriever.getFrameAtTime(localMs * 1000L)
                    } finally {
                        runCatching { retriever.release() }
                    }
                }.getOrNull()
                if (frame != null) {
                    val dest = RectF(0f, 0f, w.toFloat(), h.toFloat())
                    canvas.save()
                    canvas.translate(w / 2f + clip.offsetX * w / 2f, h / 2f + clip.offsetY * h / 2f)
                    canvas.rotate(clip.rotationDegrees)
                    canvas.scale(
                        clip.scale * if (clip.flipHorizontal) -1f else 1f,
                        clip.scale * if (clip.flipVertical) -1f else 1f
                    )
                    canvas.translate(-w / 2f, -h / 2f)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        alpha = (clip.opacity * 255).toInt().coerceIn(0, 255)
                    }
                    canvas.drawBitmap(frame, null, dest, paint)
                    canvas.restore()
                    frame.recycle()
                }
            } else {
                drawClipToCanvas(context, canvas, clip, w.toFloat(), h.toFloat(), playheadMs)
            }
        }
        return bmp
    }

    private fun drawClipToCanvas(
        context: Context,
        canvas: Canvas,
        clip: TimelineClip,
        w: Float,
        h: Float,
        playheadMs: Long = clip.timelineStartMs
    ) {
        val eval = KeyframeEvaluator.evaluateAt(clip, playheadMs)
        canvas.save()
        val cx = w / 2f + eval.offsetX * (w / 2f)
        val cy = h / 2f + eval.offsetY * (h / 2f)
        canvas.translate(cx, cy)
        canvas.rotate(eval.rotationDegrees)
        canvas.skew(
            kotlin.math.tan(Math.toRadians(eval.skewX.coerceIn(-65f, 65f).toDouble())).toFloat(),
            kotlin.math.tan(Math.toRadians(eval.skewY.coerceIn(-65f, 65f).toDouble())).toFloat()
        )
        canvas.scale(
            eval.scaleX * if (clip.flipHorizontal) -1f else 1f,
            eval.scaleY * if (clip.flipVertical) -1f else 1f
        )

        val alphaInt = (eval.opacity * 255).toInt().coerceIn(0, 255)

        when (clip.type) {
            LayerType.IMAGE -> {
                if (clip.mediaUri != null) {
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(clip.mediaUri))?.use { stream ->
                            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                            BitmapFactory.decodeStream(stream, null, opts)
                        }
                    }.getOrNull()?.let { img ->
                        val targetW = w * 0.7f
                        val aspect = img.height.toFloat() / img.width.coerceAtLeast(1)
                        val targetH = targetW * aspect
                        val rect = RectF(-targetW / 2f, -targetH / 2f, targetW / 2f, targetH / 2f)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = alphaInt }
                        canvas.drawBitmap(img, null, rect, paint)
                        img.recycle()
                    }
                }
            }
            LayerType.TEXT -> {
                val typeface = when (clip.textFontKey) {
                    "JetBrains Mono" -> ResourcesCompat.getFont(context, R.font.jetbrains_mono)
                    "Plus Jakarta Sans" -> ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)
                    else -> ResourcesCompat.getFont(context, R.font.space_grotesk)
                } ?: Typeface.DEFAULT_BOLD

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = clip.textColorArgb.toInt()
                    alpha = alphaInt
                    textSize = clip.textSizeSp * (w / 360f)
                    textAlign = Paint.Align.CENTER
                    this.typeface = typeface
                    if (clip.shadowRadius > 0f) {
                        setShadowLayer(clip.shadowRadius, 0f, 4f, Color.BLACK)
                    }
                }
                val lines = clip.textContent.split("\n")
                val lineHeight = textPaint.fontSpacing
                val startY = -((lines.size - 1) * lineHeight) / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
                if ((clip.textBgColorArgb ushr 24) > 0) {
                    val maxWidth = lines.maxOfOrNull { textPaint.measureText(it) } ?: 100f
                    val bgRect = RectF(
                        -maxWidth / 2f - 24f,
                        startY - lineHeight * 0.75f,
                        maxWidth / 2f + 24f,
                        startY + (lines.size - 1) * lineHeight + lineHeight * 0.35f
                    )
                    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = clip.textBgColorArgb.toInt()
                        alpha = alphaInt
                    }
                    canvas.drawRoundRect(bgRect, 20f, 20f, bgPaint)
                }
                lines.forEachIndexed { idx, line ->
                    canvas.drawText(line, 0f, startY + idx * lineHeight, textPaint)
                }
            }
            LayerType.SHAPE -> {
                val size = minOf(w, h) * 0.36f
                val path = buildShapePath(clip.shapeType, size, clip.cornerRadius)
                if (clip.fillMode != FillMode.NO_FILL) {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        alpha = alphaInt
                        style = Paint.Style.FILL
                        if (clip.fillMode == FillMode.GRADIENT) {
                            shader = LinearGradient(
                                -size / 2f, -size / 2f, size / 2f, size / 2f,
                                eval.fillColorArgb.toInt(),
                                clip.gradientEndColorArgb.toInt(),
                                Shader.TileMode.CLAMP
                            )
                        } else {
                            color = eval.fillColorArgb.toInt()
                        }
                    }
                    canvas.drawPath(path, paint)
                }
                if (clip.borderWidth > 0f || clip.fillMode == FillMode.NO_FILL) {
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = clip.borderColorArgb.toInt()
                        alpha = alphaInt
                        style = Paint.Style.STROKE
                        strokeWidth = (if (clip.borderWidth > 0f) clip.borderWidth else 2f) * (w / 360f)
                    }
                    canvas.drawPath(path, strokePaint)
                }
            }
            LayerType.STICKER -> {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = minOf(w, h) * 0.22f
                    textAlign = Paint.Align.CENTER
                    alpha = alphaInt
                }
                val yOffset = -(paint.descent() + paint.ascent()) / 2f
                canvas.drawText(clip.stickerSymbol, 0f, yOffset, paint)
            }
            LayerType.DRAWING -> {
                canvas.restore()
                canvas.save()
                clip.drawingStrokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path()
                        stroke.points.forEachIndexed { idx, pt ->
                            val px = pt.x * w
                            val py = pt.y * h
                            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = stroke.colorArgb.toInt()
                            alpha = alphaInt
                            style = Paint.Style.STROKE
                            strokeWidth = stroke.strokeWidth * (w / 360f)
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                            pathEffect = CornerPathEffect(12f)
                        }
                        canvas.drawPath(path, paint)
                    }
                }
            }
            else -> {}
        }
        canvas.restore()
    }

    private fun buildShapePath(type: ShapeType, size: Float, cornerRadiusDp: Float = 0f): Path {
        val half = size / 2f
        val cr = (cornerRadiusDp / 48f) * half
        val path = Path()
        when (type) {
            ShapeType.SQUARE -> {
                if (cr > 1f) {
                    path.addRoundRect(RectF(-half, -half, half, half), cr, cr, Path.Direction.CW)
                } else {
                    path.addRect(-half, -half, half, half, Path.Direction.CW)
                }
            }
            ShapeType.RECTANGLE -> path.addRect(-half, -half * 0.7f, half, half * 0.7f, Path.Direction.CW)
            ShapeType.ROUNDED_RECT -> path.addRoundRect(
                RectF(-half, -half * 0.75f, half, half * 0.75f),
                maxOf(size * 0.16f, cr),
                maxOf(size * 0.16f, cr),
                Path.Direction.CW
            )
            ShapeType.CIRCLE -> path.addCircle(0f, 0f, half, Path.Direction.CW)
            ShapeType.TRIANGLE -> {
                path.moveTo(0f, -half)
                path.lineTo(half, half * 0.85f)
                path.lineTo(-half, half * 0.85f)
                path.close()
            }
            ShapeType.STAR -> {
                val outer = half
                val inner = half * 0.42f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outer else inner
                    val angle = -PI / 2 + i * PI / 5
                    val x = (r * cos(angle)).toFloat()
                    val y = (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            ShapeType.HEXAGON -> {
                for (i in 0 until 6) {
                    val angle = i * PI / 3
                    val x = (half * cos(angle)).toFloat()
                    val y = (half * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            ShapeType.ARROW -> {
                path.moveTo(-half, -half * 0.28f)
                path.lineTo(half * 0.15f, -half * 0.28f)
                path.lineTo(half * 0.15f, -half * 0.65f)
                path.lineTo(half, 0f)
                path.lineTo(half * 0.15f, half * 0.65f)
                path.lineTo(half * 0.15f, half * 0.28f)
                path.lineTo(-half, half * 0.28f)
                path.close()
            }
            ShapeType.HEART -> {
                path.moveTo(0f, half * 0.85f)
                path.cubicTo(-half * 1.15f, half * 0.1f, -half * 0.7f, -half * 0.95f, 0f, -half * 0.3f)
                path.cubicTo(half * 0.7f, -half * 0.95f, half * 1.15f, half * 0.1f, 0f, half * 0.85f)
                path.close()
            }
        }
        return path
    }

    suspend fun saveFrameToGallery(
        context: Context,
        bitmap: Bitmap,
        asPng: Boolean
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val ext = if (asPng) "png" else "jpg"
            val mime = if (asPng) "image/png" else "image/jpeg"
            val format = if (asPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val filename = "NovaFrame_${System.currentTimeMillis()}.$ext"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/NovaEditor")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry")
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(format, 95, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                uri
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "NovaEditor").apply { mkdirs() }
                val file = File(dir, filename)
                FileOutputStream(file).use { out -> bitmap.compress(format, 95, out) }
                Uri.fromFile(file)
            }
        }
    }
}

object AiImageProcessor {
    suspend fun processBitmap(
        source: Bitmap,
        tool: AiToolKind
    ): Bitmap = withContext(Dispatchers.Default) {
        val maxSide = 640
        val ratio = minOf(1f, maxSide.toFloat() / maxOf(source.width, source.height))
        val w = (source.width * ratio).toInt().coerceAtLeast(32)
        val h = (source.height * ratio).toInt().coerceAtLeast(32)
        val working = if (w != source.width || h != source.height) {
            Bitmap.createScaledBitmap(source, w, h, true)
        } else {
            source.copy(Bitmap.Config.ARGB_8888, true)
        }

        when (tool) {
            AiToolKind.UPSCALE -> {
                val up = Bitmap.createScaledBitmap(working, (w * 2).coerceAtMost(1920), (h * 2).coerceAtMost(1920), true)
                sharpenBitmap(up)
            }
            AiToolKind.REMOVE_BG -> {
                removeBackgroundSmart(working)
            }
            AiToolKind.COLORIZE -> {
                colorizeLineArt(working)
            }
            AiToolKind.SPLIT_LAYERS -> {
                splitForegroundHighlight(working)
            }
            AiToolKind.DEPTH_MAP -> {
                computeDepthMap(working)
            }
            AiToolKind.NORMAL_MAP -> {
                computeNormalMap(working)
            }
        }
    }

    private fun removeBackgroundSmart(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        // Sample corner average background color
        val corners = listOf(pixels[0], pixels[w - 1], pixels[(h - 1) * w], pixels[w * h - 1])
        val bgR = corners.map { Color.red(it) }.average()
        val bgG = corners.map { Color.green(it) }.average()
        val bgB = corners.map { Color.blue(it) }.average()

        for (i in pixels.indices) {
            val c = pixels[i]
            val dr = Color.red(c) - bgR
            val dg = Color.green(c) - bgG
            val db = Color.blue(c) - bgB
            val dist = sqrt(dr * dr + dg * dg + db * db)
            if (dist < 42.0) {
                pixels[i] = Color.TRANSPARENT
            } else if (dist < 68.0) {
                val alpha = (((dist - 42.0) / 26.0) * 255).toInt().coerceIn(0, 255)
                pixels[i] = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun sharpenBitmap(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val input = IntArray(w * h)
        val output = IntArray(w * h)
        src.getPixels(input, 0, w, 0, 0, w, h)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val idx = y * w + x
                val c = input[idx]
                val top = input[idx - w]
                val bot = input[idx + w]
                val left = input[idx - 1]
                val right = input[idx + 1]
                val r = (Color.red(c) * 5 - Color.red(top) - Color.red(bot) - Color.red(left) - Color.red(right)).coerceIn(0, 255)
                val g = (Color.green(c) * 5 - Color.green(top) - Color.green(bot) - Color.green(left) - Color.green(right)).coerceIn(0, 255)
                val b = (Color.blue(c) * 5 - Color.blue(top) - Color.blue(bot) - Color.blue(left) - Color.blue(right)).coerceIn(0, 255)
                output[idx] = Color.rgb(r, g, b)
            }
        }
        return Bitmap.createBitmap(output, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun colorizeLineArt(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val grad = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(0xFF6F4BFF.toInt(), 0xFF00E676.toInt(), 0xFFFF4081.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { shader = grad })
        val pixels = IntArray(w * h)
        val srcPixels = IntArray(w * h)
        out.getPixels(pixels, 0, w, 0, 0, w, h)
        src.getPixels(srcPixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val sp = srcPixels[i]
            val luma = (0.299 * Color.red(sp) + 0.587 * Color.green(sp) + 0.114 * Color.blue(sp)) / 255.0
            val gp = pixels[i]
            val r = (Color.red(gp) * (0.4 + 0.6 * luma)).toInt().coerceIn(0, 255)
            val g = (Color.green(gp) * (0.4 + 0.6 * luma)).toInt().coerceIn(0, 255)
            val b = (Color.blue(gp) * (0.4 + 0.6 * luma)).toInt().coerceIn(0, 255)
            pixels[i] = Color.rgb(r, g, b)
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun splitForegroundHighlight(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                val dx = (x - w / 2f) / (w / 2f)
                val dy = (y - h / 2f) / (h / 2f)
                val dist = sqrt(dx * dx + dy * dy)
                val c = pixels[idx]
                if (dist > 0.72f) {
                    // Tint outer layer purple to visualize layer split
                    pixels[idx] = Color.argb(140, Color.red(c) / 2 + 60, Color.green(c) / 3, 220)
                }
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun computeDepthMap(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                val c = pixels[idx]
                val luma = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)).toInt()
                val verticalDepth = ((y.toFloat() / h) * 140f).toInt()
                val depth = ((luma * 0.45f) + verticalDepth).toInt().coerceIn(0, 255)
                pixels[idx] = Color.rgb(depth, depth, depth)
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun computeNormalMap(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val input = IntArray(w * h)
        val out = IntArray(w * h)
        src.getPixels(input, 0, w, 0, 0, w, h)
        fun lumaAt(x: Int, y: Int): Float {
            val c = input[y.coerceIn(0, h - 1) * w + x.coerceIn(0, w - 1)]
            return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f
        }
        for (y in 0 until h) {
            for (x in 0 until w) {
                val gx = lumaAt(x + 1, y) - lumaAt(x - 1, y)
                val gy = lumaAt(x, y + 1) - lumaAt(x, y - 1)
                val nx = (-gx * 2.5f).coerceIn(-1f, 1f)
                val ny = (-gy * 2.5f).coerceIn(-1f, 1f)
                val nz = sqrt(maxOf(0.05f, 1f - nx * nx - ny * ny))
                val r = ((nx * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
                val g = ((ny * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
                val b = ((nz * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
                out[y * w + x] = Color.rgb(r, g, b)
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }
}
