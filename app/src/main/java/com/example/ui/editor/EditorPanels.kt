package com.example.ui.editor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.domain.model.AnimationType
import com.example.domain.model.EditorToolTab
import com.example.domain.model.EvaluatedClipState
import com.example.domain.model.ExportQuality
import com.example.domain.model.ExportSettings
import com.example.domain.model.FilterPreset
import com.example.domain.model.LayerKeyframe
import com.example.domain.model.LayerType
import com.example.domain.model.MotionLoopType
import com.example.domain.model.ResolutionOption
import com.example.domain.model.ShapeType
import com.example.domain.model.TimelineClip
import com.example.domain.model.TransitionType
import com.example.domain.model.VideoCodecOption
import com.example.engine.BuiltInSfx
import com.example.engine.ExportUiState
import com.example.engine.MediaMetadataHelper
import com.example.engine.SoundEffectLibrary
import com.example.engine.VoiceRecorderController
import com.example.ui.theme.EditorToolbarBg
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaGreenBright
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import kotlinx.coroutines.delay
import java.io.File

enum class ClipInspectorSheet {
    NONE, SPEED, VOLUME, COLOR_FILL, BORDER_SHADOW, OPACITY_BLEND, ANIMATE, TRANSFORM, EDIT_SHAPE, EASING_CURVE, CROP_ROTATE, TRANSITIONS, EFFECTS
}

@Composable
fun EditorIdleBottomDock(
    onAddClick: () -> Unit,
    onAiClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onUpscaleClick: () -> Unit,
    onCaptionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorToolbarBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable(onClick = onAddClick)
                .testTag("editor_add_button")
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NovaGreenBright),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add layer", tint = NovaBg, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Add", style = MaterialTheme.typography.labelMedium, color = NovaGreen, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IdleDockButton(Icons.Filled.AutoAwesome, "AI", onAiClick)
            IdleDockButton(Icons.Filled.PhotoLibrary, "Library", onLibraryClick)
            IdleDockButton(Icons.Filled.Hd, "Upscale", onUpscaleClick)
            IdleDockButton(Icons.Filled.ClosedCaption, "Captions", onCaptionsClick)
        }
    }
}

@Composable
private fun IdleDockButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NovaSurfaceCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = NovaTextSecondary, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = NovaTextSecondary)
    }
}

