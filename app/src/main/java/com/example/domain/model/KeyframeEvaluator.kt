package com.example.domain.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

data class EvaluatedClipState(
    val offsetX: Float,
    val offsetY: Float,
    val zDepth: Float,
    val scaleX: Float,
    val scaleY: Float,
    val rotationDegrees: Float,
    val skewX: Float,
    val skewY: Float,
    val opacity: Float,
    val fillColorArgb: Long
)

data class EasingCurvePreset(
    val name: String,
    val p1x: Float,
    val p1y: Float,
    val p2x: Float,
    val p2y: Float,
    val overshoot: Boolean = false
)

object KeyframeEvaluator {

    val curvePresets: List<EasingCurvePreset> = listOf(
        EasingCurvePreset("Linear", 0.25f, 0.25f, 0.75f, 0.75f),
        EasingCurvePreset("Ease In", 0.42f, 0.0f, 1.0f, 1.0f),
        EasingCurvePreset("Ease Out", 0.0f, 0.0f, 0.58f, 1.0f),
        EasingCurvePreset("Ease In Out", 0.42f, 0.0f, 0.58f, 1.0f),
        EasingCurvePreset("Fast Slow", 0.1f, 0.9f, 0.2f, 1.0f),
        EasingCurvePreset("Slow Fast", 0.8f, 0.0f, 0.9f, 0.15f),
        EasingCurvePreset("Overshoot", 0.2f, 1.25f, 0.5f, 1.0f, overshoot = true),
        EasingCurvePreset("Snap", 0.05f, 0.85f, 0.15f, 0.98f)
    )

