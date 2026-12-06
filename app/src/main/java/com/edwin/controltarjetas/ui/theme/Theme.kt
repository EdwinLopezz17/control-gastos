package com.edwin.controltarjetas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Ivory,
    primaryContainer = Midnight,
    onPrimaryContainer = Champagne,
    secondary = ChampagneDeep,
    onSecondary = Pearl,
    secondaryContainer = ChampagneMist,
    onSecondaryContainer = Ink,
    tertiary = Emerald,
    onTertiary = Pearl,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDeep,
    background = Ivory,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Linen,
    onSurfaceVariant = Slate,
    surfaceContainerLowest = Pearl,
    surfaceContainerLow = Pearl,
    surfaceContainer = Linen,
    surfaceContainerHigh = Sand,
    surfaceContainerHighest = Sand,
    outline = Stone,
    outlineVariant = Sand,
    error = Crimson,
    errorContainer = CoralSoft,
    onErrorContainer = Burgundy,
)

private val DarkColors = darkColorScheme(
    primary = Champagne,
    onPrimary = Ink,
    primaryContainer = Midnight,
    onPrimaryContainer = Champagne,
    secondary = Champagne,
    onSecondary = Ink,
    secondaryContainer = NightSurfaceHigh,
    onSecondaryContainer = Champagne,
    tertiary = Emerald,
    onTertiary = Pearl,
    tertiaryContainer = EmeraldDeep,
    onTertiaryContainer = EmeraldSoft,
    background = NightBackground,
    onBackground = Moonlight,
    surface = NightBackground,
    onSurface = Moonlight,
    surfaceVariant = NightSurface,
    onSurfaceVariant = Haze,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = Coral,
    errorContainer = Burgundy,
    onErrorContainer = CoralSoft,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun ControlTarjetasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
