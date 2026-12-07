package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NovaDarkColorScheme = darkColorScheme(
    primary = NovaPurple,
    onPrimary = NovaTextPrimary,
    primaryContainer = NovaPurpleSoft,
    onPrimaryContainer = NovaTextPrimary,
    secondary = NovaGreen,
    onSecondary = NovaBg,
    secondaryContainer = NovaGreenDark,
    onSecondaryContainer = NovaGreen,
    tertiary = NovaCyan,
    onTertiary = NovaBg,
    background = NovaBg,
    onBackground = NovaTextPrimary,
    surface = NovaSurface,
    onSurface = NovaTextPrimary,
    surfaceVariant = NovaSurfaceCard,
    onSurfaceVariant = NovaTextSecondary,
    surfaceContainerLowest = NovaBg,
    surfaceContainerLow = NovaBgElevated,
    surfaceContainer = NovaSurface,
    surfaceContainerHigh = NovaSurfaceCard,
    surfaceContainerHighest = NovaSurfaceHighest,
    outline = NovaBorder,
    outlineVariant = NovaDivider,
    error = NovaRed,
    onError = NovaTextPrimary
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NovaEditorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NovaDarkColorScheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content
    )
}
