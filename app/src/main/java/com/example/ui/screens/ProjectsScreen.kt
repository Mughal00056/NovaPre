package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.VideoProject
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaPurpleSoft
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import java.io.File

private enum class ProjectSortMode(val label: String) {
    DATE_MODIFIED("Date modified"),
    NAME("Name"),
    DURATION("Duration")
}

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    folders: List<String>,
    onCreateProjectClick: () -> Unit,
    onOpenProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onRenameProject: (VideoProject, String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onExportProjectJson: (VideoProject) -> String,
    onImportProjectJson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRooms by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf("All") }
    var sortMode by remember { mutableStateOf(ProjectSortMode.DATE_MODIFIED) }
    var sortExpanded by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(true) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<VideoProject?>(null) }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                onImportProjectJson(content)
            }
        }
    }

    val filteredProjects = remember(projects, selectedFolder, sortMode) {
        val list = if (selectedFolder == "All") projects else projects.filter { it.folderName == selectedFolder }
        when (sortMode) {
            ProjectSortMode.DATE_MODIFIED -> list.sortedByDescending { it.updatedAt }
            ProjectSortMode.NAME -> list.sortedBy { it.name.lowercase() }
            ProjectSortMode.DURATION -> list.sortedByDescending { it.totalDurationMs }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Header Row matching Screenshot 8
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your projects",
                    style = MaterialTheme.typography.displaySmall,
                    color = NovaTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Organize, edit and keep creating.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NovaTextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.testTag("import_project_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileOpen,
                        contentDescription = "Import project file",
                        tint = NovaTextSecondary
                    )
                }

                Button(
                    onClick = onCreateProjectClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NovaPurple),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("projects_new_project_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New project", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Projects | Rooms Segmented Toggle
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NovaSurface,
            border = BorderStroke(1.dp, NovaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf(false to "Projects", true to "Rooms").forEach { (isRoom, label) ->
                    val active = showRooms == isRoom
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) NovaPurple else Color.Transparent)
                            .clickable { showRooms = isRoom }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (active) Color.White else NovaTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showRooms) {
            // Collaboration Rooms View
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NovaPurpleSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = NovaPurpleLight, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Local Studio Mode", style = MaterialTheme.typography.titleLarge, color = NovaTextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Export any project as a .json package or switch to Projects to manage local compositions offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showRooms = false },
                            colors = ButtonDefaults.buttonColors(containerColor = NovaPurple)
                        ) {
                            Text("View Local Projects")
                        }
                    }
                }
            }
        } else {
            // Folder Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(folders) { folder ->
                    val selected = selectedFolder == folder
                    Surface(
                        onClick = { selectedFolder = folder },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) NovaPurple else NovaSurfaceCard,
                        border = BorderStroke(1.dp, if (selected) NovaPurple else NovaBorder)
                    ) {
                        Text(
                            text = folder,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else NovaTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                item {
                    Surface(
                        onClick = { showNewFolderDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        color = NovaSurfaceCard,
                        border = BorderStroke(1.dp, NovaBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Create folder", tint = NovaTextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sort + View Mode Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        onClick = { sortExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = NovaSurfaceCard,
                        border = BorderStroke(1.dp, NovaBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(sortMode.label, style = MaterialTheme.typography.labelLarge, color = NovaTextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                        containerColor = NovaSurfaceCard
                    ) {
                        ProjectSortMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.label, color = NovaTextPrimary) },
                                onClick = {
                                    sortMode = mode
                                    sortExpanded = false
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaBorder)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isGridView) NovaPurpleSoft else Color.Transparent)
                                .clickable { isGridView = true }
                                .padding(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.GridView,
                                contentDescription = "Grid view",
                                tint = if (isGridView) NovaPurpleLight else NovaTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (!isGridView) NovaPurpleSoft else Color.Transparent)
                                .clickable { isGridView = false }
                                .padding(8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.FormatListBulleted,
                                contentDescription = "List view",
                                tint = if (!isGridView) NovaPurpleLight else NovaTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredProjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.MovieCreation,
                            contentDescription = null,
                            tint = NovaPurpleLight,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No projects here yet", style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Tap + New project to create your first timeline",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isGridView) 2 else 1),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProjects, key = { it.id }) { proj ->
                        ProjectGridCard(
                            project = proj,
                            isListMode = !isGridView,
                            onClick = { onOpenProject(proj.id) },
                            onRename = { renameTarget = proj },
                            onDuplicate = { onDuplicateProject(proj) },
                            onShareJson = {
                                val jsonText = onExportProjectJson(proj)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${proj.name}.nova.json")
                                    putExtra(Intent.EXTRA_TEXT, jsonText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Nova Project"))
                            },
                            onDelete = { onDeleteProject(proj.id) }
                        )
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var folderInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = NovaSurface,
            title = { Text("Create folder", color = NovaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = folderInput,
                    onValueChange = { folderInput = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateFolder(folderInput)
                        showNewFolderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaPurple)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }

    renameTarget?.let { target ->
        var newName by remember(target) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = NovaSurface,
            title = { Text("Rename project", color = NovaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameProject(target, newName)
                        renameTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaPurple)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProjectGridCard(
    project: VideoProject,
    isListMode: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onShareJson: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isListMode) 140.dp else 112.dp)
                    .background(Color(project.config.backgroundOption.colorArgb))
            ) {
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
                                Brush.linearGradient(listOf(NovaSurfaceHighest, NovaPurpleSoft))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = project.config.aspectRatio.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = NovaTextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC0C0D18),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = formatTimecode(project.totalDurationMs),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = NovaTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${project.config.aspectRatio.label} • ${project.config.resolution.shortName} • ${project.config.fps}fps",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Project options", tint = NovaTextSecondary)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = NovaSurfaceHighest
                    ) {
                        DropdownMenuItem(
                            text = { Text("Open in Studio", color = NovaTextPrimary) },
                            onClick = { menuExpanded = false; onClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Rename", color = NovaTextPrimary) },
                            onClick = { menuExpanded = false; onRename() }
                        )
                        DropdownMenuItem(
                            text = { Text("Duplicate", color = NovaTextPrimary) },
                            onClick = { menuExpanded = false; onDuplicate() }
                        )
                        DropdownMenuItem(
                            text = { Text("Export project JSON", color = NovaTextPrimary) },
                            onClick = { menuExpanded = false; onShareJson() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = NovaRed) },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}
