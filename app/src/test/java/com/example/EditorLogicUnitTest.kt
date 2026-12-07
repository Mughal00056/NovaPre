package com.example

import com.example.domain.model.AspectRatioOption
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
}
