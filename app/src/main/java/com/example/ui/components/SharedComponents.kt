package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AspectRatioOption
import com.example.domain.model.BackgroundOption
import com.example.domain.model.MainNavTab
import com.example.domain.model.ProjectConfig
import com.example.domain.model.ResolutionOption
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBgElevated
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaDivider
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaGreenDark
import com.example.ui.theme.NovaOrange
import com.example.ui.theme.NovaPinkAccent
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextMuted
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary
import kotlin.math.roundToInt

@Composable
fun NovaTopBar(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(NovaBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.nova_app_icon),
                contentDescription = "Nova Editor logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
            Text(
                text = "Nova Editor",
                style = MaterialTheme.typography.titleLarge,
                color = NovaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            onClick = onProfileClick,
            shape = CircleShape,
            color = NovaSurfaceHighest,
            modifier = Modifier
                .size(40.dp)
                .testTag("top_profile_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = NovaTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun NovaBottomBar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(NovaBgElevated)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(color = NovaDivider, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavTabItem(
                label = "Home",
                selected = currentTab == MainNavTab.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home",
                onClick = { onSelectTab(MainNavTab.HOME) }
            )
            NavTabItem(
                label = "Projects",
                selected = currentTab == MainNavTab.PROJECTS,
                selectedIcon = Icons.Rounded.Folder,
                unselectedIcon = Icons.Outlined.Folder,
                testTag = "nav_projects",
                onClick = { onSelectTab(MainNavTab.PROJECTS) }
            )

            Spacer(modifier = Modifier.width(64.dp))

            NavTabItem(
                label = "Presets",
                selected = currentTab == MainNavTab.PRESETS,
                selectedIcon = Icons.Rounded.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                testTag = "nav_presets",
                onClick = { onSelectTab(MainNavTab.PRESETS) }
            )
            NavTabItem(
                label = "Profile",
                selected = currentTab == MainNavTab.PROFILE,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
                onClick = { onSelectTab(MainNavTab.PROFILE) }
            )
        }

        // Overlapping central violet + FAB matching screenshots
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(56.dp)
                .shadow(14.dp, CircleShape, ambientColor = NovaPurple, spotColor = NovaPurple)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(NovaPurpleLight, NovaPurple))
                )
                .clickable(onClick = onCreateClick)
                .testTag("fab_new_project"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "New project",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val tint = if (selected) NovaPurpleLight else NovaTextSecondary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectSheet(
    defaultProjectNumber: Int,
    initialConfig: ProjectConfig = ProjectConfig(),
    onDismiss: () -> Unit,
    onCreateProject: (name: String, config: ProjectConfig) -> Unit,
    onProClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isElementTab by remember { mutableStateOf(initialConfig.isElementProject) }
    var projectName by remember { mutableStateOf("New project $defaultProjectNumber") }
    var selectedAspect by remember { mutableStateOf(initialConfig.aspectRatio) }
    var selectedResolution by remember { mutableStateOf(initialConfig.resolution) }
    var fps by remember { mutableFloatStateOf(initialConfig.fps.toFloat()) }
    var selectedBg by remember { mutableStateOf(initialConfig.backgroundOption) }
    var showCustomSize by remember { mutableStateOf(selectedAspect == AspectRatioOption.CUSTOM) }
    var customWidthText by remember { mutableStateOf(initialConfig.customWidth.toString()) }
    var customHeightText by remember { mutableStateOf(initialConfig.customHeight.toString()) }

    var resExpanded by remember { mutableStateOf(false) }
    var fpsExpanded by remember { mutableStateOf(false) }
    var bgExpanded by remember { mutableStateOf(false) }

    val currentConfig = ProjectConfig(
        aspectRatio = selectedAspect,
        resolution = selectedResolution,
        customWidth = customWidthText.toIntOrNull() ?: 1080,
        customHeight = customHeightText.toIntOrNull() ?: 1920,
        fps = fps.roundToInt().coerceIn(1, 120),
        backgroundOption = selectedBg,
        isElementProject = isElementTab
    )
    val (outW, outH) = currentConfig.outputDimensions()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NovaBgElevated,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(NovaTextMuted.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Top PROJECT | ELEMENT tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NovaSurface)
                    .padding(4.dp)
            ) {
                listOf(false to "PROJECT", true to "ELEMENT").forEach { (isElem, title) ->
                    val active = isElementTab == isElem
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) NovaSurfaceCard else Color.Transparent)
                            .clickable { isElementTab = isElem }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) NovaGreen else NovaTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Project Name Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    singleLine = true,
                    placeholder = { Text("Project name") },
                    trailingIcon = {
                        if (projectName.isNotEmpty()) {
                            IconButton(onClick = { projectName = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear name",
                                    tint = NovaTextSecondary
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovaGreen,
                        unfocusedBorderColor = NovaBorder,
                        focusedTextColor = NovaTextPrimary,
                        unfocusedTextColor = NovaTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_name_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Your most used",
                style = MaterialTheme.typography.bodySmall,
                color = NovaTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                onClick = {
                    selectedAspect = AspectRatioOption.RATIO_9_16
                    selectedResolution = ResolutionOption.RES_1080P
                    fps = 30f
                    showCustomSize = false
                },
                shape = RoundedCornerShape(12.dp),
                color = NovaGreenDark,
                border = BorderStroke(1.dp, NovaGreen.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "1080 × 1920 • 30 fps",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = NovaGreen,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5 Aspect Ratio Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AspectRatioOption.RATIO_16_9,
                    AspectRatioOption.RATIO_9_16,
                    AspectRatioOption.RATIO_4_5,
                    AspectRatioOption.RATIO_1_1,
                    AspectRatioOption.RATIO_21_9
                ).forEach { ratio ->
                    val selected = selectedAspect == ratio
                    Surface(
                        onClick = {
                            selectedAspect = ratio
                            showCustomSize = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) NovaGreen else NovaSurface,
                        border = BorderStroke(1.dp, if (selected) NovaGreen else NovaBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            val boxW = when (ratio) {
                                AspectRatioOption.RATIO_16_9 -> 22.dp
                                AspectRatioOption.RATIO_9_16 -> 13.dp
                                AspectRatioOption.RATIO_4_5 -> 16.dp
                                AspectRatioOption.RATIO_1_1 -> 18.dp
                                AspectRatioOption.RATIO_21_9 -> 24.dp
                                else -> 16.dp
                            }
                            val boxH = when (ratio) {
                                AspectRatioOption.RATIO_16_9 -> 13.dp
                                AspectRatioOption.RATIO_9_16 -> 22.dp
                                AspectRatioOption.RATIO_4_5 -> 20.dp
                                AspectRatioOption.RATIO_1_1 -> 18.dp
                                AspectRatioOption.RATIO_21_9 -> 11.dp
                                else -> 16.dp
                            }
                            Box(
                                modifier = Modifier
                                    .width(boxW)
                                    .height(boxH)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (selected) Color(0xFF0A4728) else NovaTextMuted)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ratio.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NovaBg else NovaTextPrimary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Custom size button
            Surface(
                onClick = {
                    showCustomSize = !showCustomSize
                    if (showCustomSize) selectedAspect = AspectRatioOption.CUSTOM
                },
                shape = RoundedCornerShape(14.dp),
                color = NovaSurface,
                border = BorderStroke(1.dp, if (showCustomSize) NovaGreen else NovaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = if (showCustomSize) NovaGreen else NovaTextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Custom size",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (showCustomSize) NovaGreen else NovaTextPrimary
                    )
                }
            }

            if (showCustomSize) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customWidthText,
                        onValueChange = { customWidthText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Width") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customHeightText,
                        onValueChange = { customHeightText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Height") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Resolution Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Resolution", style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                    Text(
                        "Composition size\n$outW × $outH",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = NovaTextSecondary
                    )
                }
                Box {
                    Surface(
                        onClick = { resExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = NovaSurfaceCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedResolution.label, color = NovaTextPrimary, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary)
                        }
                    }
                    DropdownMenu(
                        expanded = resExpanded,
                        onDismissRequest = { resExpanded = false },
                        containerColor = NovaSurfaceCard
                    ) {
                        ResolutionOption.entries.forEach { res ->
                            DropdownMenuItem(
                                text = { Text(res.label, color = NovaTextPrimary) },
                                onClick = {
                                    selectedResolution = res
                                    resExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Frames per second Row + Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Frames per second", style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                Box {
                    Surface(
                        onClick = { fpsExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = NovaSurfaceCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${fps.roundToInt()} fps", color = NovaTextPrimary, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary)
                        }
                    }
                    DropdownMenu(
                        expanded = fpsExpanded,
                        onDismissRequest = { fpsExpanded = false },
                        containerColor = NovaSurfaceCard
                    ) {
                        listOf(24, 30, 60, 120).forEach { presetFps ->
                            DropdownMenuItem(
                                text = { Text("$presetFps fps", color = NovaTextPrimary) },
                                onClick = {
                                    fps = presetFps.toFloat()
                                    fpsExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { fps = (fps - 1f).coerceAtLeast(1f) },
                    shape = CircleShape,
                    color = NovaSurfaceCard,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease FPS", tint = NovaTextPrimary, modifier = Modifier.size(16.dp))
                    }
                }
                Slider(
                    value = fps,
                    onValueChange = { fps = it },
                    valueRange = 1f..120f,
                    colors = SliderDefaults.colors(
                        thumbColor = NovaGreen,
                        activeTrackColor = NovaGreen,
                        inactiveTrackColor = NovaSurfaceHighest
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Surface(
                    onClick = { fps = (fps + 1f).coerceAtMost(120f) },
                    shape = CircleShape,
                    color = NovaSurfaceCard,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase FPS", tint = NovaTextPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 fps", style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
                Text("120 fps", style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Background Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Background", style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
                Box {
                    Surface(
                        onClick = { bgExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = NovaSurfaceCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(selectedBg.colorArgb))
                                    .border(1.dp, NovaBorder, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(selectedBg.label, color = NovaTextPrimary, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = NovaTextSecondary)
                        }
                    }
                    DropdownMenu(
                        expanded = bgExpanded,
                        onDismissRequest = { bgExpanded = false },
                        containerColor = NovaSurfaceCard
                    ) {
                        BackgroundOption.entries.forEach { bg ->
                            DropdownMenuItem(
                                text = { Text(bg.label, color = NovaTextPrimary) },
                                onClick = {
                                    selectedBg = bg
                                    bgExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live Collaboration PRO Card
            Surface(
                onClick = onProClick,
                shape = RoundedCornerShape(18.dp),
                color = NovaSurface,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(NovaPurple, NovaPinkAccent, NovaOrange))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NovaOrange, NovaPinkAccent, NovaPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Live collaboration",
                                style = MaterialTheme.typography.titleSmall,
                                color = NovaTextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Brush.horizontalGradient(listOf(NovaPurple, NovaOrange)))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("PRO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            "Creating the room is a local PRO preview. Invited peers join cleanly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = NovaOrange, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { onCreateProject(projectName, currentConfig) },
                    modifier = Modifier.testTag("create_project_confirm_button")
                ) {
                    Text(
                        text = "CREATE PROJECT",
                        style = MaterialTheme.typography.labelLarge,
                        color = NovaGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
