package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.domain.model.PreviewQuality
import com.example.engine.MediaMetadataHelper
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NovaBg
import com.example.ui.theme.NovaBorder
import com.example.ui.theme.NovaDivider
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaPurple
import com.example.ui.theme.NovaPurpleLight
import com.example.ui.theme.NovaPurpleSoft
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSurface
import com.example.ui.theme.NovaSurfaceCard
import com.example.ui.theme.NovaSurfaceHighest
import com.example.ui.theme.NovaTextPrimary
import com.example.ui.theme.NovaTextSecondary

private enum class ProfileDialogType {
    ACCOUNT, PREFERENCES, APPEARANCE, PERFORMANCE, STORAGE, EXTENSIONS, LIBRARY, HELP, ABOUT
}

@Composable
fun ProfileScreen(
    projectCount: Int,
    prefs: UserPreferences,
    onSetPreviewQuality: (PreviewQuality) -> Unit,
    onSetHardwareAcceleration: (Boolean) -> Unit,
    onSetWaveforms: (Boolean) -> Unit,
    onSetAutoSave: (Boolean) -> Unit,
    onSetSnapToGrid: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeDialog by remember { mutableStateOf<ProfileDialogType?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NovaBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Local Mode Profile Card matching Screenshot 6
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NovaSurfaceCard,
                border = BorderStroke(1.dp, NovaPurple.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF281759), NovaSurfaceCard)
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF393D5E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Local mode",
                            style = MaterialTheme.typography.titleLarge,
                            color = NovaTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Offline editing & Media3 engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            onClick = { activeDialog = ProfileDialogType.ACCOUNT },
                            shape = RoundedCornerShape(14.dp),
                            color = NovaPurpleSoft
                        ) {
                            Text(
                                text = "Go PRO",
                                style = MaterialTheme.typography.labelMedium,
                                color = NovaPurpleLight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = { activeDialog = ProfileDialogType.ACCOUNT },
                        shape = RoundedCornerShape(20.dp),
                        color = NovaSurfaceHighest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = NovaTextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Profile", style = MaterialTheme.typography.labelLarge, color = NovaTextPrimary)
                        }
                    }
                }
            }
        }

        // 3-Column Stats Cards matching Screenshot 6
        item {
            val minutes = (prefs.totalEditingSeconds / 60L).coerceAtLeast(1L)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Filled.Movie,
                    value = "$projectCount",
                    label = "Projects",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.AccessTime,
                    value = "$minutes min",
                    label = "Editing",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.Storefront,
                    value = "—",
                    label = "Credits",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Grouped Settings Card matching Screenshots 5 & 6
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NovaSurfaceCard,
                border = BorderStroke(1.dp, NovaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsMenuRow(
                        icon = Icons.Filled.Person,
                        title = "Account",
                        subtitle = "Unavailable in local mode",
                        onClick = { activeDialog = ProfileDialogType.ACCOUNT }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Settings,
                        title = "Preferences",
                        subtitle = "Auto-save, snap to grid, timeline behavior",
                        onClick = { activeDialog = ProfileDialogType.PREFERENCES }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Palette,
                        title = "Appearance",
                        subtitle = "Studio dark theme, colors, canvas grid",
                        onClick = { activeDialog = ProfileDialogType.APPEARANCE }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Speed,
                        title = "Performance",
                        subtitle = "4GB RAM optimization • Proxy ${prefs.previewQuality.label}",
                        onClick = { activeDialog = ProfileDialogType.PERFORMANCE }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Filled.ViewList,
                        title = "Storage",
                        subtitle = "Video cache, thumbnails and exported frames",
                        onClick = { activeDialog = ProfileDialogType.STORAGE }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Extension,
                        title = "Extensions",
                        subtitle = "Built-in Media3 shader filters & LUTs",
                        onClick = { activeDialog = ProfileDialogType.EXTENSIONS }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Style,
                        title = "NovaVision Library",
                        subtitle = "Shapes, stickers, SFX and audio tools",
                        onClick = { activeDialog = ProfileDialogType.LIBRARY }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Help & support",
                        subtitle = "Quick editing guide, FAQ and tips",
                        onClick = { activeDialog = ProfileDialogType.HELP }
                    )
                    HorizontalDivider(color = NovaDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        icon = Icons.Filled.Info,
                        title = "About the app",
                        subtitle = "Version 0.1125.0 • device and codecs",
                        onClick = { activeDialog = ProfileDialogType.ABOUT }
                    )
                }
            }
        }

        // Community Discord Banner & Social Buttons matching Screenshot 14
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            onShowMessage("NovaVision Community • Local Edition")
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_discord_banner),
                        contentDescription = "Join our Discord NovaVision banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55060814))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "JOIN OUR",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "COMMUNITY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF90D5FF),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xCCFFFFFF)
                        ) {
                            Text(
                                text = "✦ NOVAVISION ✦",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NovaBg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SocialCircleButton(
                        icon = Icons.Filled.Forum,
                        bgColor = Color(0xFF1F2752),
                        tint = Color(0xFF7289DA),
                        label = "Discord",
                        onClick = { onShowMessage("Community hub open in Local Mode") }
                    )
                    SocialCircleButton(
                        icon = Icons.Filled.CameraAlt,
                        bgColor = Color(0xFF341838),
                        tint = Color(0xFFE1306C),
                        label = "Instagram",
                        onClick = { onShowMessage("Tag @NovaEditor on your exports") }
                    )
                    SocialCircleButton(
                        icon = Icons.Filled.PlayArrow,
                        bgColor = Color(0xFF3A1219),
                        tint = NovaRed,
                        label = "YouTube",
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com/media/media3"))
                            runCatching { context.startActivity(intent) }
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Nova Editor v0.1125.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovaTextSecondary
                    )
                }
            }
        }
    }

    activeDialog?.let { dialog ->
        ProfileSettingsDialog(
            type = dialog,
            prefs = prefs,
            onDismiss = { activeDialog = null },
            onSetPreviewQuality = onSetPreviewQuality,
            onSetHardwareAcceleration = onSetHardwareAcceleration,
            onSetWaveforms = onSetWaveforms,
            onSetAutoSave = onSetAutoSave,
            onSetSnapToGrid = onSetSnapToGrid,
            onClearCache = {
                onClearCache()
                activeDialog = null
            }
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NovaSurfaceCard,
        border = BorderStroke(1.dp, NovaBorder),
        modifier = modifier.height(114.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = NovaTextSecondary, modifier = Modifier.size(18.dp))
            Column {
                Text(value, style = MaterialTheme.typography.headlineSmall, color = NovaTextPrimary, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.bodySmall, color = NovaTextSecondary)
            }
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = NovaTextPrimary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = NovaTextPrimary)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NovaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = NovaTextSecondary)
    }
}

