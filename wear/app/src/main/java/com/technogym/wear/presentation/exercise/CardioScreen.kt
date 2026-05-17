package com.technogym.wear.presentation.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
fun CardioScreen(
    exerciseName: String,
    workoutElapsedSeconds: Long,
    elapsedSeconds: Int,
    targetDurationSeconds: Int,
    heartRateBpm: Double?,
    distanceMeters: Double?,
    speedKmh: Double?,
    currentSet: Int? = null,
    totalSets: Int? = null,
    isTimerRunning: Boolean = true,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val remaining = (targetDurationSeconds - elapsedSeconds).coerceAtLeast(0)
    val progress = if (targetDurationSeconds > 0) remaining.toFloat() / targetDurationSeconds else 0f
    val minutes = remaining / 60
    val seconds = remaining % 60
    val isAmbient = LocalIsAmbient.current
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isAmbient) Color.Black else MaterialTheme.colors.background),
    ) {
        // Progress ring — background layer, never clips content
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxSize().padding(4.dp),
            startAngle = 270f,
            endAngle = 270f,
            indicatorColor = if (isAmbient) Color.White else MaterialTheme.colors.primary,
            trackColor = if (isAmbient) Color.DarkGray else MaterialTheme.colors.primary.copy(alpha = 0.10f),
            strokeWidth = if (isAmbient) 4.dp else 8.dp,
        )

        if (isAmbient) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
            }
        } else {
            // Single Column — 3 zones, no overlaps, horizontal padding for round safe zone
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                // ── TOP: name ──
                Text(
                    text = exerciseName,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.45f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatWorkoutHoursMinutes(workoutElapsedSeconds),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                )
                if (currentSet != null && totalSets != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "$currentSet / $totalSets",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.55f),
                    )
                }

                Spacer(Modifier.weight(1f))

                // ── CENTER: timer + metrics ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "%02d:%02d".format(minutes, seconds),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colors.primary,
                        letterSpacing = (-1).sp,
                    )
                    if (heartRateBpm != null) {
                        Text(
                            text = "♥ ${heartRateBpm.toInt()} bpm",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.70f),
                        )
                    } else {
                        Text(
                            text = strings.hrSyncing,
                            fontSize = 10.sp,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.30f),
                        )
                    }
                    distanceMeters?.let { d ->
                        Text(
                            text = "%.2f km".format(d / 1000.0),
                            fontSize = 11.sp,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.45f),
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── BOTTOM: finish sopra, impostazioni sotto ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Button(
                        onClick = onPrimaryAction,
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                    ) {
                        Text(primaryActionLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    CompactChip(
                        onClick = onOpenSettings,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.exerciseSettings,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors(),
                    )
                }
            }
        }

        WristRaiseFlash()
    }
}
