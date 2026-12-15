package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Color(0xFF022C22),
    secondary = Indigo600,
    onSecondary = Color.White,
    secondaryContainer = Indigo100,
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Amber500,
    onTertiary = Navy950,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Color(0xFF451A03),
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    error = Rose600,
    onError = Color.White,
    errorContainer = Rose100,
    onErrorContainer = Color(0xFF4C0519)
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Navy950,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Emerald100,
    secondary = Color(0xFF818CF8),
    onSecondary = Navy950,
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Indigo100,
    tertiary = Amber500,
    onTertiary = Navy950,
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Amber100,
    background = Navy950,
    onBackground = Slate50,
    surface = Navy900,
    onSurface = Slate50,
    surfaceVariant = Navy850,
    onSurfaceVariant = Slate400,
    outline = Navy800,
    error = Color(0xFFFB7185),
    onError = Navy950,
    errorContainer = Color(0xFF881337),
    onErrorContainer = Rose100
)

private val RentixShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun RentixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RentixTypography,
        shapes = RentixShapes,
        content = content
    )
}