@Composable
private fun SocialCircleButton(
    icon: ImageVector,
    bgColor: Color,
    tint: Color,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ProfileSettingsDialog(
    type: ProfileDialogType,
    prefs: UserPreferences,
    onDismiss: () -> Unit,
    onSetPreviewQuality: (PreviewQuality) -> Unit,
    onSetHardwareAcceleration: (Boolean) -> Unit,
    onSetWaveforms: (Boolean) -> Unit,
    onSetAutoSave: (Boolean) -> Unit,
    onSetSnapToGrid: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current
    val cacheSizeText = remember(type) {
        MediaMetadataHelper.formatBytes(MediaMetadataHelper.calculateCacheSizeBytes(context))
    }
    val codecs = remember(type) {
        if (type == ProfileDialogType.ABOUT) MediaMetadataHelper.getDeviceCodecsInfo() else emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NovaSurface,
        title = {
            Text(
                text = when (type) {
                    ProfileDialogType.ACCOUNT -> "Local Mode Account"
                    ProfileDialogType.PREFERENCES -> "Preferences"
                    ProfileDialogType.APPEARANCE -> "Appearance"
                    ProfileDialogType.PERFORMANCE -> "Performance (4GB RAM)"
                    ProfileDialogType.STORAGE -> "Storage & Cache"
                    ProfileDialogType.EXTENSIONS -> "Extensions & Shaders"
                    ProfileDialogType.LIBRARY -> "NovaVision Library"
                    ProfileDialogType.HELP -> "Help & Support"
                    ProfileDialogType.ABOUT -> "Device & MediaCodecs"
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
                when (type) {
                    ProfileDialogType.ACCOUNT -> {
                        Text(
                            "Nova Editor is running in Local Mode. All projects, timeline edits, voiceovers, and MP4 exports stay private on your device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                    }
                    ProfileDialogType.PREFERENCES -> {
                        SettingSwitchRow("Auto-save timeline edits", prefs.autoSaveEnabled, onSetAutoSave)
                        SettingSwitchRow("Snap clips to playhead", prefs.snapToGrid, onSetSnapToGrid)
                    }
                    ProfileDialogType.APPEARANCE -> {
                        Text(
                            "Active Studio Palette: Nova Obsidian (#0B0C18) with Electric Violet & Neon Mint accents.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                    }
                    ProfileDialogType.PERFORMANCE -> {
                        Text("Preview Proxy Resolution", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PreviewQuality.entries.forEach { q ->
                                val active = prefs.previewQuality == q
                                Surface(
                                    onClick = { onSetPreviewQuality(q) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) NovaGreen else NovaSurfaceCard
                                ) {
                                    Text(
                                        q.label,
                                        color = if (active) NovaBg else NovaTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        SettingSwitchRow("Hardware MediaCodec Acceleration", prefs.hardwareAcceleration, onSetHardwareAcceleration)
                        SettingSwitchRow("Render Timeline Waveforms", prefs.showTimelineWaveforms, onSetWaveforms)
                    }
                    ProfileDialogType.STORAGE -> {
                        Text("Current cache usage: $cacheSizeText", style = MaterialTheme.typography.titleSmall, color = NovaTextPrimary)
                        Text(
                            "Includes low-res timeline thumbnails and temporary export buffers. Clearing cache will not delete saved projects or Gallery exports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaTextSecondary
                        )
                        Button(
                            onClick = onClearCache,
                            colors = ButtonDefaults.buttonColors(containerColor = NovaRed)
                        ) {
                            Text("Clear Cache")
                        }
                    }
                    ProfileDialogType.EXTENSIONS -> {
                        Text(
                            "Installed Built-in Modules:\n• Media3 Transformer 1.11.1\n• OpenGL Effect & Overlay Pipeline\n• PCM Wav SFX Synthesizer\n• On-Device AI Bitmap Filters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                    }
                    ProfileDialogType.LIBRARY -> {
                        Text(
                            "Open any project in the Studio Editor and tap + Add to access built-in Vector Shapes, Stickers, Text Styles, Brush Drawing, and Sound Effects.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                    }
                    ProfileDialogType.HELP -> {
                        Text(
                            "Quick Tips:\n1. Tap + Add in the editor to import video, photos, music, SFX, or record voiceover.\n2. Tap a timeline clip to trim, split, crop, rotate, adjust speed, or apply filters.\n3. Tap the top-right ⋮ menu to export MP4 at 480p–4K and 24–60fps.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextSecondary
                        )
                    }
                    ProfileDialogType.ABOUT -> {
                        Text(
                            "Nova Editor v0.1125.0\nDevice: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NovaTextPrimary
                        )
                        Text("Available MediaCodecs (${codecs.size}):", style = MaterialTheme.typography.titleSmall, color = NovaPurpleLight)
                        codecs.forEach { codec ->
                            Text(
                                "${if (codec.isEncoder) "ENC" else "DEC"} • ${codec.name} (${codec.mimeTypes})",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = NovaTextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = NovaGreen, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = NovaTextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NovaBg, checkedTrackColor = NovaGreen)
        )
    }
}
