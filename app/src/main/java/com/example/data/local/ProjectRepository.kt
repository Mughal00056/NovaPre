package com.example.data.local

import com.example.domain.model.AnimationType
import com.example.domain.model.FilterPreset
import com.example.domain.model.PresetItem
import com.example.domain.model.TransitionType
import com.example.domain.model.VideoProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ProjectRepository(
    private val dao: ProjectDao
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val projects: Flow<List<VideoProject>> = dao.observeProjects().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { json.decodeFromString<VideoProject>(entity.payloadJson) }.getOrNull()
        }
    }

    val folders: Flow<List<String>> = dao.observeFolders().map { list ->
        listOf("All") + list.map { it.name }.filter { it != "All" }
    }

    val presets: Flow<List<PresetItem>> = dao.observePresets().map { savedList ->
        val savedMap = savedList.mapNotNull { entity ->
            runCatching { json.decodeFromString<PresetItem>(entity.payloadJson) }.getOrNull()
        }.associateBy { it.id }

        val builtIns = BuiltInPresets.all.map { preset ->
            val override = savedMap[preset.id]
            if (override != null) preset.copy(isSaved = override.isSaved) else preset
        }
        val customs = savedMap.values.filter { it.isCustom }
        customs + builtIns
    }

    suspend fun getProject(id: String): VideoProject? {
        val entity = dao.getProjectById(id) ?: return null
        return runCatching { json.decodeFromString<VideoProject>(entity.payloadJson) }.getOrNull()
    }

    suspend fun saveProject(project: VideoProject) {
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val payload = json.encodeToString(VideoProject.serializer(), updated)
        dao.upsertProject(
            ProjectEntity(
                id = updated.id,
                name = updated.name,
                folderName = updated.folderName,
                payloadJson = payload,
                thumbnailPath = updated.thumbnailPath,
                durationMs = updated.totalDurationMs,
                createdAt = updated.createdAt,
                updatedAt = updated.updatedAt
            )
        )
    }

    suspend fun deleteProject(id: String) {
        dao.deleteProjectById(id)
    }

    suspend fun createFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty() && trimmed != "All") {
            dao.insertFolder(FolderEntity(name = trimmed, createdAt = System.currentTimeMillis()))
        }
    }

    suspend fun toggleSavePreset(preset: PresetItem) {
        val updated = preset.copy(isSaved = !preset.isSaved)
        dao.upsertPreset(
            SavedPresetEntity(
                id = updated.id,
                payloadJson = json.encodeToString(PresetItem.serializer(), updated),
                isSaved = updated.isSaved,
                isCustom = updated.isCustom,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveCustomPreset(preset: PresetItem) {
        dao.upsertPreset(
            SavedPresetEntity(
                id = preset.id,
                payloadJson = json.encodeToString(PresetItem.serializer(), preset),
                isSaved = preset.isSaved,
                isCustom = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun exportProjectJson(project: VideoProject): String {
        return json.encodeToString(VideoProject.serializer(), project)
    }

    fun importProjectJson(rawJson: String): VideoProject? {
        return runCatching { json.decodeFromString<VideoProject>(rawJson) }.getOrNull()
    }
}

object BuiltInPresets {
    val all: List<PresetItem> = buildList {
        // 7 Shakes
        val shakes = listOf(
            "Impact Hard" to "Punchy horizontal + vertical bass shake",
            "Handheld Float" to "Smooth organic camera drift",
            "Beat Drop Bounce" to "Rhythmic vertical hit for music drops",
            "Twitch Warp" to "High-frequency micro jitter",
            "Whip Tilt" to "Dynamic angular tilt shake",
            "Earthquake" to "Heavy multi-axis rumble",
            "Subtle Breath" to "Gentle cinematic breathing motion"
        )
        shakes.forEachIndexed { idx, (name, desc) ->
            add(
                PresetItem(
                    id = "shake_$idx",
                    name = name,
                    category = "Shakes",
                    description = desc,
                    animationType = if (idx % 2 == 0) AnimationType.SHAKE else AnimationType.BOUNCE
                )
            )
        }

        // 3 Transitions
        add(
            PresetItem(
                id = "trans_0",
                name = "Silk Crossfade",
                category = "Transitions",
                description = "Smooth opacity dissolve between clips",
                transitionType = TransitionType.CROSSFADE
            )
        )
        add(
            PresetItem(
                id = "trans_1",
                name = "Velocity Slide",
                category = "Transitions",
                description = "Fast directional slide whip transition",
                transitionType = TransitionType.SLIDE_LEFT
            )
        )
        add(
            PresetItem(
                id = "trans_2",
                name = "Hyper Zoom",
                category = "Transitions",
                description = "Dynamic scale-in camera punch transition",
                transitionType = TransitionType.ZOOM_IN
            )
        )

        // 21 CCs
        val ccNames = listOf(
            "Dark CC" to FilterPreset.DARK_CC,
            "Midnight Velvet" to FilterPreset.NOIR,
            "Golden Sunset" to FilterPreset.WARM,
            "Arctic Ice" to FilterPreset.COOL,
            "Kodak 98" to FilterPreset.VINTAGE,
            "Silver Halide" to FilterPreset.BW,
            "Cyberpunk 2099" to FilterPreset.CYBER,
            "Vivid HDR" to FilterPreset.VIVID,
            "Dreamy Bloom" to FilterPreset.DREAMY,
            "Anime Crisp" to FilterPreset.VIVID,
            "Matte Shadow" to FilterPreset.DARK_CC,
            "Teal & Orange" to FilterPreset.WARM,
            "Neon Dusk" to FilterPreset.CYBER,
            "Tokyo Rain" to FilterPreset.COOL,
            "Retro VHS" to FilterPreset.VINTAGE,
            "Graphite Mono" to FilterPreset.BW,
            "Obsidian Contrast" to FilterPreset.NOIR,
            "Pastel Mist" to FilterPreset.DREAMY,
            "Studio Clean" to FilterPreset.NONE,
            "Amber Glow" to FilterPreset.WARM,
            "Violet Pulse" to FilterPreset.CYBER
        )
        ccNames.forEachIndexed { idx, (name, filter) ->
            add(
                PresetItem(
                    id = "cc_$idx",
                    name = name,
                    category = "CCs",
                    description = "Color grade • ${filter.label}",
                    filterPreset = filter,
                    contrast = if (filter == FilterPreset.DARK_CC || filter == FilterPreset.NOIR) 0.25f else 0.1f,
                    brightness = if (filter == FilterPreset.DARK_CC) -0.12f else 0.0f,
                    saturation = if (filter == FilterPreset.VIVID) 0.35f else 0.0f
                )
            )
        }

        // 36 Effects
        val effectNames = listOf(
            "Optical Glow", "Motion Blur", "Chromatic Split", "Edge Neon", "Lens Vignette",
            "Starburst Shine", "Film Grain", "RGB Echo", "Prism Flare", "Halation",
            "Scanline CRT", "Vapor Mist", "Deep Shadow", "Pulse Zoom", "Spin Drift",
            "Fade Cinema", "Slide Reveal", "Soft Dream", "Sharp Detail", "Color Pop",
            "Monolith Noir", "Solarize", "Glitch Slice", "Flash Strobe", "Radial Focus",
            "Warm Mist", "Frost Glass", "Emerald Tint", "Cosmic Dust", "Hyper Contrast",
            "Retro Sepia", "Night Vision", "Studio Matte", "Clean Pop", "Light Leak", "Velvet Tone"
        )
        val filters = FilterPreset.entries
        val anims = AnimationType.entries
        effectNames.forEachIndexed { idx, name ->
            add(
                PresetItem(
                    id = "fx_$idx",
                    name = name,
                    category = "Effects",
                    description = "Visual FX • GPU & Media3 compatible",
                    filterPreset = filters[(idx + 1) % filters.size],
                    animationType = anims[(idx) % anims.size]
                )
            )
        }
    }
}
