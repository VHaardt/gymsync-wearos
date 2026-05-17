package com.technogym.wear.presentation.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.technogym.wear.presentation.theme.LocalAppStrings
import com.technogym.wear.presentation.theme.LocalIsAmbient

private fun formatWorkoutHoursMinutes(elapsedSeconds: Long): String {
    val totalMinutes = elapsedSeconds / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "%02d:%02d".format(hours, minutes)
}

@Composable
fun RestTimerScreen(
    workoutElapsedSeconds: Long,
    secondsLeft: Int,
    totalSeconds: Int,
    onSkip: () -> Unit,
) {
    val progress = if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds.toFloat() else 0f
    val isAmbient = LocalIsAmbient.current
    val strings = LocalAppStrings.current

    val primary = MaterialTheme.colors.primary
    // Compute ring color: green when full, orange at midpoint, primary-accent when done
    val ringColor = when {
        progress > 0.6f -> lerp(
            Color(0xFFFF9800), Color(0xFF4CAF50), (progress - 0.6f) / 0.4f
        )
        else -> lerp(
            primary, Color(0xFFFF9800), progress / 0.6f
        )
    }
    val animatedRingColor by animateColorAsState(
        targetValue = ringColor,
        animationSpec = tween(500),
        label = "ringColor",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isAmbient) Color.Black else MaterialTheme.colors.background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            startAngle = 270f,
            endAngle = 270f,
            indicatorColor = if (isAmbient) Color.White else animatedRingColor,
            trackColor = if (isAmbient) Color.DarkGray else primary.copy(alpha = 0.10f),
            strokeWidth = if (isAmbient) 4.dp else 12.dp,
        )

        if (isAmbient) {
            Text(
                text = "$secondsLeft",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatWorkoutHoursMinutes(workoutElapsedSeconds),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.rest,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.40f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$secondsLeft",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = primary,
                )
                Spacer(Modifier.height(6.dp))
                CompactChip(
                    onClick = onSkip,
                    modifier = Modifier.width(100.dp),
                    label = { Text(strings.skip, fontSize = 12.sp) },
                    colors = ChipDefaults.secondaryChipColors(),
                )
            }
        }

        WristRaiseFlash()
    }
}
