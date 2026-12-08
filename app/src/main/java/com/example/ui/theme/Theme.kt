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
    primary = MintPrimary,
    onPrimary = Color.White,
    primaryContainer = MintLightContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = SkySecondary,
    onSecondary = Color.White,
    secondaryContainer = SkyLightContainer,
    onSecondaryContainer = SkyOnContainer,
    tertiary = AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = CoralEmergency,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = CoralOnContainer,
    background = MistBackground,
    onBackground = InkPrimary,
    surface = MistSurface,
    onSurface = InkPrimary,
    surfaceVariant = MistSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = OutlineMist
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = Color(0xFF003831),
    primaryContainer = Color(0xFF0F4C46),
    onPrimaryContainer = MintLightContainer,
    secondary = DarkSkySecondary,
    onSecondary = Color(0xFF003549),
    secondaryContainer = Color(0xFF0B4661),
    onSecondaryContainer = SkyLightContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = Color(0xFF452400),
    tertiaryContainer = Color(0xFF5C3404),
    onTertiaryContainer = AmberContainer,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = CoralContainer,
    background = DarkMistBackground,
    onBackground = DarkInkPrimary,
    surface = DarkMistSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkMistSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF2D5450)
)

val HirupNapasShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HirupNapasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = HirupNapasTypography,
        shapes = HirupNapasShapes,
        content = content
    )
}
