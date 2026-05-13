package com.technogym.wear.presentation.exercise

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.technogym.wear.presentation.theme.LocalIsAmbient
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun ClockFace() {
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            currentTime = LocalTime.now()
        }
    }
    Text(
        text = "%02d:%02d".format(currentTime.hour, currentTime.minute),
        fontSize = 36.sp,
        fontWeight = FontWeight.Light,
        color = Color.White.copy(alpha = 0.8f),
    )
}

/**
 * Dims to [dimContent] (default: clock) after [timeoutSeconds] of inactivity
 * or when the system ambient mode activates (palm cover).
 *
 * Wake-up: first tap wakes AND passes through to the button below.
 * Swipe-dismiss is blocked while dimmed (moves are consumed).
 */
@Composable
fun InactivityDimOverlay(
    timeoutSeconds: Int,
    dimContent: @Composable () -> Unit = { ClockFace() },
    content: @Composable () -> Unit,
) {
    var isDimmed by remember { mutableStateOf(false) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val isAmbient = LocalIsAmbient.current
    val overlayAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isDimmed) 400 else 0),
        label = "overlay_alpha",
    )

    // Inactivity timer
    LaunchedEffect(timeoutSeconds) {
        while (true) {
            delay(1_000L)
            if (!isDimmed && System.currentTimeMillis() - lastInteractionMs >= timeoutSeconds * 1_000L) {
                isDimmed = true
            }
        }
    }

    // Ambient mode (palm cover detected by OS) — same overlay as inactivity
    LaunchedEffect(isAmbient) {
        isDimmed = isAmbient
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        if (isDimmed) {
                            val isFirstPress = event.changes.any { it.pressed && !it.previousPressed }
                            if (isFirstPress) {
                                isDimmed = false
                                lastInteractionMs = System.currentTimeMillis()
                            } else {
                                event.changes.forEach { it.consume() }
                            }
                        } else {
                            lastInteractionMs = System.currentTimeMillis()
                        }
                    }
                }
            },
    ) {
        content()

        if (overlayAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(overlayAlpha)
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                dimContent()
            }
        }
    }
}