@Composable
fun AddLayerDrawer(
    initialTab: EditorToolTab,
    brushColorArgb: Long,
    brushWidth: Float,
    onBrushColorChange: (Long) -> Unit,
    onBrushWidthChange: (Float) -> Unit,
    onDrawModeToggle: (Boolean) -> Unit,
    onClose: () -> Unit,
    onPickVideo: () -> Unit,
    onPickMultipleVideos: () -> Unit,
    onPickImage: () -> Unit,
    onPickAudio: () -> Unit,
    onAddBuiltInSfx: (BuiltInSfx) -> Unit,
    onVoiceoverRecorded: (Uri, Long) -> Unit,
    onAddText: (String, Long, Long, String, Float) -> Unit,
    onAddShape: (ShapeType, Long) -> Unit,
    onAddSticker: (String, String) -> Unit,
    onAddAdjustment: (Float, Float, Float, FilterPreset) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var mediaFilter by remember { mutableStateOf("All") }

    LaunchedEffect(selectedTab) {
        onDrawModeToggle(selectedTab == EditorToolTab.DRAW)
    }

    // Exact 2-zone Add Drawer matching XRecorder_20261206_14_d3f609bc.jpg
    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = Color(0xFF0E2126),
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            // Left Main Region (4 Top Tabs + Content)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10252B))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple(EditorToolTab.MEDIA, "Media", Icons.Filled.Image),
                        Triple(EditorToolTab.AUDIO, "Audio", Icons.Filled.Audiotrack),
                        Triple(EditorToolTab.SHAPE, "Shape", Icons.Filled.Category),
                        Triple(EditorToolTab.ELEMENT, "Element", Icons.Filled.FilterVintage)
                    ).forEach { (tab, title, icon) ->
                        val active = selectedTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(icon, contentDescription = title, tint = if (active) NovaGreen else Color(0xFFDCE4EC), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(title, style = MaterialTheme.typography.labelMedium, color = if (active) NovaGreen else Color(0xFFDCE4EC))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF0B181C))
                        .padding(10.dp)
                ) {
                    when (selectedTab) {
                        EditorToolTab.MEDIA -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Left PSD & Filter column matching XRecorder_20261206_14
                                Column(
                                    modifier = Modifier.width(66.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.clickable {
                                            onPickImage()
                                        }
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF192830),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.Layers, contentDescription = "PSD / Overlay", tint = Color.White)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("PSD", style = MaterialTheme.typography.labelSmall, color = NovaTextPrimary)
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.clickable {
                                            mediaFilter = when (mediaFilter) {
                                                "All" -> "Video"
                                                "Video" -> "Image"
                                                else -> "All"
                                            }
                                        }
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF192830),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.GridView, contentDescription = "Filter media", tint = Color.White)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(mediaFilter, style = MaterialTheme.typography.labelSmall, color = NovaTextPrimary)
                                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                // 2-column Media Action Cards
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        if (mediaFilter != "Image") {
                                            MediaPickTile(
                                                icon = Icons.Filled.VideoLibrary,
                                                title = "Import Video",
                                                subtitle = "Pick clip",
                                                accent = NovaGreen,
                                                onClick = onPickVideo,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (mediaFilter != "Video") {
                                            MediaPickTile(
                                                icon = Icons.Filled.Image,
                                                title = "Import Photo",
                                                subtitle = "Pick image",
                                                accent = Color(0xFF26C6DA),
                                                onClick = onPickImage,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    MediaPickTile(
                                        icon = Icons.Filled.Movie,
                                        title = "Merge Multi-Clips",
                                        subtitle = "Import multiple clips sequentially",
                                        accent = NovaPurpleLight,
                                        onClick = onPickMultipleVideos,
                                        modifier = Modifier.fillMaxWidth(),
                                        compactHeight = true
                                    )
                                }
                            }
                        }

                        EditorToolTab.AUDIO -> {
                            AudioAddContent(
                                onPickAudio = onPickAudio,
                                onAddBuiltInSfx = onAddBuiltInSfx,
                                onVoiceoverRecorded = onVoiceoverRecorded,
                                onShowMessage = onShowMessage
                            )
                        }

                        EditorToolTab.SHAPE -> {
                            var selectedColor by remember { mutableStateOf(0xFFFFD140L) }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ColorSwatchRow(selectedArgb = selectedColor, onSelect = { selectedColor = it })
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(ShapeType.entries) { shape ->
                                        Surface(
                                            onClick = { onAddShape(shape, selectedColor); onClose() },
                                            shape = RoundedCornerShape(12.dp),
                                            color = NovaSurfaceCard,
                                            border = BorderStroke(1.dp, NovaBorder),
                                            modifier = Modifier.height(62.dp)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(Icons.Filled.Category, contentDescription = null, tint = Color(selectedColor), modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(shape.label, style = MaterialTheme.typography.labelSmall, color = NovaTextPrimary, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EditorToolTab.ELEMENT -> {
                            val stickers = listOf(
                                "✨" to "Sparkles", "🔥" to "Fire", "⚡" to "Lightning", "💜" to "Nova Heart",
                                "🎬" to "Clapper", "🎵" to "Music Note", "🚀" to "Rocket", "💥" to "Impact",
                                "👑" to "Crown", "⭐" to "Star", "🎯" to "Target", "🔔" to "Subscribe"
                            )
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(stickers) { (symbol, label) ->
                                    Surface(
                                        onClick = { onAddSticker(symbol, label); onClose() },
                                        shape = RoundedCornerShape(12.dp),
                                        color = NovaSurfaceCard,
                                        border = BorderStroke(1.dp, NovaBorder),
                                        modifier = Modifier.height(68.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(symbol, fontSize = 24.sp)
                                            Text(label, style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        EditorToolTab.TEXT -> {
                            var textInput by remember { mutableStateOf("Nova Title") }
                            var textColor by remember { mutableStateOf(0xFFFFFFFFL) }
                            var fontKey by remember { mutableStateOf("Space Grotesk") }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = textInput,
                                        onValueChange = { textInput = it },
                                        singleLine = true,
                                        placeholder = { Text("Enter text") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            onAddText(textInput, textColor, 0x00000000L, fontKey, 36f)
                                            onClose()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NovaGreen, contentColor = NovaBg)
                                    ) {
                                        Text("Add", fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Space Grotesk", "Plus Jakarta Sans", "JetBrains Mono").forEach { f ->
                                        val active = fontKey == f
                                        Surface(
                                            onClick = { fontKey = f },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (active) NovaPurple else NovaSurfaceCard
                                        ) {
                                            Text(f.substringBefore(" "), style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                                ColorSwatchRow(selectedArgb = textColor, onSelect = { textColor = it })
                            }
                        }

                        EditorToolTab.DRAW -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Draw directly on the canvas above. Each stroke saves onto the timeline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaGreen
                                )
                                ColorSwatchRow(selectedArgb = brushColorArgb, onSelect = onBrushColorChange)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Brush ${brushWidth.toInt()}dp", style = MaterialTheme.typography.labelMedium, color = NovaTextPrimary)
                                    Slider(
                                        value = brushWidth,
                                        onValueChange = onBrushWidthChange,
                                        valueRange = 2f..24f,
                                        colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen),
                                        modifier = Modifier.weight(1f).padding(start = 10.dp)
                                    )
                                }
                            }
                        }

                        EditorToolTab.ADJUSTMENT, EditorToolTab.OBJECT -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FilterPreset.entries.filter { it != FilterPreset.NONE }) { preset ->
                                    Surface(
                                        onClick = {
                                            onAddAdjustment(0f, 0.18f, 0.15f, preset)
                                            onClose()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = NovaSurfaceCard,
                                        border = BorderStroke(1.dp, NovaBorder),
                                        modifier = Modifier.size(width = 96.dp, height = 90.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Filled.Tune, contentDescription = null, tint = NovaPurpleLight)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(preset.label, style = MaterialTheme.typography.labelSmall, color = NovaTextPrimary, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right Vertical Rail matching XRecorder_20261206_14 (Text, Draw, Adjustment, Object/Close)
            Column(
                modifier = Modifier
                    .width(84.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF0A161A))
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                RightRailToolItem(Icons.Filled.TextFields, "Text", selectedTab == EditorToolTab.TEXT) {
                    selectedTab = EditorToolTab.TEXT
                }
                RightRailToolItem(Icons.Filled.Brush, "Draw", selectedTab == EditorToolTab.DRAW) {
                    selectedTab = EditorToolTab.DRAW
                }
                RightRailToolItem(Icons.Filled.FilterVintage, "Adjustment", selectedTab == EditorToolTab.ADJUSTMENT) {
                    selectedTab = EditorToolTab.ADJUSTMENT
                }
                RightRailToolItem(Icons.Filled.Close, "Done", false) {
                    onClose()
                }
            }
        }
    }
}

@Composable
private fun RightRailToolItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) NovaGreen else Color(0xFFDCE4EC), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (active) NovaGreen else Color(0xFF9EA6B6),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MediaPickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactHeight: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier.height(if (compactHeight) 68.dp else 104.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = NovaTextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AudioAddContent(
    onPickAudio: () -> Unit,
    onAddBuiltInSfx: (BuiltInSfx) -> Unit,
    onVoiceoverRecorded: (Uri, Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val recorder = remember { VoiceRecorderController(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recordStartMs by remember { mutableLongStateOf(0L) }
    var liveAmp by remember { mutableFloatStateOf(0.1f) }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching {
                recorder.startRecording()
                recordStartMs = System.currentTimeMillis()
                isRecording = true
            }.onFailure {
                onShowMessage("Mic unavailable on this device")
            }
        } else {
            onShowMessage("Microphone permission is needed for voiceover")
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            liveAmp = recorder.readNormalizedAmplitude()
            delay(80L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) recorder.stopRecording()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPickAudio,
                colors = ButtonDefaults.buttonColors(containerColor = NovaSurfaceCard),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = NovaPurpleLight, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Music", color = NovaTextPrimary)
            }

            Button(
                onClick = {
                    if (isRecording) {
                        val dur = (System.currentTimeMillis() - recordStartMs).coerceAtLeast(500L)
                        val uri = recorder.stopRecording()
                        isRecording = false
                        if (uri != null) {
                            onVoiceoverRecorded(uri, dur)
                        }
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            runCatching {
                                recorder.startRecording()
                                recordStartMs = System.currentTimeMillis()
                                isRecording = true
                            }.onFailure {
                                onShowMessage("Mic unavailable")
                            }
                        } else {
                            audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) NovaRed else NovaGreen,
                    contentColor = if (isRecording) Color.White else NovaBg
                ),
                modifier = Modifier.weight(1f)
            ) {
                Icon(if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRecording) "Stop ${((liveAmp * 100).toInt())}%" else "Record", fontWeight = FontWeight.Bold)
            }
        }

        Text("Built-in Sound Effects", style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SoundEffectLibrary.items, key = { it.id }) { sfx ->
                Surface(
                    onClick = { onAddBuiltInSfx(sfx) },
                    shape = RoundedCornerShape(10.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = NovaGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(sfx.name, style = MaterialTheme.typography.labelSmall, color = NovaTextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedClipInspectorPanel(
    clip: TimelineClip,
    evaluated: EvaluatedClipState,
    playheadMs: Long,
    activeSheet: ClipInspectorSheet,
    activeKeyframe: LayerKeyframe?,
    hasCopiedCurve: Boolean,
    savedPaletteColors: List<Long>,
    onSaveSwatch: (Long) -> Unit,
    onSelectSheet: (ClipInspectorSheet) -> Unit,
    onTrimStart: () -> Unit,
    onSplit: () -> Unit,
    onTrimEnd: () -> Unit,
    onUpdateClip: ((TimelineClip) -> TimelineClip) -> Unit,
    onUpdateClipKeyframeAware: ((TimelineClip) -> TimelineClip) -> Unit,
    onToggleKeyframe: () -> Unit,
    onUpdateCurve: (Float, Float, Float, Float, Boolean?, Boolean?) -> Unit,
    onCopyCurve: () -> Unit,
    onPasteCurve: (Boolean) -> Unit,
    onCopyFromNeighbor: (Boolean) -> Unit,
    onSelectMotionLoop: (MotionLoopType) -> Unit,
    onReplaceMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NovaBg,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        when (activeSheet) {
            ClipInspectorSheet.TRANSFORM -> {
                MoveTransformStudioPanel(
                    clip = clip,
                    evaluated = evaluated,
                    playheadMs = playheadMs,
                    onUpdateClipKeyframeAware = onUpdateClipKeyframeAware,
                    onToggleKeyframe = onToggleKeyframe,
                    onOpenCurveEditor = { onSelectSheet(ClipInspectorSheet.EASING_CURVE) },
                    onBack = { onSelectSheet(ClipInspectorSheet.NONE) }
                )
            }

            ClipInspectorSheet.EASING_CURVE -> {
                EasingCurveStudioPanel(
                    activeKeyframe = activeKeyframe,
                    motionLoop = clip.motionLoop,
                    hasCopiedCurve = hasCopiedCurve,
                    onUpdateCurve = onUpdateCurve,
                    onCopyCurve = onCopyCurve,
                    onPasteCurve = onPasteCurve,
                    onCopyFromNeighbor = onCopyFromNeighbor,
                    onSelectMotionLoop = onSelectMotionLoop,
                    onBack = { onSelectSheet(ClipInspectorSheet.TRANSFORM) }
                )
            }

            ClipInspectorSheet.OPACITY_BLEND -> {
                OpacityBlendingStudioPanel(
                    clip = clip,
                    evaluated = evaluated,
                    playheadMs = playheadMs,
                    onUpdateClipKeyframeAware = onUpdateClipKeyframeAware,
                    onToggleKeyframe = onToggleKeyframe,
                    onOpenCurveEditor = { onSelectSheet(ClipInspectorSheet.EASING_CURVE) },
                    onBack = { onSelectSheet(ClipInspectorSheet.NONE) }
                )
            }

            ClipInspectorSheet.COLOR_FILL -> {
                ColorFillStudioPanel(
                    clip = clip,
                    evaluated = evaluated,
                    playheadMs = playheadMs,
                    savedPaletteColors = savedPaletteColors,
                    onSaveSwatch = onSaveSwatch,
                    onPickMediaFill = onReplaceMedia,
                    onUpdateClipKeyframeAware = onUpdateClipKeyframeAware,
                    onToggleKeyframe = onToggleKeyframe,
                    onOpenCurveEditor = { onSelectSheet(ClipInspectorSheet.EASING_CURVE) },
                    onBack = { onSelectSheet(ClipInspectorSheet.NONE) }
                )
            }

            ClipInspectorSheet.NONE -> {
                val hasAudio = clip.type == LayerType.VIDEO || clip.type == LayerType.AUDIO
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: Speed, Trim L, Split, Trim R, Speaker (matching XRecorder_20261206_28)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InspectorIconTile(Icons.Filled.Speed, "Speed", Modifier.weight(1f)) {
                            onSelectSheet(ClipInspectorSheet.SPEED)
                        }
                        InspectorIconTile(Icons.Filled.VerticalSplit, "Trim L", Modifier.weight(1f), cornerDot = true, onClick = onTrimStart)
                        InspectorIconTile(Icons.Filled.ContentCut, "Split", Modifier.weight(1f), cornerDot = true, onClick = onSplit)
                        InspectorIconTile(Icons.Filled.VerticalSplit, "Trim R", Modifier.weight(1f), cornerDot = true, onClick = onTrimEnd)
                        InspectorIconTile(
                            if (clip.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            "Audio",
                            Modifier.weight(1f),
                            tint = when {
                                !hasAudio -> NovaTextMuted.copy(alpha = 0.45f)
                                clip.isMuted -> NovaRed
                                else -> NovaTextPrimary
                            },
                            enabled = hasAudio
                        ) {
                            onSelectSheet(ClipInspectorSheet.VOLUME)
                        }
                    }

                    if (clip.type == LayerType.SHAPE) {
                        // Shape Inspector Rows 2 & 3 matching XRecorder_20261206_28_389aad90.jpg
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectorLabeledTile(Icons.Filled.FormatColorFill, "Color & Fill", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.COLOR_FILL)
                            }
                            InspectorLabeledTile(Icons.Filled.BorderStyle, "Border & Shadow", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.BORDER_SHADOW)
                            }
                            InspectorLabeledTile(Icons.Filled.WaterDrop, "Opacity & Blending", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.OPACITY_BLEND)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectorSmallLabeledTile(Icons.Filled.OpenWith, "Move &\nTransform", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.TRANSFORM)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.Category, "Edit shape", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.EDIT_SHAPE)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.StarBorder, "Animate", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.ANIMATE)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.AutoAwesome, "Effects", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.EFFECTS)
                            }
                        }
                    } else {
                        // Standard Media / Text Inspector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectorLabeledTile(Icons.Filled.BorderStyle, "Border & Shadow", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.BORDER_SHADOW)
                            }
                            InspectorLabeledTile(Icons.Filled.Opacity, "Opacity & Blending", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.OPACITY_BLEND)
                            }
                            InspectorLabeledTile(Icons.Filled.StarBorder, "Animate", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.ANIMATE)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectorSmallLabeledTile(Icons.Filled.OpenWith, "Move &\nTransform", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.TRANSFORM)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.Crop, "Crop &\nRotate", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.CROP_ROTATE)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.Layers, "Transitions", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.TRANSITIONS)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.AutoAwesome, "Effects", Modifier.weight(1f)) {
                                onSelectSheet(ClipInspectorSheet.EFFECTS)
                            }
                            InspectorSmallLabeledTile(Icons.Filled.SwapHoriz, "Replace", Modifier.weight(1f), onClick = onReplaceMedia)
                        }
                    }
                }
            }

            else -> {
                ClipDetailSubPanel(
                    clip = clip,
                    sheet = activeSheet,
                    onUpdateClip = onUpdateClip,
                    onBack = { onSelectSheet(ClipInspectorSheet.NONE) }
                )
            }
        }
    }
}

