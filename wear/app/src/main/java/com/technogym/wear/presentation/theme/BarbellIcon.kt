package com.technogym.wear.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun BarbellIcon(modifier: Modifier = Modifier, color: Color = NeonRed) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f

        val plateW = w * 0.13f
        val plateH = h * 0.70f
        val collarW = w * 0.07f
        val collarH = h * 0.50f
        val barH = h * 0.14f
        val innerStart = plateW + collarW
        val innerEnd = w - plateW - collarW

        // bar
        drawRoundRect(
            color, topLeft = Offset(innerStart, cy - barH / 2f),
            size = Size(innerEnd - innerStart, barH),
            cornerRadius = CornerRadius(barH / 2f),
        )
        // left plate
        drawRoundRect(color, topLeft = Offset(0f, cy - plateH / 2f), size = Size(plateW, plateH), cornerRadius = CornerRadius(3f))
        // left collar
        drawRoundRect(color, topLeft = Offset(plateW, cy - collarH / 2f), size = Size(collarW, collarH), cornerRadius = CornerRadius(2f))
        // right collar
        drawRoundRect(color, topLeft = Offset(innerEnd, cy - collarH / 2f), size = Size(collarW, collarH), cornerRadius = CornerRadius(2f))
        // right plate
        drawRoundRect(color, topLeft = Offset(w - plateW, cy - plateH / 2f), size = Size(plateW, plateH), cornerRadius = CornerRadius(3f))
    }
}
