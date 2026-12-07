package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NovaDatabase
import com.example.data.local.ProjectRepository
import com.example.data.local.SettingsDataStore
import com.example.data.local.UserPreferences
import com.example.domain.model.AnimationType
import com.example.domain.model.DrawingStroke
import com.example.domain.model.ExportSettings
import com.example.domain.model.FilterPreset
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerKeyframe
import com.example.domain.model.LayerType
import com.example.domain.model.PresetItem
import com.example.domain.model.PreviewQuality
import com.example.domain.model.ProjectConfig
import com.example.domain.model.ShapeType
import com.example.domain.model.TimelineClip
import com.example.domain.model.TransitionType
import com.example.domain.model.VideoProject
import com.example.engine.BitmapOverlayRenderer
import com.example.engine.BuiltInSfx
import com.example.engine.ExportUiState
import com.example.engine.Media3ExportEngine
import com.example.engine.MediaMetadataHelper
import com.example.engine.SoundEffectLibrary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class NovaViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val database = NovaDatabase.getInstance(context)
    private val repository = ProjectRepository(database.projectDao())
    private val settingsStore = SettingsDataStore(context)
    private val exportEngine = Media3ExportEngine(context)

    val projects: StateFlow<List<VideoProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<String>> = repository.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val presets: StateFlow<List<PresetItem>> = repository.presets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userPrefs: StateFlow<UserPreferences> = settingsStore.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val exportState: StateFlow<ExportUiState> = exportEngine.exportState

    private val _activeProject = MutableStateFlow<VideoProject?>(null)
    val activeProject: StateFlow<VideoProject?> = _activeProject.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _copiedClips = MutableStateFlow<List<TimelineClip>>(emptyList())
    val copiedClips: StateFlow<List<TimelineClip>> = _copiedClips.asStateFlow()

    private val _copiedStyleClip = MutableStateFlow<TimelineClip?>(null)
    val copiedStyleClip: StateFlow<TimelineClip?> = _copiedStyleClip.asStateFlow()

    private val _copiedEasingCurve = MutableStateFlow<List<Float>?>(null)
    val copiedEasingCurve: StateFlow<List<Float>?> = _copiedEasingCurve.asStateFlow()

    private val _savedPaletteColors = MutableStateFlow(
        listOf(
            0xFFEF4444L, 0xFFF59E0BL, 0xFFFFEA59L, 0xFF10E810L, 0xFF00F0E0L, 0xFF3B4CF5L, 0xFFD946EFL,
            0xFFFFFFFFL, 0xFFB8BCC6L, 0xFF838793L, 0xFF454850L, 0xFF050508L, 0xFF60B8E8L, 0xFF8EC58BL
        )
    )
    val savedPaletteColors: StateFlow<List<Long>> = _savedPaletteColors.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var playbackJob: Job? = null
    private var editingSessionStartMs: Long = 0L

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun createProject(name: String, config: ProjectConfig, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val cleanName = name.trim().ifEmpty { "New project ${projects.value.size + 1}" }
            val project = VideoProject(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                config = config
            )
            repository.saveProject(project)
            openProject(project.id)
            onCreated(project.id)
        }
    }

    fun openProject(projectId: String) {
        viewModelScope.launch {
            val proj = repository.getProject(projectId) ?: return@launch
            undoStack.clear()
            redoStack.clear()
            updateUndoRedoFlags()
            _activeProject.value = proj
            _selectedClipId.value = null
            _playheadMs.value = 0L
            _isPlaying.value = false
            editingSessionStartMs = System.currentTimeMillis()
        }
    }

    fun closeActiveProject() {
        stopPlayback()
        val elapsedSec = ((System.currentTimeMillis() - editingSessionStartMs) / 1000L).coerceAtLeast(0L)
        viewModelScope.launch {
            _activeProject.value?.let { repository.saveProject(it) }
            if (elapsedSec > 2L) {
                settingsStore.addEditingSeconds(elapsedSec)
            }
            _activeProject.value = null
            _selectedClipId.value = null
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            showMessage("Project deleted")
        }
    }

    fun duplicateProject(project: VideoProject) {
        viewModelScope.launch {
            val copy = project.copy(
                id = UUID.randomUUID().toString(),
                name = "${project.name} (Copy)",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProject(copy)
            showMessage("Duplicated ${project.name}")
        }
    }

    fun renameProject(project: VideoProject, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val updated = project.copy(name = trimmed)
            repository.saveProject(updated)
            if (_activeProject.value?.id == project.id) {
                _activeProject.value = updated
            }
        }
    }

    fun createFolder(name: String) {
        viewModelScope.launch {
            repository.createFolder(name)
        }
    }

    fun exportProjectJson(project: VideoProject): String = repository.exportProjectJson(project)

    fun importProjectJson(rawJson: String, onImported: (String) -> Unit) {
        viewModelScope.launch {
            val parsed = repository.importProjectJson(rawJson)
            if (parsed == null) {
                showMessage("Invalid Nova project file")
                return@launch
            }
            val imported = parsed.copy(
                id = UUID.randomUUID().toString(),
                name = "${parsed.name} (Imported)",
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProject(imported)
            showMessage("Imported ${imported.name}")
            onImported(imported.id)
        }
    }

    fun selectClip(clipId: String?) {
        _selectedClipId.value = clipId
    }

    fun seekTo(ms: Long) {
        val total = _activeProject.value?.totalDurationMs ?: 2000L
        _playheadMs.value = ms.coerceIn(0L, total)
    }

    fun togglePlayback() {
        if (_isPlaying.value) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        val project = _activeProject.value ?: return
        val total = project.totalDurationMs
        if (_playheadMs.value >= total) {
            _playheadMs.value = 0L
        }
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive && _isPlaying.value) {
                delay(33L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val next = _playheadMs.value + delta
                val maxDur = _activeProject.value?.totalDurationMs ?: 2000L
                if (next >= maxDur) {
                    _playheadMs.value = 0L
                    _isPlaying.value = false
                    break
                } else {
                    _playheadMs.value = next
                }
            }
        }
    }

    fun stopPlayback() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    fun undo() {
        val current = _activeProject.value ?: return
        if (undoStack.isEmpty()) return
        redoStack.addLast(current)
        val prev = undoStack.removeLast()
        _activeProject.value = prev
        if (_selectedClipId.value != null && prev.clips.none { it.id == _selectedClipId.value }) {
            _selectedClipId.value = null
        }
        updateUndoRedoFlags()
        persistActiveProject()
    }

    fun redo() {
        val current = _activeProject.value ?: return
        if (redoStack.isEmpty()) return
        undoStack.addLast(current)
        val next = redoStack.removeLast()
        _activeProject.value = next
        updateUndoRedoFlags()
        persistActiveProject()
    }

    private fun updateUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    private fun commitProjectEdit(transform: (VideoProject) -> VideoProject) {
        val current = _activeProject.value ?: return
        undoStack.addLast(current)
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
        val updated = transform(current).copy(updatedAt = System.currentTimeMillis())
        _activeProject.value = updated
        updateUndoRedoFlags()
        persistActiveProject()
    }

    private fun persistActiveProject() {
        val proj = _activeProject.value ?: return
        viewModelScope.launch {
            repository.saveProject(proj)
        }
    }

    fun updateProjectConfig(newConfig: ProjectConfig, newName: String? = null) {
        commitProjectEdit { proj ->
            proj.copy(
                name = newName?.trim()?.ifEmpty { proj.name } ?: proj.name,
                config = newConfig
            )
        }
    }

    fun importMediaUri(uri: Uri, isVideo: Boolean) {
        viewModelScope.launch {
            val meta = MediaMetadataHelper.inspectMedia(context, uri, isVideo = isVideo, isAudio = false)
            val current = _activeProject.value ?: return@launch
            val trackIndex = if (isVideo) 0 else 1
            val existingEnd = if (isVideo) {
                current.clips.filter { it.trackIndex == 0 }.maxOfOrNull { it.timelineEndMs } ?: 0L
            } else {
                _playheadMs.value
            }

            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackIndex = trackIndex,
                type = if (isVideo) LayerType.VIDEO else LayerType.IMAGE,
                name = meta.displayName.substringBeforeLast('.').take(24),
                mediaUri = uri.toString(),
                sourceDurationMs = meta.durationMs,
                trimStartMs = 0L,
                trimEndMs = meta.durationMs,
                timelineStartMs = existingEnd,
                durationMs = meta.durationMs
            )

            commitProjectEdit { proj ->
                proj.copy(
                    clips = proj.clips + clip,
                    thumbnailPath = proj.thumbnailPath ?: meta.thumbnailPath
                )
            }
            _selectedClipId.value = clip.id
            showMessage("Added ${if (isVideo) "video" else "image"} to timeline")
        }
    }

    fun replaceSelectedMedia(uri: Uri, isVideo: Boolean) {
        val selectedId = _selectedClipId.value ?: return
        viewModelScope.launch {
            val meta = MediaMetadataHelper.inspectMedia(context, uri, isVideo = isVideo, isAudio = false)
            commitProjectEdit { proj ->
                proj.copy(
                    clips = proj.clips.map { clip ->
                        if (clip.id == selectedId) {
                            clip.copy(
                                type = if (isVideo) LayerType.VIDEO else LayerType.IMAGE,
                                name = meta.displayName.substringBeforeLast('.').take(24),
                                mediaUri = uri.toString(),
                                sourceDurationMs = meta.durationMs,
                                trimStartMs = 0L,
                                trimEndMs = meta.durationMs,
                                durationMs = meta.durationMs
                            )
                        } else clip
                    },
                    thumbnailPath = proj.thumbnailPath ?: meta.thumbnailPath
                )
            }
            showMessage("Media replaced")
        }
    }

    fun importAudioUri(uri: Uri, label: String? = null) {
        viewModelScope.launch {
            val meta = MediaMetadataHelper.inspectMedia(context, uri, isVideo = false, isAudio = true)
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackIndex = 3,
                type = LayerType.AUDIO,
                name = label ?: meta.displayName.substringBeforeLast('.').take(24),
                mediaUri = uri.toString(),
                sourceDurationMs = meta.durationMs,
                trimStartMs = 0L,
                trimEndMs = meta.durationMs,
                timelineStartMs = _playheadMs.value,
                durationMs = meta.durationMs
            )
            commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
            _selectedClipId.value = clip.id
            showMessage("Audio track added")
        }
    }

    fun addBuiltInSfx(sfx: BuiltInSfx) {
        viewModelScope.launch {
            val uri = SoundEffectLibrary.ensureSfxUri(context, sfx)
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackIndex = 3,
                type = LayerType.AUDIO,
                name = sfx.name,
                mediaUri = uri.toString(),
                sourceDurationMs = sfx.durationMs,
                trimStartMs = 0L,
                trimEndMs = sfx.durationMs,
                timelineStartMs = _playheadMs.value,
                durationMs = sfx.durationMs
            )
            commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
            _selectedClipId.value = clip.id
            showMessage("Added ${sfx.name}")
        }
    }

    fun addTextClip(
        text: String,
        colorArgb: Long = 0xFFFFFFFFL,
        bgColorArgb: Long = 0x00000000L,
        fontKey: String = "Space Grotesk",
        sizeSp: Float = 36f
    ) {
        val clip = TimelineClip(
            id = UUID.randomUUID().toString(),
            trackIndex = 2,
            type = LayerType.TEXT,
            name = text.take(18).ifEmpty { "Text" },
            timelineStartMs = _playheadMs.value,
            durationMs = 3500L,
            sourceDurationMs = 3500L,
            trimEndMs = 3500L,
            textContent = text.ifEmpty { "Nova Text" },
            textColorArgb = colorArgb,
            textBgColorArgb = bgColorArgb,
            textFontKey = fontKey,
            textSizeSp = sizeSp
        )
        commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
        _selectedClipId.value = clip.id
    }

    fun addShapeClip(shapeType: ShapeType, fillColorArgb: Long = 0xFFFFD140L) {
        val clip = TimelineClip(
            id = UUID.randomUUID().toString(),
            trackIndex = 2,
            type = LayerType.SHAPE,
            name = shapeType.label,
            timelineStartMs = _playheadMs.value,
            durationMs = 3500L,
            sourceDurationMs = 3500L,
            trimEndMs = 3500L,
            shapeType = shapeType,
            fillColorArgb = fillColorArgb
        )
        commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
        _selectedClipId.value = clip.id
    }

    fun addSavedColorToPalette(colorArgb: Long) {
        if (colorArgb !in _savedPaletteColors.value) {
            _savedPaletteColors.value = listOf(colorArgb) + _savedPaletteColors.value.take(20)
            showMessage("Saved color swatch")
        }
    }

    fun toggleKeyframeAtPlayhead() {
        val clipId = _selectedClipId.value ?: return
        val proj = _activeProject.value ?: return
        val clip = proj.clips.firstOrNull { it.id == clipId } ?: return
        val localMs = (_playheadMs.value - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
        val existingIdx = clip.keyframes.indexOfFirst { kotlin.math.abs(it.localTimeMs - localMs) <= 80L }

        if (existingIdx >= 0) {
            updateSelectedClip { c ->
                c.copy(keyframes = c.keyframes.filterIndexed { idx, _ -> idx != existingIdx })
            }
            showMessage("Removed keyframe")
        } else {
            val evaluated = KeyframeEvaluator.evaluateAt(clip, _playheadMs.value)
            val newKf = LayerKeyframe(
                localTimeMs = localMs,
                offsetX = evaluated.offsetX,
                offsetY = evaluated.offsetY,
                zDepth = evaluated.zDepth,
                scaleX = evaluated.scaleX,
                scaleY = evaluated.scaleY,
                rotationDegrees = evaluated.rotationDegrees,
                skewX = evaluated.skewX,
                skewY = evaluated.skewY,
                opacity = evaluated.opacity,
                fillColorArgb = evaluated.fillColorArgb
            )
            updateSelectedClip { c ->
                c.copy(keyframes = (c.keyframes + newKf).sortedBy { it.localTimeMs })
            }
            showMessage("Keyframe added")
        }
    }

    fun updateClipPropertyWithKeyframeAwareness(transform: (TimelineClip) -> TimelineClip) {
        val clipId = _selectedClipId.value ?: return
        val proj = _activeProject.value ?: return
        val clip = proj.clips.firstOrNull { it.id == clipId } ?: return
        val localMs = (_playheadMs.value - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
        val updatedBase = transform(clip)

        if (updatedBase.keyframes.isEmpty()) {
            commitProjectEdit { p -> p.copy(clips = p.clips.map { if (it.id == clipId) updatedBase else it }) }
        } else {
            val idx = updatedBase.keyframes.indexOfFirst { kotlin.math.abs(it.localTimeMs - localMs) <= 100L }
            val nextKfs = if (idx >= 0) {
                updatedBase.keyframes.mapIndexed { i, k ->
                    if (i == idx) {
                        k.copy(
                            offsetX = updatedBase.offsetX,
                            offsetY = updatedBase.offsetY,
                            zDepth = updatedBase.zDepth,
                            scaleX = updatedBase.scale,
                            scaleY = if (updatedBase.proportionalScale) updatedBase.scale else updatedBase.scaleY,
                            rotationDegrees = updatedBase.rotationDegrees,
                            skewX = updatedBase.skewX,
                            skewY = updatedBase.skewY,
                            opacity = updatedBase.opacity,
                            fillColorArgb = updatedBase.fillColorArgb
                        )
                    } else k
                }
            } else {
                val kf = LayerKeyframe(
                    localTimeMs = localMs,
                    offsetX = updatedBase.offsetX,
                    offsetY = updatedBase.offsetY,
                    zDepth = updatedBase.zDepth,
                    scaleX = updatedBase.scale,
                    scaleY = if (updatedBase.proportionalScale) updatedBase.scale else updatedBase.scaleY,
                    rotationDegrees = updatedBase.rotationDegrees,
                    skewX = updatedBase.skewX,
                    skewY = updatedBase.skewY,
                    opacity = updatedBase.opacity,
                    fillColorArgb = updatedBase.fillColorArgb
                )
                (updatedBase.keyframes + kf).sortedBy { it.localTimeMs }
            }
            val finalClip = updatedBase.copy(keyframes = nextKfs)
            commitProjectEdit { p -> p.copy(clips = p.clips.map { if (it.id == clipId) finalClip else it }) }
        }
    }

    fun updateActiveEasingCurve(
        p1x: Float,
        p1y: Float,
        p2x: Float,
        p2y: Float,
        curvedPathEnabled: Boolean? = null,
        overshootEnabled: Boolean? = null
    ) {
        val clipId = _selectedClipId.value ?: return
        val proj = _activeProject.value ?: return
        val clip = proj.clips.firstOrNull { it.id == clipId } ?: return
        if (clip.keyframes.isEmpty()) return

        val localMs = (_playheadMs.value - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
        val sorted = clip.keyframes.sortedBy { it.localTimeMs }
        val activeIdx = sorted.indexOfLast { it.localTimeMs <= localMs }.coerceIn(0, (sorted.size - 2).coerceAtLeast(0))
        val targetId = sorted[activeIdx].id

        updateSelectedClip { c ->
            c.copy(
                keyframes = c.keyframes.map { k ->
                    if (k.id == targetId) {
                        k.copy(
                            p1x = p1x,
                            p1y = p1y,
                            p2x = p2x,
                            p2y = p2y,
                            curvedPathEnabled = curvedPathEnabled ?: k.curvedPathEnabled,
                            overshootEnabled = overshootEnabled ?: k.overshootEnabled
                        )
                    } else k
                }
            )
        }
    }

    fun copyActiveEasingCurve() {
        val clip = _activeProject.value?.clips?.firstOrNull { it.id == _selectedClipId.value } ?: return
        val kf = activeSegmentKeyframe(clip) ?: return
        _copiedEasingCurve.value = listOf(kf.p1x, kf.p1y, kf.p2x, kf.p2y)
        showMessage("Copied easing curve")
    }

    fun pasteEasingCurve(allKeyframes: Boolean) {
        val curve = _copiedEasingCurve.value ?: return
        if (curve.size < 4) return
        val clip = _activeProject.value?.clips?.firstOrNull { it.id == _selectedClipId.value } ?: return
        val target = activeSegmentKeyframe(clip) ?: return
        updateSelectedClip { c ->
            c.copy(
                keyframes = c.keyframes.map { k ->
                    if (allKeyframes || k.id == target.id) {
                        k.copy(p1x = curve[0], p1y = curve[1], p2x = curve[2], p2y = curve[3])
                    } else k
                }
            )
        }
        showMessage(if (allKeyframes) "Pasted curve to all keyframes" else "Pasted curve")
    }

    fun copyCurveFromNeighbor(previous: Boolean) {
        val clip = _activeProject.value?.clips?.firstOrNull { it.id == _selectedClipId.value } ?: return
        val sorted = clip.keyframes.sortedBy { it.localTimeMs }
        if (sorted.size < 2) return
        val current = activeSegmentKeyframe(clip) ?: return
        val idx = sorted.indexOfFirst { it.id == current.id }
        val neighborIdx = if (previous) idx - 1 else idx + 1
        if (neighborIdx !in sorted.indices) {
            showMessage("No ${if (previous) "previous" else "next"} keyframe")
            return
        }
        val n = sorted[neighborIdx]
        updateActiveEasingCurve(n.p1x, n.p1y, n.p2x, n.p2y)
    }

    fun activeSegmentKeyframe(clip: TimelineClip): LayerKeyframe? {
        val sorted = clip.keyframes.sortedBy { it.localTimeMs }
        if (sorted.isEmpty()) return null
        val localMs = (_playheadMs.value - clip.timelineStartMs).coerceIn(0L, clip.durationMs)
        val idx = sorted.indexOfLast { it.localTimeMs <= localMs }.coerceIn(0, (sorted.size - 2).coerceAtLeast(0))
        return sorted[idx]
    }

    fun addStickerClip(symbol: String, name: String = "Element") {
        val clip = TimelineClip(
            id = UUID.randomUUID().toString(),
            trackIndex = 2,
            type = LayerType.STICKER,
            name = name,
            timelineStartMs = _playheadMs.value,
            durationMs = 3500L,
            sourceDurationMs = 3500L,
            trimEndMs = 3500L,
            stickerSymbol = symbol
        )
        commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
        _selectedClipId.value = clip.id
    }

    fun addDrawingClip(strokes: List<DrawingStroke>) {
        if (strokes.isEmpty()) return
        val clip = TimelineClip(
            id = UUID.randomUUID().toString(),
            trackIndex = 2,
            type = LayerType.DRAWING,
            name = "Brush Drawing",
            timelineStartMs = _playheadMs.value,
            durationMs = 3500L,
            sourceDurationMs = 3500L,
            trimEndMs = 3500L,
            drawingStrokes = strokes
        )
        commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
        _selectedClipId.value = clip.id
    }

    fun addAdjustmentClip(
        brightness: Float = 0f,
        contrast: Float = 0.2f,
        saturation: Float = 0.1f,
        filterPreset: FilterPreset = FilterPreset.DARK_CC
    ) {
        val clip = TimelineClip(
            id = UUID.randomUUID().toString(),
            trackIndex = 1,
            type = LayerType.ADJUSTMENT,
            name = "Adjustment (${filterPreset.label})",
            timelineStartMs = _playheadMs.value,
            durationMs = 4000L,
            sourceDurationMs = 4000L,
            trimEndMs = 4000L,
            filterPreset = filterPreset,
            brightness = brightness,
            contrast = contrast,
            saturation = saturation
        )
        commitProjectEdit { proj -> proj.copy(clips = proj.clips + clip) }
        _selectedClipId.value = clip.id
    }

    fun updateSelectedClip(transform: (TimelineClip) -> TimelineClip) {
        val id = _selectedClipId.value ?: return
        commitProjectEdit { proj ->
            proj.copy(clips = proj.clips.map { if (it.id == id) transform(it) else it })
        }
    }

    fun updateClipById(id: String, transform: (TimelineClip) -> TimelineClip) {
        commitProjectEdit { proj ->
            proj.copy(clips = proj.clips.map { if (it.id == id) transform(it) else it })
        }
    }

    fun deleteSelectedClip() {
        val id = _selectedClipId.value ?: return
        commitProjectEdit { proj ->
            proj.copy(clips = proj.clips.filterNot { it.id == id })
        }
        _selectedClipId.value = null
    }

    fun splitSelectedAtPlayhead() {
        val proj = _activeProject.value ?: return
        val playhead = _playheadMs.value
        val target = proj.clips.firstOrNull { it.id == _selectedClipId.value }
            ?: proj.clips.firstOrNull { playhead > it.timelineStartMs + 200L && playhead < it.timelineEndMs - 200L }
        if (target == null) {
            showMessage("Move playhead inside a clip to split")
            return
        }
        if (playhead <= target.timelineStartMs + 200L || playhead >= target.timelineEndMs - 200L) {
            showMessage("Playhead must be inside the clip")
            return
        }
        val offsetInTimeline = playhead - target.timelineStartMs
        val sourceSplitPoint = target.trimStartMs + (offsetInTimeline * target.speed).toLong()

        val firstHalf = target.copy(
            trimEndMs = sourceSplitPoint.coerceIn(target.trimStartMs + 200L, target.trimEndMs - 200L),
            durationMs = offsetInTimeline
        )
        val secondHalf = target.copy(
            id = UUID.randomUUID().toString(),
            name = "${target.name} (2)",
            trimStartMs = firstHalf.trimEndMs,
            timelineStartMs = playhead,
            durationMs = (target.timelineEndMs - playhead).coerceAtLeast(250L)
        )

        commitProjectEdit { p ->
            p.copy(clips = p.clips.flatMap { if (it.id == target.id) listOf(firstHalf, secondHalf) else listOf(it) })
        }
        _selectedClipId.value = secondHalf.id
        showMessage("Clip split at playhead")
    }

    fun trimStartToPlayhead() {
        val proj = _activeProject.value ?: return
        val playhead = _playheadMs.value
        val target = proj.clips.firstOrNull { it.id == _selectedClipId.value } ?: return
        if (playhead <= target.timelineStartMs || playhead >= target.timelineEndMs - 250L) {
            showMessage("Place playhead inside the clip to trim start")
            return
        }
        val deltaTimeline = playhead - target.timelineStartMs
        val deltaSource = (deltaTimeline * target.speed).toLong()
        updateSelectedClip {
            it.copy(
                trimStartMs = (it.trimStartMs + deltaSource).coerceAtMost(it.trimEndMs - 250L),
                timelineStartMs = playhead,
                durationMs = (it.timelineEndMs - playhead).coerceAtLeast(250L)
            )
        }
        showMessage("Trimmed clip start")
    }

    fun trimEndToPlayhead() {
        val proj = _activeProject.value ?: return
        val playhead = _playheadMs.value
        val target = proj.clips.firstOrNull { it.id == _selectedClipId.value } ?: return
        if (playhead <= target.timelineStartMs + 250L || playhead >= target.timelineEndMs) {
            showMessage("Place playhead inside the clip to trim end")
            return
        }
        val newDuration = (playhead - target.timelineStartMs).coerceAtLeast(250L)
        val newTrimEnd = (target.trimStartMs + (newDuration * target.speed).toLong())
            .coerceAtLeast(target.trimStartMs + 250L)
        updateSelectedClip {
            it.copy(
                trimEndMs = newTrimEnd,
                durationMs = newDuration
            )
        }
        showMessage("Trimmed clip end")
    }

    fun rotateSelected90() {
        updateSelectedClip { clip ->
            clip.copy(rotationDegrees = (clip.rotationDegrees + 90f) % 360f)
        }
    }

    fun selectAllLayers() {
        val proj = _activeProject.value ?: return
        _copiedClips.value = proj.clips
        _selectedClipId.value = proj.clips.firstOrNull()?.id
        showMessage("Selected ${proj.clips.size} layer(s)")
    }

    fun duplicateSelectedOrAll() {
        val proj = _activeProject.value ?: return
        val selected = proj.clips.filter { it.id == _selectedClipId.value }
        val toDup = if (selected.isNotEmpty()) selected else _copiedClips.value
        if (toDup.isEmpty()) {
            showMessage("Select a layer first")
            return
        }
        val clones = toDup.map {
            it.copy(
                id = UUID.randomUUID().toString(),
                name = "${it.name} Copy",
                timelineStartMs = it.timelineEndMs
            )
        }
        commitProjectEdit { p -> p.copy(clips = p.clips + clones) }
        _selectedClipId.value = clones.first().id
        showMessage("Duplicated ${clones.size} layer(s)")
    }

    fun copySelectedLayers() {
        val proj = _activeProject.value ?: return
        val target = proj.clips.filter { it.id == _selectedClipId.value }
        if (target.isEmpty()) {
            showMessage("No layer selected to copy")
            return
        }
        _copiedClips.value = target
        _copiedStyleClip.value = target.first()
        showMessage("Copied ${target.size} layer(s)")
    }

    fun pasteCopiedLayers() {
        val toPaste = _copiedClips.value
        if (toPaste.isEmpty()) {
            showMessage("Clipboard is empty")
            return
        }
        val clones = toPaste.map {
            it.copy(
                id = UUID.randomUUID().toString(),
                timelineStartMs = _playheadMs.value
            )
        }
        commitProjectEdit { p -> p.copy(clips = p.clips + clones) }
        _selectedClipId.value = clones.first().id
        showMessage("Pasted ${clones.size} layer(s)")
    }

    fun pasteStyleToSelected() {
        val style = _copiedStyleClip.value
        if (style == null) {
            showMessage("Copy a layer style first")
            return
        }
        updateSelectedClip { target ->
            target.copy(
                opacity = style.opacity,
                blendMode = style.blendMode,
                borderWidth = style.borderWidth,
                borderColorArgb = style.borderColorArgb,
                cornerRadius = style.cornerRadius,
                shadowRadius = style.shadowRadius,
                filterPreset = style.filterPreset,
                brightness = style.brightness,
                contrast = style.contrast,
                saturation = style.saturation,
                animationIn = style.animationIn,
                transitionIn = style.transitionIn
            )
        }
        showMessage("Pasted style to layer")
    }

    fun applyPresetToActiveOrNew(preset: PresetItem, onOpenEditor: (String) -> Unit) {
        val current = _activeProject.value
        if (current != null) {
            val targetId = _selectedClipId.value ?: current.clips.firstOrNull()?.id
            if (targetId != null) {
                updateClipById(targetId) { clip ->
                    clip.copy(
                        filterPreset = if (preset.filterPreset != FilterPreset.NONE) preset.filterPreset else clip.filterPreset,
                        animationIn = if (preset.animationType != AnimationType.NONE) preset.animationType else clip.animationIn,
                        transitionIn = if (preset.transitionType != TransitionType.NONE) preset.transitionType else clip.transitionIn,
                        brightness = if (preset.brightness != 0f) preset.brightness else clip.brightness,
                        contrast = if (preset.contrast != 0f) preset.contrast else clip.contrast,
                        saturation = if (preset.saturation != 0f) preset.saturation else clip.saturation
                    )
                }
                showMessage("Applied ${preset.name}")
                onOpenEditor(current.id)
                return
            }
        }
        // Otherwise create a new project preloaded with this preset as an Adjustment/Style layer
        viewModelScope.launch {
            val adj = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackIndex = 1,
                type = LayerType.ADJUSTMENT,
                name = preset.name,
                timelineStartMs = 0L,
                durationMs = 4000L,
                sourceDurationMs = 4000L,
                trimEndMs = 4000L,
                filterPreset = preset.filterPreset,
                animationIn = preset.animationType,
                transitionIn = preset.transitionType,
                brightness = preset.brightness,
                contrast = preset.contrast,
                saturation = preset.saturation
            )
            val newProj = VideoProject(
                id = UUID.randomUUID().toString(),
                name = "${preset.name} Edit",
                clips = listOf(adj)
            )
            repository.saveProject(newProj)
            openProject(newProj.id)
            onOpenEditor(newProj.id)
        }
    }

    fun toggleSavePreset(preset: PresetItem) {
        viewModelScope.launch {
            repository.toggleSavePreset(preset)
        }
    }

    fun saveSelectedAsTemplatePreset() {
        val proj = _activeProject.value ?: return
        val clip = proj.clips.firstOrNull { it.id == _selectedClipId.value } ?: proj.clips.firstOrNull()
        if (clip == null) {
            showMessage("Add a layer before saving a template")
            return
        }
        viewModelScope.launch {
            val custom = PresetItem(
                id = "custom_${System.currentTimeMillis()}",
                name = "${clip.name} Template",
                category = "Effects",
                description = "Custom template from ${proj.name}",
                filterPreset = clip.filterPreset,
                animationType = clip.animationIn,
                transitionType = clip.transitionIn,
                brightness = clip.brightness,
                contrast = clip.contrast,
                saturation = clip.saturation,
                isSaved = true,
                isCustom = true
            )
            repository.saveCustomPreset(custom)
            showMessage("Saved template to Presets")
        }
    }

    fun saveCurrentFrame(asPng: Boolean) {
        val proj = _activeProject.value ?: return
        viewModelScope.launch {
            val bmp = BitmapOverlayRenderer.renderFullFrameBitmap(context, proj, _playheadMs.value)
            val result = BitmapOverlayRenderer.saveFrameToGallery(context, bmp, asPng)
            bmp.recycle()
            result.onSuccess {
                showMessage("Saved frame (${if (asPng) "PNG" else "JPEG"}) to Pictures/NovaEditor")
            }.onFailure {
                showMessage("Failed to save frame: ${it.localizedMessage}")
            }
        }
    }

    fun startExport(settings: ExportSettings) {
        val proj = _activeProject.value ?: return
        exportEngine.startExport(proj, settings)
    }

    fun cancelExport() {
        exportEngine.cancelExport()
    }

    fun resetExportState() {
        exportEngine.resetState()
    }

    // Settings updates
    fun setPreviewQuality(quality: PreviewQuality) {
        viewModelScope.launch { settingsStore.setPreviewQuality(quality) }
    }

    fun setHardwareAcceleration(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setHardwareAcceleration(enabled) }
    }

    fun setWaveformsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setWaveformsEnabled(enabled) }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setAutoSave(enabled) }
    }

    fun setSnapToGrid(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setSnapToGrid(enabled) }
    }

    fun clearCache() {
        MediaMetadataHelper.clearAppCache(context)
        showMessage("Cleared thumbnail and render cache")
    }
}
