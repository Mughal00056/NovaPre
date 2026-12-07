package com.example

import com.example.domain.model.AspectRatioOption
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerKeyframe
import com.example.domain.model.MotionLoopType
import com.example.domain.model.ProjectConfig
import com.example.domain.model.ResolutionOption
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorLogicUnitTest {

    @Test
    fun `project config output dimensions match 9_16 1080p`() {
        val config = ProjectConfig(
            aspectRatio = AspectRatioOption.RATIO_9_16,
            resolution = ResolutionOption.RES_1080P
        )
        val (w, h) = config.outputDimensions()
        assertEquals(1080, w)
        assertEquals(1920, h)
    }

    @Test
    fun `project config output dimensions match 16_9 720p`() {
        val config = ProjectConfig(
            aspectRatio = AspectRatioOption.RATIO_16_9,
            resolution = ResolutionOption.RES_720P
        )
        val (w, h) = config.outputDimensions()
        assertEquals(1280, w)
        assertEquals(720, h)
    }

    @Test
    fun `timeline project duration reflects furthest clip end`() {
        val clip1 = TimelineClip(timelineStartMs = 0L, durationMs = 3000L)
        val clip2 = TimelineClip(timelineStartMs = 3000L, durationMs = 4500L)
        val project = VideoProject(clips = listOf(clip1, clip2))
        assertEquals(7500L, project.totalDurationMs)
        assertTrue(clip2.timelineEndMs == 7500L)
    }

    @Test
    fun `keyframe evaluator interpolates position rotation and skew across keyframes`() {
        val kfStart = LayerKeyframe(
            localTimeMs = 0L,
            offsetX = 0f,
            rotationDegrees = 0f,
            skewX = 0f,
            opacity = 1f,
            p1x = 0.25f, p1y = 0.25f, p2x = 0.75f, p2y = 0.75f
        )
        val kfEnd = LayerKeyframe(
            localTimeMs = 1000L,
            offsetX = 0.6f,
            rotationDegrees = 180f,
            skewX = 20f,
            opacity = 0.5f
        )
        val clip = TimelineClip(
            timelineStartMs = 0L,
            durationMs = 2000L,
            keyframes = listOf(kfStart, kfEnd)
        )
        val mid = KeyframeEvaluator.evaluateAt(clip, 500L)
        assertEquals(0.3f, mid.offsetX, 0.05f)
        assertEquals(90f, mid.rotationDegrees, 5f)
        assertEquals(10f, mid.skewX, 1f)
        assertEquals(0.75f, mid.opacity, 0.05f)
    }

    @Test
    fun `post keyframe motion loop applies after final keyframe`() {
        val clip = TimelineClip(
            timelineStartMs = 0L,
            durationMs = 4000L,
            motionLoop = MotionLoopType.PULSE,
            keyframes = listOf(LayerKeyframe(localTimeMs = 500L, scaleX = 1f, scaleY = 1f))
        )
        val during = KeyframeEvaluator.evaluateAt(clip, 250L)
        assertEquals(1.0f, during.scaleX, 0.001f)
        val after = KeyframeEvaluator.evaluateAt(clip, 850L)
        assertTrue(after.scaleX != 1.0f)
    }
}