    fun evaluateAt(clip: TimelineClip, globalPlayheadMs: Long): EvaluatedClipState {
        val localMs = (globalPlayheadMs - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
        val sorted = clip.keyframes.sortedBy { it.localTimeMs }

        var offsetX = clip.offsetX
        var offsetY = clip.offsetY
        var zDepth = clip.zDepth
        var scaleX = clip.scale
        var scaleY = if (clip.proportionalScale) clip.scale else clip.scaleY
        var rotation = clip.rotationDegrees
        var skewX = clip.skewX
        var skewY = clip.skewY
        var opacity = clip.opacity
        var fillColor = clip.fillColorArgb

        if (sorted.size == 1) {
            val k = sorted.first()
            offsetX = k.offsetX
            offsetY = k.offsetY
            zDepth = k.zDepth
            scaleX = k.scaleX
            scaleY = k.scaleY
            rotation = k.rotationDegrees
            skewX = k.skewX
            skewY = k.skewY
            opacity = k.opacity
            fillColor = k.fillColorArgb
        } else if (sorted.size >= 2) {
            when {
                localMs <= sorted.first().localTimeMs -> {
                    val k = sorted.first()
                    offsetX = k.offsetX
                    offsetY = k.offsetY
                    zDepth = k.zDepth
                    scaleX = k.scaleX
                    scaleY = k.scaleY
                    rotation = k.rotationDegrees
                    skewX = k.skewX
                    skewY = k.skewY
                    opacity = k.opacity
                    fillColor = k.fillColorArgb
                }
                localMs >= sorted.last().localTimeMs -> {
                    val k = sorted.last()
                    offsetX = k.offsetX
                    offsetY = k.offsetY
                    zDepth = k.zDepth
                    scaleX = k.scaleX
                    scaleY = k.scaleY
                    rotation = k.rotationDegrees
                    skewX = k.skewX
                    skewY = k.skewY
                    opacity = k.opacity
                    fillColor = k.fillColorArgb
                }
                else -> {
                    val idx = sorted.indexOfLast { it.localTimeMs <= localMs }.coerceIn(0, sorted.size - 2)
                    val a = sorted[idx]
                    val b = sorted[idx + 1]
                    val span = (b.localTimeMs - a.localTimeMs).coerceAtLeast(1L).toFloat()
                    val linearT = ((localMs - a.localTimeMs) / span).coerceIn(0f, 1f)
                    val easedT = solveCubicBezierY(linearT, a.p1x, a.p1y, a.p2x, a.p2y, a.overshootEnabled)

                    val arcY = if (a.curvedPathEnabled) {
                        (-sin(linearT * PI) * 0.14).toFloat()
                    } else 0f

                    offsetX = lerp(a.offsetX, b.offsetX, easedT)
                    offsetY = lerp(a.offsetY, b.offsetY, easedT) + arcY
                    zDepth = lerp(a.zDepth, b.zDepth, easedT)
                    scaleX = lerp(a.scaleX, b.scaleX, easedT)
                    scaleY = lerp(a.scaleY, b.scaleY, easedT)
                    rotation = lerp(a.rotationDegrees, b.rotationDegrees, easedT)
                    skewX = lerp(a.skewX, b.skewX, easedT)
                    skewY = lerp(a.skewY, b.skewY, easedT)
                    opacity = lerp(a.opacity, b.opacity, easedT).coerceIn(0f, 1f)
                    fillColor = lerpArgb(a.fillColorArgb, b.fillColorArgb, easedT)
                }
            }
        }

        // Apply post-keyframe Motion loop ("Happens after the keyframes, without adding any.")
        val afterKeyframesStartMs = sorted.lastOrNull()?.localTimeMs ?: 0L
        if (clip.motionLoop != MotionLoopType.NONE && localMs >= afterKeyframesStartMs) {
            val sec = (localMs - afterKeyframesStartMs) / 1000.0
            when (clip.motionLoop) {
                MotionLoopType.NONE -> {}
                MotionLoopType.WIGGLE -> {
                    offsetX += (sin(sec * 7.2) * 0.025).toFloat()
                    offsetY += (cos(sec * 5.9) * 0.025).toFloat()
                    rotation += (sin(sec * 4.5) * 4.0).toFloat()
                }
                MotionLoopType.OSCILLATE -> {
                    offsetX += (sin(sec * 3.5) * 0.06).toFloat()
                }
                MotionLoopType.PULSE -> {
                    val mul = 1f + (sin(sec * 4.5) * 0.09).toFloat()
                    scaleX *= mul
                    scaleY *= mul
                }
                MotionLoopType.BLINK -> {
                    val blink = (0.55f + 0.45f * sin(sec * 7.0).toFloat()).coerceIn(0.15f, 1f)
                    opacity *= blink
                }
                MotionLoopType.EXAGGERATE -> {
                    rotation += (sin(sec * 5.0) * 10.0).toFloat()
                    val mul = 1f + (cos(sec * 5.0) * 0.14).toFloat()
                    scaleX *= mul
                    scaleY *= mul
                }
                MotionLoopType.BOUNCE -> {
                    offsetY -= abs(sin(sec * 4.5)).toFloat() * 0.08f
                }
            }
        }

        return EvaluatedClipState(
            offsetX = offsetX,
            offsetY = offsetY,
            zDepth = zDepth,
            scaleX = scaleX,
            scaleY = scaleY,
            rotationDegrees = rotation,
            skewX = skewX,
            skewY = skewY,
            opacity = opacity.coerceIn(0f, 1f),
            fillColorArgb = fillColor
        )
    }

    fun solveCubicBezierY(
        x: Float,
        p1x: Float,
        p1y: Float,
        p2x: Float,
        p2y: Float,
        allowOvershoot: Boolean = true
    ): Float {
        val targetX = x.coerceIn(0f, 1f)
        var lo = 0f
        var hi = 1f
        var t = targetX
        repeat(12) {
            t = (lo + hi) * 0.5f
            val bx = cubicCoord(t, p1x, p2x)
            if (bx < targetX) lo = t else hi = t
        }
        val y = cubicCoord(t, p1y, p2y)
        return if (allowOvershoot) y.coerceIn(-0.4f, 1.4f) else y.coerceIn(0f, 1f)
    }

    private fun cubicCoord(t: Float, c1: Float, c2: Float): Float {
        val inv = 1f - t
        return 3f * inv * inv * t * c1 + 3f * inv * t * t * c2 + t * t * t
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun lerpArgb(c1: Long, c2: Long, t: Float): Long {
        val ct = t.coerceIn(0f, 1f)
        val a1 = (c1 ushr 24) and 0xFF
        val r1 = (c1 ushr 16) and 0xFF
        val g1 = (c1 ushr 8) and 0xFF
        val b1 = c1 and 0xFF

        val a2 = (c2 ushr 24) and 0xFF
        val r2 = (c2 ushr 16) and 0xFF
        val g2 = (c2 ushr 8) and 0xFF
        val b2 = c2 and 0xFF

        val a = (a1 + (a2 - a1) * ct).toLong().coerceIn(0, 255)
        val r = (r1 + (r2 - r1) * ct).toLong().coerceIn(0, 255)
        val g = (g1 + (g2 - g1) * ct).toLong().coerceIn(0, 255)
        val b = (b1 + (b2 - b1) * ct).toLong().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun formatSignedDecimal(value: Float): String {
        val formatted = String.format("%.2f", value).replace('.', ',')
        return if (abs(value) < 0.005f) "0,00" else formatted
    }
}