@Composable
private fun InspectorIconTile(
    icon: ImageVector,
    contentDesc: String,
    modifier: Modifier = Modifier,
    tint: Color = NovaTextPrimary,
    enabled: Boolean = true,
    cornerDot: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF151829),
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier.height(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(22.dp))
            if (cornerDot) {
                Canvas(modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(6.dp)) {
                    val p = Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(p, color = Color(0xFFCBD5E1))
                }
            }
        }
    }
}

@Composable
private fun InspectorLabeledTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF151829),
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier.height(68.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = NovaTextPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InspectorSmallLabeledTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF151829),
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier.height(72.dp)
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = NovaTextPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = NovaTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ClipDetailSubPanel(
    clip: TimelineClip,
    sheet: ClipInspectorSheet,
    onUpdateClip: ((TimelineClip) -> TimelineClip) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (sheet) {
                    ClipInspectorSheet.SPEED -> "Playback Speed"
                    ClipInspectorSheet.VOLUME -> "Audio & Volume"
                    ClipInspectorSheet.BORDER_SHADOW -> "Border & Shadow"
                    ClipInspectorSheet.ANIMATE -> "Layer Animation"
                    ClipInspectorSheet.EDIT_SHAPE -> "Edit Shape"
                    ClipInspectorSheet.CROP_ROTATE -> "Crop & Rotate"
                    ClipInspectorSheet.TRANSITIONS -> "Clip Transition"
                    ClipInspectorSheet.EFFECTS -> "Filters & Color Effects"
                    else -> ""
                },
                style = MaterialTheme.typography.titleMedium,
                color = NovaTextPrimary,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onBack) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = NovaGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Done", color = NovaGreen, fontWeight = FontWeight.Bold)
            }
        }

        when (sheet) {
            ClipInspectorSheet.SPEED -> {
                Text("Speed: ${String.format("%.2fx", clip.speed)}", style = MaterialTheme.typography.labelLarge, color = NovaGreen)
                Slider(
                    value = clip.speed,
                    onValueChange = { s ->
                        onUpdateClip {
                            val newDur = ((it.trimEndMs - it.trimStartMs) / s.coerceIn(0.25f, 4f)).toLong().coerceAtLeast(250L)
                            it.copy(speed = s, durationMs = newDur)
                        }
                    },
                    valueRange = 0.25f..4.0f,
                    colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { spd ->
                        Surface(
                            onClick = {
                                onUpdateClip {
                                    val newDur = ((it.trimEndMs - it.trimStartMs) / spd).toLong().coerceAtLeast(250L)
                                    it.copy(speed = spd, durationMs = newDur)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (kotlin.math.abs(clip.speed - spd) < 0.05f) NovaGreen else NovaSurfaceCard
                        ) {
                            Text("${spd}x", color = if (kotlin.math.abs(clip.speed - spd) < 0.05f) NovaBg else NovaTextPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }

            ClipInspectorSheet.VOLUME -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Volume ${(clip.volume * 100).toInt()}%", color = NovaTextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Mute", color = NovaTextSecondary, modifier = Modifier.padding(end = 8.dp))
                        Switch(
                            checked = clip.isMuted,
                            onCheckedChange = { m -> onUpdateClip { it.copy(isMuted = m) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = NovaRed)
                        )
                    }
                }
                Slider(
                    value = clip.volume,
                    onValueChange = { v -> onUpdateClip { it.copy(volume = v) } },
                    valueRange = 0f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                )
            }

            ClipInspectorSheet.BORDER_SHADOW -> {
                Text("Border Width: ${clip.borderWidth.toInt()}dp • Corner: ${clip.cornerRadius.toInt()}dp", color = NovaTextSecondary)
                Slider(
                    value = clip.borderWidth,
                    onValueChange = { bw -> onUpdateClip { it.copy(borderWidth = bw) } },
                    valueRange = 0f..16f,
                    colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                )
                Slider(
                    value = clip.cornerRadius,
                    onValueChange = { cr -> onUpdateClip { it.copy(cornerRadius = cr) } },
                    valueRange = 0f..48f,
                    colors = SliderDefaults.colors(thumbColor = NovaPurpleLight, activeTrackColor = NovaPurpleLight)
                )
            }

            ClipInspectorSheet.EDIT_SHAPE -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ShapeType.entries) { st ->
                        val active = clip.shapeType == st
                        Surface(
                            onClick = { onUpdateClip { it.copy(shapeType = st, name = st.label) } },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) NovaGreen else NovaSurfaceCard
                        ) {
                            Text(st.label, color = if (active) NovaBg else NovaTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                }
                Text("Corner Roundness: ${clip.cornerRadius.toInt()}dp", style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary)
                Slider(
                    value = clip.cornerRadius,
                    onValueChange = { cr -> onUpdateClip { it.copy(cornerRadius = cr) } },
                    valueRange = 0f..48f,
                    colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                )
            }

            ClipInspectorSheet.ANIMATE -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AnimationType.entries) { anim ->
                        val active = clip.animationIn == anim
                        Surface(
                            onClick = { onUpdateClip { it.copy(animationIn = anim) } },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) NovaGreen else NovaSurfaceCard
                        ) {
                            Text(anim.label, color = if (active) NovaBg else NovaTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            ClipInspectorSheet.CROP_ROTATE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUpdateClip { it.copy(rotationDegrees = (it.rotationDegrees + 90f) % 360f) } },
                        colors = ButtonDefaults.buttonColors(containerColor = NovaPurple)
                    ) {
                        Icon(Icons.Filled.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rotate 90°")
                    }
                    listOf(
                        "Full" to listOf(0f, 0f, 1f, 1f),
                        "Square" to listOf(0.1f, 0.1f, 0.9f, 0.9f),
                        "Cinema" to listOf(0f, 0.2f, 1f, 0.8f),
                        "Vertical" to listOf(0.2f, 0f, 0.8f, 1f)
                    ).forEach { (label, edges) ->
                        OutlinedButton(onClick = {
                            onUpdateClip {
                                it.copy(cropLeft = edges[0], cropTop = edges[1], cropRight = edges[2], cropBottom = edges[3])
                            }
                        }) {
                            Text(label, color = NovaTextPrimary)
                        }
                    }
                }
            }

            ClipInspectorSheet.TRANSITIONS -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TransitionType.entries) { tr ->
                        val active = clip.transitionIn == tr
                        Surface(
                            onClick = { onUpdateClip { it.copy(transitionIn = tr) } },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) NovaGreen else NovaSurfaceCard
                        ) {
                            Text(tr.label, color = if (active) NovaBg else NovaTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            ClipInspectorSheet.EFFECTS -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FilterPreset.entries) { filter ->
                        val active = clip.filterPreset == filter
                        Surface(
                            onClick = { onUpdateClip { it.copy(filterPreset = filter) } },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) NovaPurple else NovaSurfaceCard
                        ) {
                            Text(filter.label, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Brightness", style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary)
                        Slider(
                            value = clip.brightness,
                            onValueChange = { b -> onUpdateClip { it.copy(brightness = b) } },
                            valueRange = -0.6f..0.6f,
                            colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Contrast", style = MaterialTheme.typography.labelSmall, color = NovaTextSecondary)
                        Slider(
                            value = clip.contrast,
                            onValueChange = { c -> onUpdateClip { it.copy(contrast = c) } },
                            valueRange = -0.6f..0.6f,
                            colors = SliderDefaults.colors(thumbColor = NovaGreen, activeTrackColor = NovaGreen)
                        )
                    }
                }
            }

            else -> {}
        }
    }
}

