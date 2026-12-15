package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AxenDarkColorScheme = darkColorScheme(
    primary = AxenCyan,
    onPrimary = AxenOnCyan,
    primaryContainer = AxenCyanContainer,
    onPrimaryContainer = AxenCyan,
    secondary = AxenEmerald,
    onSecondary = AxenOnCyan,
    secondaryContainer = AxenEmeraldContainer,
    onSecondaryContainer = AxenEmerald,
    tertiary = AxenAmber,
    onTertiary = AxenOnCyan,
    background = AxenVoid,
    onBackground = AxenTitanium,
    surface = AxenSurface,
    onSurface = AxenTitanium,
    surfaceVariant = AxenSurfaceHigh,
    onSurfaceVariant = AxenSlate,
    surfaceContainerLowest = AxenVoid,
    surfaceContainerLow = AxenSurface,
    surfaceContainer = AxenSurfaceHigh,
    surfaceContainerHigh = AxenSurfaceHighest,
    surfaceContainerHighest = AxenSurfaceHighest,
    outline = AxenBorder,
    outlineVariant = AxenSurfaceHighest,
    error = AxenCoral,
    onError = AxenTitanium,
    errorContainer = AxenCoralContainer,
    onErrorContainer = AxenCoral
)

private val AxenLightColorScheme = lightColorScheme(
    primary = AxenLightPrimary,
    onPrimary = AxenLightOnPrimary,
    primaryContainer = AxenLightPrimaryContainer,
    onPrimaryContainer = AxenLightPrimary,
    secondary = AxenLightEmerald,
    onSecondary = AxenLightOnPrimary,
    secondaryContainer = AxenLightSurfaceVariant,
    onSecondaryContainer = AxenLightEmerald,
    tertiary = AxenAmber,
    onTertiary = AxenLightOnPrimary,
    background = AxenLightBg,
    onBackground = AxenLightText,
    surface = AxenLightSurface,
    onSurface = AxenLightText,
    surfaceVariant = AxenLightSurfaceVariant,
    onSurfaceVariant = AxenLightTextSecondary,
    surfaceContainerLowest = AxenLightSurface,
    surfaceContainerLow = AxenLightBg,
    surfaceContainer = AxenLightSurface,
    surfaceContainerHigh = AxenLightSurfaceVariant,
    surfaceContainerHighest = AxenLightBorder,
    outline = AxenLightBorder,
    outlineVariant = AxenLightSurfaceVariant,
    error = AxenLightError,
    onError = AxenLightOnPrimary
)

val AxenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AxenTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AxenDarkColorScheme else AxenLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AxenTypography,
        shapes = AxenShapes,
        content = content
    )
}
