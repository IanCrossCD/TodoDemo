package com.crossdevelop.todobranchapp.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val TodoShapes = Shapes(
    small = RoundedCornerShape(
        topStart = CornerSize(percent = 27),
        topEnd = CornerSize(percent = 55),
        bottomStart = CornerSize(percent = 55),
        bottomEnd = CornerSize(percent = 27),
    ),
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkGreen,
    onPrimary = SlightWhite,
    primaryContainer = DarkGreen,
    onPrimaryContainer = SlightWhite,
    inversePrimary = DarkGreen,
    secondary = DarkBlue,
    onSecondary = SlightWhite,
    secondaryContainer = DarkBlue,
    onSecondaryContainer = SlightWhite,
    tertiary = DarkBlue,
    onTertiary = SlightWhite,
    tertiaryContainer = DarkBlue,
    onTertiaryContainer = SlightWhite,
    background = DarkSlightWhite,
    onBackground = SlightWhite,
    surface = DarkSlightWhite,
    onSurface = SlightWhite,
    surfaceVariant = DarkSlightWhite,
    onSurfaceVariant = SlightWhite,
    surfaceContainerLowest = DarkSlightWhite,
    surfaceContainerLow = DarkSlightWhite,
    surfaceContainer = DarkSlightWhite,
    surfaceContainerHigh = DarkSlightWhite,
    surfaceContainerHighest = DarkSlightWhite,
    outline = SlightWhite.copy(alpha = 0.6f),
    outlineVariant = SlightWhite.copy(alpha = 0.24f),
)

private val LightColorScheme = lightColorScheme(
    primary = Green,
    onPrimary = SlightWhite,
    primaryContainer = Green,
    onPrimaryContainer = SlightWhite,
    inversePrimary = Green,
    secondary = Blue,
    onSecondary = Color.Black,
    secondaryContainer = Blue,
    onSecondaryContainer = Color.Black,
    tertiary = Blue,
    onTertiary = Color.Black,
    tertiaryContainer = Blue,
    onTertiaryContainer = Color.Black,
    background = SlightWhite,
    onBackground = Color.Black,
    surface = SlightWhite,
    onSurface = Color.Black,
    surfaceVariant = SlightWhite,
    onSurfaceVariant = Color.Black,
    surfaceContainerLowest = SlightWhite,
    surfaceContainerLow = SlightWhite,
    surfaceContainer = SlightWhite,
    surfaceContainerHigh = SlightWhite,
    surfaceContainerHighest = SlightWhite,
    outline = DarkSlightWhite.copy(alpha = 0.6f),
    outlineVariant = DarkSlightWhite.copy(alpha = 0.24f),
)

@Composable
fun TodoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    spacing: Spacing = Spacing(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalSpacing provides spacing) {
        MaterialTheme(colorScheme = colorScheme, shapes = TodoShapes, content = content)
    }
}
