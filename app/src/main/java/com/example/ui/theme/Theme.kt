package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AxenDarkColorScheme = darkColorScheme(
    primary = AxenVolt,
    onPrimary = AxenOnVolt,
    primaryContainer = AxenVoltContainerDark,
    onPrimaryContainer = AxenVolt,
    secondary = AxenCoralProgress,
    onSecondary = AxenInkWhite,
    secondaryContainer = AxenCoralSoft,
    onSecondaryContainer = AxenCoralProgress,
    tertiary = AxenEmerald,
    onTertiary = AxenOnVolt,
    tertiaryContainer = AxenEmeraldContainer,
    onTertiaryContainer = AxenEmerald,
    background = AxenObsidian,
    onBackground = AxenInkWhite,
    surface = AxenGraphite,
    onSurface = AxenInkWhite,
    surfaceVariant = AxenGraphiteHigh,
    onSurfaceVariant = AxenInkMuted,
    surfaceContainerLowest = AxenObsidian,
    surfaceContainerLow = AxenGraphite,
    surfaceContainer = AxenGraphiteHigh,
    surfaceContainerHigh = AxenGraphiteTop,
    surfaceContainerHighest = AxenGraphiteTop,
    outline = AxenBorderDark,
    outlineVariant = AxenGraphiteTop,
    error = AxenErrorDark,
    onError = AxenOnVolt,
    errorContainer = AxenErrorContainerDark,
    onErrorContainer = AxenErrorDark
)

private val AxenLightColorScheme = lightColorScheme(
    primary = AxenVoltBright,
    onPrimary = AxenOnVolt,
    primaryContainer = AxenLightPrimaryContainer,
    onPrimaryContainer = AxenLightText,
    secondary = AxenCoralProgress,
    onSecondary = AxenLightSurface,
    secondaryContainer = AxenLightSurfaceVariant,
    onSecondaryContainer = AxenCoralProgress,
    tertiary = AxenEmerald,
    onTertiary = AxenLightSurface,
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
    onError = AxenLightSurface,
    errorContainer = AxenLightErrorContainer,
    onErrorContainer = AxenLightError
)

val AxenShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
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
