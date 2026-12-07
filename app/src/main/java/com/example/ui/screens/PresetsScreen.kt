package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PresetItem
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBlue
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaOrange
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaPurpleSoft
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

@Composable
fun PresetsScreen(
    presets: List<PresetItem>,
    onApplyPreset: (PresetItem) -> Unit,
    onToggleSavePreset: (PresetItem) -> Unit,
    onSaveTemplateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredPresets = remember(presets, searchQuery, selectedCategory) {
        presets.filter { preset ->
            val matchesCategory = when (selectedCategory) {
                "All", "Community" -> true
                "Saved" -> preset.isSaved
                else -> preset.category == selectedCategory
            }
            val matchesQuery = searchQuery.isBlank() ||
                preset.name.contains(searchQuery, ignoreCase = true) ||
                preset.description.contains(searchQuery, ignoreCase = true) ||
                preset.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val todaysPick = remember(presets) {
        presets.firstOrNull { it.name == "Dark CC" } ?: presets.firstOrNull()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row matching Screenshot 9
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Presets",
                        style = MaterialTheme.typography.displaySmall,
                        color = NovaTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${presets.size} presets, really running. Tap to see.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NovaTextSecondary
                    )
                }

                Surface(
                    onClick = onSaveTemplateClick,
                    shape = CircleShape,
                    color = NovaPurple,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = "Save custom preset",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        "Search by name or effect (glow, blur, zoom...)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = NovaTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = NovaTextSecondary)
                },
                shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NovaSurface,
                    unfocusedContainerColor = NovaSurface,
                    focusedBorderColor = NovaPurple,
                    unfocusedBorderColor = NovaBorder,
                    focusedTextColor = NovaTextPrimary,
                    unfocusedTextColor = NovaTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("presets_search_input")
            )
        }

        // 3x2 Category Grid matching Screenshot 9
        item {
            val shakesCount = presets.count { it.category == "Shakes" }
            val transCount = presets.count { it.category == "Transitions" }
            val fxCount = presets.count { it.category == "Effects" }
            val ccCount = presets.count { it.category == "CCs" }
            val savedCount = presets.count { it.isSaved }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PresetCategoryCard(
                        title = "Shakes",
                        countText = "$shakesCount",
                        icon = Icons.Filled.GraphicEq,
                        gradient = listOf(Color(0xFF1F74DB), Color(0xFF163D73)),
                        selected = selectedCategory == "Shakes",
                        onClick = { selectedCategory = if (selectedCategory == "Shakes") "All" else "Shakes" },
                        modifier = Modifier.weight(1f)
                    )
                    PresetCategoryCard(
                        title = "Transitions",
                        countText = "$transCount",
                        icon = Icons.Filled.SwapHoriz,
                        gradient = listOf(Color(0xFFD9641B), Color(0xFF5D2A0D)),
                        selected = selectedCategory == "Transitions",
                        onClick = { selectedCategory = if (selectedCategory == "Transitions") "All" else "Transitions" },
                        modifier = Modifier.weight(1f)
                    )
                    PresetCategoryCard(
                        title = "Effects",
                        countText = "$fxCount",
                        icon = Icons.Filled.AutoAwesome,
                        gradient = listOf(Color(0xFF1C2747), Color(0xFF15192E)),
                        selected = selectedCategory == "Effects",
                        onClick = { selectedCategory = if (selectedCategory == "Effects") "All" else "Effects" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PresetCategoryCard(
                        title = "CCs",
                        countText = "$ccCount",
                        icon = Icons.Filled.Palette,
                        gradient = listOf(Color(0xFF9E52FF), Color(0xFF5D26B5)),
                        selected = selectedCategory == "CCs",
                        onClick = { selectedCategory = if (selectedCategory == "CCs") "All" else "CCs" },
                        modifier = Modifier.weight(1f)
                    )
                    PresetCategoryCard(
                        title = "Saved",
                        countText = if (savedCount > 0) "$savedCount" else "",
                        icon = Icons.Filled.Bookmark,
                        iconTint = NovaAmber,
                        gradient = listOf(NovaSurfaceCard, NovaSurface),
                        selected = selectedCategory == "Saved",
                        onClick = { selectedCategory = if (selectedCategory == "Saved") "All" else "Saved" },
                        modifier = Modifier.weight(1f)
                    )
                    PresetCategoryCard(
                        title = "Community",
                        countText = "${presets.size}",
                        icon = Icons.Filled.Groups,
                        iconTint = NovaPurpleLight,
                        gradient = listOf(NovaSurfaceCard, NovaSurface),
                        selected = selectedCategory == "Community",
                        onClick = { selectedCategory = if (selectedCategory == "Community") "All" else "Community" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Today's Pick Featured Card matching Screenshot 9
        if (todaysPick != null && selectedCategory == "All" && searchQuery.isBlank()) {
            item {
                val pulseTransition = rememberInfiniteTransition(label = "pick_pulse")
                val pulseScale by pulseTransition.animateFloat(
                    initialValue = 0.94f,
                    targetValue = 1.06f,
                    animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
                    label = "scale"
                )
                Surface(
                    onClick = { onApplyPreset(todaysPick) },
                    shape = RoundedCornerShape(22.dp),
                    color = NovaSurfaceCard,
                    border = BorderStroke(1.dp, NovaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(174.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(listOf(NovaPurpleLight, NovaPurple))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .scale(pulseScale)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "TODAY'S PICK",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NovaPurpleLight,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = todaysPick.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NovaTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${todaysPick.category} • ${todaysPick.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NovaTextSecondary
                                )
                            }

                            Button(
                                onClick = { onApplyPreset(todaysPick) },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = NovaBg
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("See it run", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Filtered Presets List
        item {
            Text(
                text = if (selectedCategory == "All") "All Presets (${filteredPresets.size})" else "$selectedCategory (${filteredPresets.size})",
                style = MaterialTheme.typography.titleMedium,
                color = NovaTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        items(filteredPresets, key = { it.id }) { preset ->
            PresetListRow(
                preset = preset,
                onApply = { onApplyPreset(preset) },
                onToggleSave = { onToggleSavePreset(preset) }
            )
        }
    }
}

@Composable
private fun PresetCategoryCard(
    title: String,
    countText: String,
    icon: ImageVector,
    gradient: List<Color>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (selected) NovaGreen else NovaBorder),
        modifier = modifier.height(92.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(50.dp)
                    .alpha(0.14f)
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                    if (countText.isNotEmpty()) {
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PresetListRow(
    preset: PresetItem,
    onApply: () -> Unit,
    onToggleSave: () -> Unit
) {
    Surface(
        onClick = onApply,
        shape = RoundedCornerShape(16.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when (preset.category) {
                            "Shakes" -> Brush.linearGradient(listOf(NovaBlue, NovaPurple))
                            "Transitions" -> Brush.linearGradient(listOf(NovaOrange, Color(0xFF9C27B0)))
                            "CCs" -> Brush.linearGradient(listOf(NovaPurple, Color(0xFFE040FB)))
                            else -> Brush.linearGradient(listOf(NovaGreen, NovaBlue))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (preset.category) {
                        "Shakes" -> Icons.Filled.GraphicEq
                        "Transitions" -> Icons.Filled.SwapHoriz
                        "CCs" -> Icons.Filled.Palette
                        else -> Icons.Filled.AutoAwesome
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(preset.name, style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary, fontWeight = FontWeight.Bold)
                Text(
                    "${preset.category} • ${preset.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovaTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (preset.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Save preset",
                    tint = if (preset.isSaved) NovaAmber else NovaTextSecondary
                )
            }
            Surface(
                onClick = onApply,
                shape = RoundedCornerShape(10.dp),
                color = NovaPurpleSoft
            ) {
                Text(
                    "Apply",
                    style = MaterialTheme.typography.labelMedium,
                    color = NovaPurpleLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}