@Composable
fun ColorSwatchRow(
    selectedArgb: Long,
    onSelect: (Long) -> Unit
) {
    val swatches = listOf(
        0xFFFFD140L, 0xFFFFFFFFL, 0xFF00E676L, 0xFF6F4BFFL, 0xFFE040FBL,
        0xFFFF453AL, 0xFF2979FFL, 0xFF000000L
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        swatches.forEach { argb ->
            val selected = selectedArgb == argb
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(2.dp, if (selected) NovaGreen else NovaBorder, CircleShape)
                    .clickable { onSelect(argb) }
            )
        }
    }
}

@Composable
fun ExportVideoDialog(
    exportState: ExportUiState,
    defaultResolution: ResolutionOption,
    defaultFps: Int,
    onStartExport: (ExportSettings) -> Unit,
    onCancelExport: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var resolution by remember { mutableStateOf(defaultResolution) }
    var fps by remember { mutableStateOf(defaultFps) }
    var quality by remember { mutableStateOf(ExportQuality.HIGH) }
    var codec by remember { mutableStateOf(VideoCodecOption.H264) }
    var includeAudio by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = {
            if (exportState !is ExportUiState.Exporting) onDismiss()
        },
        containerColor = NovaSurface,
        title = {
            Text(
                text = when (exportState) {
                    is ExportUiState.Exporting -> "Rendering Video..."
                    is ExportUiState.Completed -> "Export Complete"
                    is ExportUiState.Error -> "Export Failed"
                    ExportUiState.Idle -> "Export Video (Media3)"
                },
                color = NovaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (exportState) {
                    ExportUiState.Idle -> {
                        Text("Resolution", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            ResolutionOption.entries.forEach { res ->
                                val active = resolution == res
                                Surface(
                                    onClick = { resolution = res },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) NovaGreen else NovaSurfaceCard
                                ) {
                                    Text(res.shortName, color = if (active) NovaBg else NovaTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }

                        Text("Frame Rate (FPS)", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(24, 30, 60).forEach { f ->
                                val active = fps == f
                                Surface(
                                    onClick = { fps = f },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) NovaGreen else NovaSurfaceCard
                                ) {
                                    Text("$f fps", color = if (active) NovaBg else NovaTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                            }
                        }

                        Text("Quality & Bitrate", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            ExportQuality.entries.forEach { q ->
                                val active = quality == q
                                Surface(
                                    onClick = { quality = q },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) NovaPurple else NovaSurfaceCard
                                ) {
                                    Text("${q.label} (${q.bitrateMbps}M)", color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                }
                            }
                        }

                        Text("Codec", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VideoCodecOption.entries.forEach { c ->
                                val active = codec == c
                                Surface(
                                    onClick = { codec = c },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) NovaPurple else NovaSurfaceCard
                                ) {
                                    Text(c.label, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Include Audio Tracks", color = NovaTextPrimary)
                            Switch(
                                checked = includeAudio,
                                onCheckedChange = { includeAudio = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = NovaBg, checkedTrackColor = NovaGreen)
                            )
                        }
                    }

                    is ExportUiState.Exporting -> {
                        Text(
                            "Encoding ${resolution.shortName} • ${fps}fps • ${codec.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary
                        )
                        LinearProgressIndicator(
                            progress = { exportState.progressPercent / 100f },
                            color = NovaGreen,
                            trackColor = NovaSurfaceHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            "${exportState.progressPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = NovaGreen
                        )
                    }

                    is ExportUiState.Completed -> {
                        Text(
                            "Saved to Movies/NovaEditor in Gallery!",
                            style = MaterialTheme.typography.titleSmall,
                            color = NovaGreen
                        )
                        Text(
                            "File size: ${MediaMetadataHelper.formatBytes(exportState.fileSizeBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary
                        )
                        Button(
                            onClick = {
                                val file = File(exportState.filePath)
                                val shareUri = if (file.exists()) {
                                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                } else exportState.outputUri
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, shareUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Exported Video"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NovaPurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Share Video")
                        }
                    }

                    is ExportUiState.Error -> {
                        Text(exportState.message, color = NovaRed, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            when (exportState) {
                ExportUiState.Idle -> {
                    Button(
                        onClick = {
                            onStartExport(ExportSettings(resolution, fps, quality, codec, includeAudio))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NovaGreen, contentColor = NovaBg)
                    ) {
                        Text("Export MP4", fontWeight = FontWeight.Bold)
                    }
                }
                is ExportUiState.Exporting -> {
                    TextButton(onClick = onCancelExport) {
                        Text("Cancel", color = NovaRed)
                    }
                }
                else -> {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = NovaGreen, contentColor = NovaBg)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            if (exportState is ExportUiState.Idle) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = NovaTextSecondary)
                }
            }
        }
    )
}
