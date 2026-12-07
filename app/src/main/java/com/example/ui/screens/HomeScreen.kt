package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.AiToolKind
import com.example.domain.model.VideoProject
import com.example.engine.AiImageProcessor
import com.example.engine.BitmapOverlayRenderer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaPurpleSoft
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun HomeScreen(
    projects: List<VideoProject>,
    onNewCompositionClick: () -> Unit,
    onOpenProjectsTab: () -> Unit,
    onOpenProject: (String) -> Unit,
    onImageProcessedToGallery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedAiTool by remember { mutableStateOf<AiToolKind?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner Card matching Screenshot 15
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(NovaSurfaceCard)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Nova Editor studio banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xE80A0C18),
                                    Color(0xB8111326),
                                    Color(0x450B0C18)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "WELCOME",
                            style = MaterialTheme.typography.labelMedium,
                            color = NovaTextSecondary,
                            letterSpacing = 1.4.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Turn your ideas into reality.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pro editing in your pocket.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD0D4F0)
                        )
                    }

                    Button(
                        onClick = onNewCompositionClick,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NovaPurple,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("home_new_composition_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "New composition",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 2-Column Feature Row: AI Lab & Projects
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { selectedAiTool = AiToolKind.REMOVE_BG },
                    shape = RoundedCornerShape(18.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaPurple.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(142.dp)
                        .testTag("home_ai_lab_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1D153B), NovaSurfaceCard)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                tint = NovaPurpleLight,
                                modifier = Modifier.size(26.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AI Lab",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NovaTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Advanced tools to take your edits further.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NovaTextSecondary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = NovaTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = onOpenProjectsTab,
                    shape = RoundedCornerShape(18.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(142.dp)
                        .testTag("home_projects_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = NovaTextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Projects",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NovaTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Open, organize and keep editing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaTextSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = NovaTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Your projects horizontal section
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your projects",
                        style = MaterialTheme.typography.titleLarge,
                        color = NovaTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenProjectsTab)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = NovaTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (projects.isEmpty()) {
                    Surface(
                        onClick = onNewCompositionClick,
                        shape = RoundedCornerShape(16.dp),
                        color = NovaSurface,
                        border = BorderStroke(1.dp, NovaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NovaPurpleSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Folder, contentDescription = null, tint = NovaPurpleLight)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No compositions yet", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                                Text(
                                    "Tap to create your first video project",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaTextSecondary
                                )
                            }
                            Icon(Icons.Filled.Add, contentDescription = null, tint = NovaPurpleLight)
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(projects.take(10), key = { it.id }) { proj ->
                            HomeProjectThumbCard(
                                project = proj,
                                onClick = { onOpenProject(proj.id) }
                            )
                        }
                    }
                }
            }
        }

        // AI Tools Section matching Screenshot 12
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI tools",
                        style = MaterialTheme.typography.titleLarge,
                        color = NovaTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedAiTool = AiToolKind.REMOVE_BG }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("See all", style = MaterialTheme.typography.bodyMedium, color = NovaTextSecondary)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = NovaTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val tools = AiToolKind.entries
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    tools.chunked(2).forEach { rowTools ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowTools.forEach { tool ->
                                AiToolCard(
                                    tool = tool,
                                    icon = aiToolIcon(tool),
                                    onClick = { selectedAiTool = tool },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedAiTool?.let { activeTool ->
        AiToolProcessorDialog(
            tool = activeTool,
            onDismiss = { selectedAiTool = null },
            onSavedToGallery = { msg ->
                onImageProcessedToGallery(msg)
                selectedAiTool = null
            }
        )
    }
}

@Composable
private fun HomeProjectThumbCard(
    project: VideoProject,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = Modifier
            .width(196.dp)
            .height(126.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val thumbFile = project.thumbnailPath?.let { File(it) }?.takeIf { it.exists() }
            if (thumbFile != null) {
                AsyncImage(
                    model = thumbFile,
                    contentDescription = project.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(project.config.backgroundOption.colorArgb),
                                    NovaPurpleSoft
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = NovaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Duration pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC0D0E1B),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = formatTimecode(project.totalDurationMs),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Auto / FPS badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC0D0E1B),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = "${project.config.fps}fps",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaTextSecondary,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun AiToolCard(
    tool: AiToolKind,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier
            .height(176.dp)
            .testTag("ai_tool_${tool.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NovaPurpleSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tool.title,
                    tint = NovaPurpleLight,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NovaTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tool.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AiToolProcessorDialog(
    tool: AiToolKind,
    onDismiss: () -> Unit,
    onSavedToGallery: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sourceUri by remember { mutableStateOf<Uri?>(null) }
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            sourceUri = uri
            isProcessing = true
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }
                if (decoded != null) {
                    processedBitmap = AiImageProcessor.processBitmap(decoded, tool)
                    decoded.recycle()
                }
                isProcessing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NovaSurface,
        title = {
            Text(tool.title, color = NovaTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tool.description, style = MaterialTheme.typography.bodyMedium, color = NovaTextSecondary)
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NovaGreen)
                    }
                } else if (processedBitmap != null) {
                    Image(
                        bitmap = processedBitmap!!.asImageBitmap(),
                        contentDescription = "Processed result",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A0B14))
                    )
                } else {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pick image to process", color = NovaPurpleLight)
                    }
                }
            }
        },
        confirmButton = {
            if (processedBitmap != null) {
                Button(
                    onClick = {
                        val bmp = processedBitmap ?: return@Button
                        scope.launch {
                            BitmapOverlayRenderer.saveFrameToGallery(context, bmp, asPng = true)
                            onSavedToGallery("Saved ${tool.title} output to Pictures/NovaEditor")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaGreen, contentColor = NovaBg)
                ) {
                    Text("Save PNG", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaPurple)
                ) {
                    Text("Select Image")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = NovaTextSecondary)
            }
        }
    )
}

private fun aiToolIcon(tool: AiToolKind): ImageVector = when (tool) {
    AiToolKind.REMOVE_BG -> Icons.Filled.ContentCut
    AiToolKind.UPSCALE -> Icons.Filled.Hd
    AiToolKind.COLORIZE -> Icons.Filled.Palette
    AiToolKind.SPLIT_LAYERS -> Icons.Filled.AutoAwesome
    AiToolKind.DEPTH_MAP -> Icons.Filled.Terrain
    AiToolKind.NORMAL_MAP -> Icons.Filled.Terrain
}

fun formatTimecode(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d:%02d", hrs, mins, secs)
}
