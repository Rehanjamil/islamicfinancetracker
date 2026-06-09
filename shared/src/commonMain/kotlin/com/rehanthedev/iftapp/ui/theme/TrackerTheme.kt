package com.rehanthedev.iftapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val Parchment = Color(0xFFF8F2E3)
private val Sand = Color(0xFFEBDDB6)
private val Ivory = Color(0xFFFFFCF6)
private val OliveMist = Color(0xFFE4ECE4)
private val Emerald900 = Color(0xFF0F4436)
private val Emerald700 = Color(0xFF176955)
private val Emerald500 = Color(0xFF2A8A70)
private val Emerald200 = Color(0xFFD7EBDD)
private val Gold700 = Color(0xFFBC8D2F)
private val Gold200 = Color(0xFFF2E2B4)
private val Clay = Color(0xFF7C5A39)
private val Rose700 = Color(0xFFA94C3A)
private val Rose100 = Color(0xFFF7DDD7)
private val Ink = Color(0xFF14261F)
private val NightGreen = Color(0xFF081A16)
private val DarkSurface = Color(0xFF102822)
private val DarkSurfaceVariant = Color(0xFF17352C)
private val LightOutline = Color(0xFFBBAE8D)
private val DarkOutline = Color(0xFF6A8478)

private val TrackerLightColors = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald200,
    onPrimaryContainer = Emerald900,
    secondary = Gold700,
    onSecondary = Ink,
    secondaryContainer = Gold200,
    onSecondaryContainer = Clay,
    tertiary = Clay,
    onTertiary = Color.White,
    tertiaryContainer = Sand,
    onTertiaryContainer = Ink,
    error = Rose700,
    onError = Color.White,
    errorContainer = Rose100,
    onErrorContainer = Ink,
    background = Parchment,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = OliveMist,
    onSurfaceVariant = Emerald700,
    outline = LightOutline,
)

private val TrackerDarkColors = darkColorScheme(
    primary = Emerald200,
    onPrimary = Ink,
    primaryContainer = Emerald700,
    onPrimaryContainer = Emerald200,
    secondary = Gold200,
    onSecondary = NightGreen,
    secondaryContainer = Color(0xFF6E541C),
    onSecondaryContainer = Color(0xFFFFE8BA),
    tertiary = Color(0xFFE5CFB0),
    onTertiary = NightGreen,
    tertiaryContainer = Clay,
    onTertiaryContainer = Color(0xFFF9E7D2),
    error = Color(0xFFFFB4A7),
    onError = NightGreen,
    errorContainer = Color(0xFF7F2F20),
    onErrorContainer = Color(0xFFFFDAD3),
    background = NightGreen,
    onBackground = Color(0xFFF4F0E7),
    surface = DarkSurface,
    onSurface = Color(0xFFF4F0E7),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD0E2D7),
    outline = DarkOutline,
)

@Composable
fun TrackerTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) TrackerDarkColors else TrackerLightColors
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
fun trackerBackgroundBrush(): Brush = if (isSystemInDarkTheme()) {
    Brush.verticalGradient(colors = listOf(NightGreen, DarkSurface, DarkSurfaceVariant))
} else {
    Brush.verticalGradient(colors = listOf(Parchment, Sand, OliveMist))
}

@Composable
fun trackerHeroBrush(): Brush = if (isSystemInDarkTheme()) {
    Brush.linearGradient(colors = listOf(Emerald900, Emerald700, Clay))
} else {
    Brush.linearGradient(colors = listOf(Emerald900, Emerald500, Gold700))
}
