package com.technogym.wear.presentation.exercise

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.MaterialTheme
import com.technogym.wear.presentation.theme.LocalIsAmbient

@Composable
fun WristRaiseFlash() {
    val isAmbient = LocalIsAmbient.current
    val overlayAlpha = remember { Animatable(0f) }
    var prevAmbient by remember { mutableStateOf(isAmbient) }
    val primaryColor = MaterialTheme.colors.primary

    LaunchedEffect(isAmbient) {
        if (prevAmbient && !isAmbient) {
            overlayAlpha.snapTo(0.15f)
            overlayAlpha.animateTo(0f, tween(600))
        }
        prevAmbient = isAmbient
    }

    if (overlayAlpha.value > 0f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(primaryColor.copy(alpha = overlayAlpha.value))
        )
    }
}
