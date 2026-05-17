package com.technogym.wear.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

val NeonRed = Color(0xFFFF2D55)
val NeonRedDim = Color(0xFFCC1A3E)
val Surface = Color(0xFF111111)
val SurfaceDim = Color(0xFF0A0A0A)
val AzureBlue = Color(0xFF0EA5E9)
val AzureBlueDeep = Color(0xFF0284C7)

private val DarkColors = Colors(
    primary = NeonRed,
    primaryVariant = NeonRedDim,
    secondary = Color(0xFF2A2A2A),
    secondaryVariant = Color(0xFF1A1A1A),
    background = Color(0xFF050505),
    surface = Surface,
    error = Color(0xFFFF6B6B),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onError = Color.White,
)

private val LightColors = Colors(
    primary = AzureBlue,
    primaryVariant = AzureBlueDeep,
    secondary = Color(0xFF7DD3FC),
    secondaryVariant = Color(0xFFBAE6FD),
    background = Color(0xFFE0F2FE),
    surface = Color(0xFFF0F9FF),
    error = Color(0xFFDC2626),
    onPrimary = Color.White,
    onSecondary = Color(0xFF0C4A6E),
    onBackground = Color(0xFF0C4A6E),
    onSurface = Color(0xFF0C4A6E),
    onError = Color.White,
)

@Composable
fun GymSyncTheme(isDark: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colors = if (isDark) DarkColors else LightColors, content = content)
}
