package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.MainNavTab
import com.example.ui.components.CreateProjectSheet
import com.example.ui.components.NovaBottomBar
import com.example.ui.components.NovaTopBar
import com.example.ui.editor.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaEditorTheme
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.viewmodel.NovaViewModel
import kotlinx.serialization.Serializable

@Serializable
object RouteMain

@Serializable
data class RouteEditor(val projectId: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            NovaEditorTheme {
                NovaEditorApp()
            }
        }
    }
}

@Composable
fun NovaEditorApp(
    viewModel: NovaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(MainNavTab.HOME) }
    var showCreateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeStatusMessage()
    }

    Scaffold(
        containerColor = NovaBg,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = NovaSurfaceHighest,
                    contentColor = NovaTextPrimary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = RouteMain,
            modifier = Modifier.fillMaxSize()
        ) {
            composable<RouteMain> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        NovaTopBar(
                            onProfileClick = { currentTab = MainNavTab.PROFILE }
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                MainNavTab.HOME -> HomeScreen(
                                    projects = projects,
                                    onNewCompositionClick = { showCreateSheet = true },
                                    onOpenProjectsTab = { currentTab = MainNavTab.PROJECTS },
                                    onOpenProject = { id ->
                                        viewModel.openProject(id)
                                        navController.navigate(RouteEditor(id))
                                    },
                                    onImageProcessedToGallery = { msg -> viewModel.showMessage(msg) }
                                )

                                MainNavTab.PROJECTS -> ProjectsScreen(
                                    projects = projects,
                                    folders = folders,
                                    onCreateProjectClick = { showCreateSheet = true },
                                    onOpenProject = { id ->
                                        viewModel.openProject(id)
                                        navController.navigate(RouteEditor(id))
                                    },
                                    onDeleteProject = { id -> viewModel.deleteProject(id) },
                                    onDuplicateProject = { proj -> viewModel.duplicateProject(proj) },
                                    onRenameProject = { proj, name -> viewModel.renameProject(proj, name) },
                                    onCreateFolder = { name -> viewModel.createFolder(name) },
                                    onExportProjectJson = { proj -> viewModel.exportProjectJson(proj) },
                                    onImportProjectJson = { raw ->
                                        viewModel.importProjectJson(raw) { newId ->
                                            viewModel.openProject(newId)
                                            navController.navigate(RouteEditor(newId))
                                        }
                                    }
                                )

                                MainNavTab.PRESETS -> PresetsScreen(
                                    presets = presets,
                                    onApplyPreset = { preset ->
                                        viewModel.applyPresetToActiveOrNew(preset) { projId ->
                                            navController.navigate(RouteEditor(projId))
                                        }
                                    },
                                    onToggleSavePreset = { preset -> viewModel.toggleSavePreset(preset) },
                                    onSaveTemplateClick = {
                                        viewModel.showMessage("Open a project and select a layer to save custom templates")
                                    }
                                )

                                MainNavTab.PROFILE -> ProfileScreen(
                                    projectCount = projects.size,
                                    prefs = userPrefs,
                                    onSetPreviewQuality = { viewModel.setPreviewQuality(it) },
                                    onSetHardwareAcceleration = { viewModel.setHardwareAcceleration(it) },
                                    onSetWaveforms = { viewModel.setWaveformsEnabled(it) },
                                    onSetAutoSave = { viewModel.setAutoSave(it) },
                                    onSetSnapToGrid = { viewModel.setSnapToGrid(it) },
                                    onClearCache = { viewModel.clearCache() },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )
                            }
                        }
                    }

                    NovaBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                        onCreateClick = { showCreateSheet = true },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                }
            }

            composable<RouteEditor> {
                EditorScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToPresets = {
                        viewModel.closeActiveProject()
                        currentTab = MainNavTab.PRESETS
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    if (showCreateSheet) {
        CreateProjectSheet(
            defaultProjectNumber = projects.size + 1,
            onDismiss = { showCreateSheet = false },
            onCreateProject = { name, config ->
                showCreateSheet = false
                viewModel.createProject(name, config) { newId ->
                    navController.navigate(RouteEditor(newId))
                }
            },
            onProClick = {
                viewModel.showMessage("Live collaboration is part of Cloud PRO (Local Mode active)")
            }
        )
    }
}
