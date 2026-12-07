package com.example.ui.editor

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.EditorToolTab
import com.example.domain.model.FilterPreset
import com.example.domain.model.KeyframeEvaluator
import com.example.domain.model.LayerType
import com.example.domain.model.PreviewQuality
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import com.example.ui.components.CreateProjectSheet
import com.example.ui.theme.EditorToolbarBg
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaCyan
import com.example.ui.theme.NovaDivider
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTeal
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import com.example.ui.viewmodel.NovaViewModel

@Composable
fun EditorScreen(
    viewModel: NovaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPresets: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val project by viewModel.activeProject.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val copiedClips by viewModel.copiedClips.collectAsStateWithLifecycle()
    val copiedEasingCurve by viewModel.copiedEasingCurve.collectAsStateWithLifecycle()
    val savedPaletteColors by viewModel.savedPaletteColors.collectAsStateWithLifecycle()
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    BackHandler {
        viewModel.closeActiveProject()
        onNavigateBack()
    }

    val currentProject = project ?: return

    val selectedClip = remember(currentProject.clips, selectedClipId) {
        currentProject.clips.firstOrNull { it.id == selectedClipId }
    }

    // UI states
    var previewWeight by remember { mutableFloatStateOf(0.46f) }
    var canvasZoom by remember { mutableFloatStateOf(1.0f) }
    var showRuleOfThirds by remember { mutableStateOf(false) }
    var addDrawerTab by remember { mutableStateOf<EditorToolTab?>(null) }
    var inspectorSheet by remember(selectedClipId) { mutableStateOf(ClipInspectorSheet.NONE) }
    var isDrawMode by remember { mutableStateOf(false) }
    var brushColorArgb by remember { mutableStateOf(0xFF00E676L) }
    var brushWidth by remember { mutableFloatStateOf(8f) }

    // Dropdown menus matching Screenshots 2, 3, 4
    var showTopMoreMenu by remember { mutableStateOf(false) }
    var showLayerClipboardMenu by remember { mutableStateOf(false) }
    var showCanvasViewMenu by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showCompositionSheet by remember { mutableStateOf(false) }
    var showRenameClipDialog by remember { mutableStateOf(false) }

    // Media Pickers (Play-policy compliant zero-permission PickVisualMedia & SAF OpenDocument)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importMediaUri(it, isVideo = true) }
    }

    val multiVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        uris.forEach { uri -> viewModel.importMediaUri(uri, isVideo = true) }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importMediaUri(it, isVideo = false) }
    }

    val replaceMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (selectedClip?.type == LayerType.SHAPE) {
                viewModel.updateSelectedClip { it.copy(fillMediaUri = uri.toString()) }
            } else {
                val mime = context.contentResolver.getType(uri) ?: ""
                viewModel.replaceSelectedMedia(uri, isVideo = mime.startsWith("video"))
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.importAudioUri(it)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBg)
    ) {
        // Editor Top Bar matching Screenshots 1 & 7
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorToolbarBg)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = {
                        viewModel.closeActiveProject()
                        onNavigateBack()
                    },
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NovaTextPrimary)
                }

                if (selectedClip != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showRenameClipDialog = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = selectedClip.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = NovaTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.Edit, contentDescription = "Rename layer", tint = NovaTextSecondary, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentProject.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = NovaTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF4D8D))
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (selectedClip != null) {
                    IconButton(onClick = { viewModel.duplicateSelectedOrAll() }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate layer", tint = NovaTextSecondary)
                    }
                    IconButton(onClick = { viewModel.deleteSelectedClip() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete layer", tint = NovaRed)
                    }
                }

                IconButton(onClick = onNavigateToPresets) {
                    Icon(Icons.Filled.Diamond, contentDescription = "Presets & Pro", tint = NovaPurpleLight)
                }

                Box {
                    Surface(
                        onClick = { showTopMoreMenu = true },
                        shape = CircleShape,
                        color = NovaTeal,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("editor_more_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Project menu", tint = NovaCyan)
                        }
                    }

                    // Screenshot 4 Dropdown Menu
                    DropdownMenu(
                        expanded = showTopMoreMenu,
                        onDismissRequest = { showTopMoreMenu = false },
                        containerColor = NovaSurfaceHighest
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Tune, contentDescription = null, tint = NovaTextSecondary) },
                            text = { Text("Composition settings", color = NovaTextPrimary) },
                            onClick = {
                                showTopMoreMenu = false
                                showCompositionSheet = true
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null, tint = NovaGreen) },
                            text = { Text("Share project", color = NovaTextPrimary) },
                            onClick = {
                                showTopMoreMenu = false
                                val json = viewModel.exportProjectJson(currentProject)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${currentProject.name}.nova.json")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Project"))
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null, tint = NovaCyan) },
                            text = { Text("Export video", color = NovaTextPrimary) },
                            onClick = {
                                showTopMoreMenu = false
                                viewModel.stopPlayback()
                                viewModel.resetExportState()
                                showExportDialog = true
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null, tint = NovaTextSecondary) },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Collaborate (real time)", color = NovaTextPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(shape = RoundedCornerShape(6.dp), color = NovaPurple) {
                                        Text("PRO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            },
                            onClick = {
                                showTopMoreMenu = false
                                viewModel.showMessage("Real-time collaboration requires cloud sync (Local Mode active)")
                            }
                        )
                    }
                }
            }
        }

        // Video Preview Canvas
        EditorPreviewCanvas(
            project = currentProject,
            playheadMs = playheadMs,
            isPlaying = isPlaying,
            selectedClipId = selectedClipId,
            previewQuality = prefs.previewQuality,
            canvasZoom = canvasZoom,
            showRuleOfThirds = showRuleOfThirds,
            isDrawMode = isDrawMode,
            brushColorArgb = brushColorArgb,
            brushWidth = brushWidth,
            onSelectClip = { viewModel.selectClip(it) },
            onDragSelectedClip = { dx, dy ->
                viewModel.updateClipPropertyWithKeyframeAwareness {
                    val eval = KeyframeEvaluator.evaluateAt(it, playheadMs)
                    it.copy(
                        offsetX = (eval.offsetX + dx).coerceIn(-1.2f, 1.2f),
                        offsetY = (eval.offsetY + dy).coerceIn(-1.2f, 1.2f)
                    )
                }
            },
            onAddDrawingStroke = { stroke ->
                viewModel.addDrawingClip(listOf(stroke))
            },
            onCyclePreviewQuality = {
                val next = when (prefs.previewQuality) {
                    PreviewQuality.FULL -> PreviewQuality.HALF
                    PreviewQuality.HALF -> PreviewQuality.QUARTER
                    PreviewQuality.QUARTER -> PreviewQuality.FULL
                }
                viewModel.setPreviewQuality(next)
                viewModel.showMessage("Preview proxy: ${next.label}")
            },
            onOpenPresetsQuick = onNavigateToPresets,
            onOpenCompositionSettings = { showCompositionSheet = true },
            modifier = Modifier
                .weight(previewWeight)
                .fillMaxWidth()
        )

        // Draggable Resize Handle between Preview and Timeline matching Screenshots 1 & 7
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .background(EditorToolbarBg)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        previewWeight = (previewWeight + dragAmount / 1800f).coerceIn(0.28f, 0.65f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.UnfoldMore, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(14.dp))
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(NovaTextSecondary)
                )
                Icon(Icons.Filled.UnfoldMore, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(14.dp))
            }
        }

        // 7-Button Transport & Action Bar matching Screenshots 1, 2, 3, 7
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorToolbarBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IconButton(onClick = { viewModel.undo() }, enabled = canUndo) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    tint = if (canUndo) NovaTextPrimary else NovaTextMuted
                )
            }
            IconButton(onClick = { viewModel.redo() }, enabled = canRedo) {
                Icon(
                    Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    tint = if (canRedo) NovaTextPrimary else NovaTextMuted
                )
            }
            IconButton(onClick = { viewModel.seekTo(0L) }) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Jump to start", tint = NovaTextPrimary)
            }
            IconButton(
                onClick = { viewModel.togglePlayback() },
                modifier = Modifier.testTag("editor_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            IconButton(onClick = { viewModel.seekTo(currentProject.totalDurationMs) }) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Jump to end", tint = NovaTextPrimary)
            }

            // Layer Clipboard Menu (Screenshot 2)
            Box {
                IconButton(onClick = { showLayerClipboardMenu = true }) {
                    Icon(Icons.Filled.LibraryAdd, contentDescription = "Layer options", tint = NovaTextPrimary)
                }
                DropdownMenu(
                    expanded = showLayerClipboardMenu,
                    onDismissRequest = { showLayerClipboardMenu = false },
                    containerColor = NovaSurfaceHighest
                ) {
                    val activeCount = if (selectedClip != null) 1 else 0
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.SelectAll, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Select all layers", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.selectAllLayers() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Duplicate $activeCount Layers", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.duplicateSelectedOrAll() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Copy $activeCount Layers (including style)", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.copySelectedLayers() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Paste ${copiedClips.size} Layers", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.pasteCopiedLayers() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.FormatPaint, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Paste Style", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.pasteStyleToSelected() }
                    )
                    HorizontalDivider(color = NovaDivider)
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Replace media", color = NovaTextPrimary) },
                        onClick = {
                            showLayerClipboardMenu = false
                            if (selectedClip != null) {
                                replaceMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            } else {
                                viewModel.showMessage("Select a media layer first")
                            }
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Tune, contentDescription = null, tint = NovaTextSecondary) },
                        text = { Text("Save as template", color = NovaTextPrimary) },
                        onClick = { showLayerClipboardMenu = false; viewModel.saveSelectedAsTemplatePreset() }
                    )
                }
            }

            // Canvas View & Frame Save Menu (Screenshot 3)
            Box {
                IconButton(onClick = { showCanvasViewMenu = true }) {
                    Icon(Icons.Filled.AspectRatio, contentDescription = "Canvas view options", tint = NovaTextPrimary)
                }
                DropdownMenu(
                    expanded = showCanvasViewMenu,
                    onDismissRequest = { showCanvasViewMenu = false },
                    containerColor = NovaSurfaceHighest
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.ZoomOut, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Zoom out • ${(canvasZoom * 100).toInt()}%", color = NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; canvasZoom = (canvasZoom - 0.25f).coerceAtLeast(0.5f) }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Zoom in", color = NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; canvasZoom = (canvasZoom + 0.25f).coerceAtMost(2.5f) }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.FitScreen, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Fit (100%)", color = NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; canvasZoom = 1.0f }
                    )
                    HorizontalDivider(color = NovaDivider)
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.GridOn, contentDescription = null, tint = if (showRuleOfThirds) NovaGreen else NovaTextPrimary) },
                        text = { Text("Rule of thirds grid", color = if (showRuleOfThirds) NovaGreen else NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; showRuleOfThirds = !showRuleOfThirds }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Save frame (PNG)", color = NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; viewModel.saveCurrentFrame(asPng = true) }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, tint = NovaTextPrimary) },
                        text = { Text("Save frame (JPEG)", color = NovaTextPrimary) },
                        onClick = { showCanvasViewMenu = false; viewModel.saveCurrentFrame(asPng = false) }
                    )
                }
            }
        }

        // Multi-Track Timeline
        EditorTimelinePanel(
            project = currentProject,
            playheadMs = playheadMs,
            selectedClipId = selectedClipId,
            showWaveforms = prefs.showTimelineWaveforms,
            onSeekTo = { viewModel.seekTo(it) },
            onSelectClip = {
                viewModel.selectClip(it)
                if (it != null) addDrawerTab = null
            },
            onToggleVisibility = { id ->
                viewModel.updateClipById(id) { it.copy(isVisible = !it.isVisible) }
            },
            onToggleLock = { id ->
                viewModel.updateClipById(id) { it.copy(isLocked = !it.isLocked) }
            },
            onMoveClip = { id, newStart ->
                viewModel.updateClipById(id) { it.copy(timelineStartMs = newStart) }
            },
            onTrimClipRight = { id, newDur ->
                viewModel.updateClipById(id) { clip ->
                    val clamped = newDur.coerceIn(300L, (clip.sourceDurationMs / clip.speed).toLong().coerceAtLeast(10_000L))
                    clip.copy(
                        durationMs = clamped,
                        trimEndMs = (clip.trimStartMs + (clamped * clip.speed).toLong()).coerceAtLeast(clip.trimStartMs + 250L)
                    )
                }
            },
            onCollapseToggle = {
                previewWeight = if (previewWeight < 0.55f) 0.58f else 0.42f
            },
            modifier = Modifier
                .weight(1f - previewWeight)
                .fillMaxWidth()
        )

        // Bottom Contextual Panel (Add Drawer OR Selected Layer Inspector OR Idle Dock)
        when {
            addDrawerTab != null -> {
                AddLayerDrawer(
                    initialTab = addDrawerTab!!,
                    brushColorArgb = brushColorArgb,
                    brushWidth = brushWidth,
                    onBrushColorChange = { brushColorArgb = it },
                    onBrushWidthChange = { brushWidth = it },
                    onDrawModeToggle = { isDrawMode = it },
                    onClose = {
                        addDrawerTab = null
                        isDrawMode = false
                    },
                    onPickVideo = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        addDrawerTab = null
                    },
                    onPickMultipleVideos = {
                        multiVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        addDrawerTab = null
                    },
                    onPickImage = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        addDrawerTab = null
                    },
                    onPickAudio = {
                        audioPicker.launch(arrayOf("audio/*"))
                        addDrawerTab = null
                    },
                    onAddBuiltInSfx = { sfx ->
                        viewModel.addBuiltInSfx(sfx)
                    },
                    onVoiceoverRecorded = { uri, dur ->
                        viewModel.importAudioUri(uri, label = "Voiceover (${dur / 1000}s)")
                    },
                    onAddText = { txt, col, bg, font, size ->
                        viewModel.addTextClip(txt, col, bg, font, size)
                    },
                    onAddShape = { shape, col ->
                        viewModel.addShapeClip(shape, col)
                    },
                    onAddSticker = { sym, name ->
                        viewModel.addStickerClip(sym, name)
                    },
                    onAddAdjustment = { b, c, s, filter ->
                        viewModel.addAdjustmentClip(b, c, s, filter)
                    },
                    onShowMessage = { viewModel.showMessage(it) }
                )
            }

            selectedClip != null -> {
                val evaluated = remember(selectedClip, playheadMs) {
                    KeyframeEvaluator.evaluateAt(selectedClip, playheadMs)
                }
                val activeKf = remember(selectedClip, playheadMs) {
                    viewModel.activeSegmentKeyframe(selectedClip)
                }
                SelectedClipInspectorPanel(
                    clip = selectedClip,
                    evaluated = evaluated,
                    playheadMs = playheadMs,
                    activeSheet = inspectorSheet,
                    activeKeyframe = activeKf,
                    hasCopiedCurve = copiedEasingCurve != null,
                    savedPaletteColors = savedPaletteColors,
                    onSaveSwatch = { viewModel.addSavedColorToPalette(it) },
                    onSelectSheet = { inspectorSheet = it },
                    onTrimStart = { viewModel.trimStartToPlayhead() },
                    onSplit = { viewModel.splitSelectedAtPlayhead() },
                    onTrimEnd = { viewModel.trimEndToPlayhead() },
                    onUpdateClip = { fn -> viewModel.updateSelectedClip(fn) },
                    onUpdateClipKeyframeAware = { fn -> viewModel.updateClipPropertyWithKeyframeAwareness(fn) },
                    onToggleKeyframe = { viewModel.toggleKeyframeAtPlayhead() },
                    onUpdateCurve = { p1x, p1y, p2x, p2y, curved, overshoot ->
                        viewModel.updateActiveEasingCurve(p1x, p1y, p2x, p2y, curved, overshoot)
                    },
                    onCopyCurve = { viewModel.copyActiveEasingCurve() },
                    onPasteCurve = { all -> viewModel.pasteEasingCurve(all) },
                    onCopyFromNeighbor = { prev -> viewModel.copyCurveFromNeighbor(prev) },
                    onSelectMotionLoop = { loop -> viewModel.updateSelectedClip { it.copy(motionLoop = loop) } },
                    onReplaceMedia = {
                        replaceMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }
                )
            }

            else -> {
                EditorIdleBottomDock(
                    onAddClick = { addDrawerTab = EditorToolTab.MEDIA },
                    onAiClick = {
                        viewModel.addAdjustmentClip(0f, 0.25f, 0.2f, FilterPreset.CYBER)
                        viewModel.showMessage("Applied AI Cyber Enhancement layer")
                    },
                    onLibraryClick = { addDrawerTab = EditorToolTab.ELEMENT },
                    onUpscaleClick = {
                        if (currentProject.clips.isNotEmpty()) {
                            viewModel.showMessage("Export at 2K / 4K in Export settings to upscale output")
                            showExportDialog = true
                        } else {
                            viewModel.showMessage("Add a video or image first to upscale")
                        }
                    },
                    onCaptionsClick = {
                        viewModel.addTextClip("Caption Text", 0xFFFFFFFFL, 0xCC0D0E1BL, "Plus Jakarta Sans", 26f)
                    }
                )
            }
        }
    }

    if (showExportDialog) {
        ExportVideoDialog(
            exportState = exportState,
            defaultResolution = currentProject.config.resolution,
            defaultFps = currentProject.config.fps,
            onStartExport = { settings -> viewModel.startExport(settings) },
            onCancelExport = { viewModel.cancelExport() },
            onDismiss = {
                showExportDialog = false
                viewModel.resetExportState()
            }
        )
    }

    if (showCompositionSheet) {
        CreateProjectSheet(
            defaultProjectNumber = 1,
            initialConfig = currentProject.config,
            onDismiss = { showCompositionSheet = false },
            onCreateProject = { newName, newConfig ->
                viewModel.updateProjectConfig(newConfig, newName)
                showCompositionSheet = false
            },
            onProClick = {
                viewModel.showMessage("Collaboration available in Cloud PRO")
            }
        )
    }

    if (showRenameClipDialog && selectedClip != null) {
        var clipName by remember(selectedClip.id) { mutableStateOf(selectedClip.name) }
        AlertDialog(
            onDismissRequest = { showRenameClipDialog = false },
            containerColor = NovaSurface,
            title = { Text("Rename Layer", color = NovaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = clipName,
                    onValueChange = { clipName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSelectedClip { it.copy(name = clipName.trim().ifEmpty { it.name }) }
                        showRenameClipDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaGreen, contentColor = NovaBg)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameClipDialog = false }) { Text("Cancel") }
            }
        )
    }
}
