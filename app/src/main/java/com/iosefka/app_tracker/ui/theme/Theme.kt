package com.iosefka.app_tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The Persona-5 art direction is a single, deliberate high-contrast dark look — it does not
// flip with the system light/dark setting. Green stays the dominant color throughout.
private val P5Scheme = darkColorScheme(
    primary = P5.Acid,
    onPrimary = P5.Ink,
    primaryContainer = P5.AcidDim,
    onPrimaryContainer = P5.Bone,
    secondary = P5.Lime,
    onSecondary = P5.Ink,
    secondaryContainer = Color(0xFF244A00),
    onSecondaryContainer = Color(0xFFE6FFC2),
    tertiary = P5.Teal,
    onTertiary = P5.Ink,
    tertiaryContainer = Color(0xFF00382E),
    onTertiaryContainer = Color(0xFFB6FFEC),
    background = P5.Ink,
    onBackground = P5.Bone,
    surface = P5.Ink,
    onSurface = P5.Bone,
    surfaceVariant = P5.Ink3,
    onSurfaceVariant = Color(0xFFAFC7B6),
    surfaceContainer = P5.Ink2,
    surfaceContainerHigh = P5.Ink3,
    outline = P5.Acid,
    outlineVariant = Color(0xFF2C4A38),
    error = P5.Danger,
    onError = Color.White,
    errorContainer = Color(0xFF3A0A08),
    onErrorContainer = Color(0xFFFFD5D1),
)

@Composable
fun AppTrackerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = P5Scheme,
        typography = AppTypography,
        shapes = AngularShapes,
        content = content,
    )
}
