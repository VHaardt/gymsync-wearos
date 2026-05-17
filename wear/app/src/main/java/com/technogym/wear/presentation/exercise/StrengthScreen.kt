package com.technogym.wear.presentation.exercise

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.technogym.wear.presentation.theme.LocalAppStrings
import com.technogym.wear.presentation.theme.LocalIsAmbient
import com.technogym.wear.presentation.theme.LocalMetronomeEnabled

private fun Float.formatWeight() =
    if (this % 1f == 0f) this.toInt().toString() else this.toString()

private fun formatWorkoutHoursMinutes(elapsedSeconds: Long): String {
    val totalMinutes = elapsedSeconds / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "%02d:%02d".format(hours, minutes)
}

@Composable
fun StrengthScreen(
    exerciseName: String,
    workoutElapsedSeconds: Long,
    currentSet: Int,
    totalSets: Int,
    repsPerSet: Int,
    weightKg: Float,
    onSetCompleted: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val isAmbient = LocalIsAmbient.current
    val strings = LocalAppStrings.current
    val metronomeEnabled = LocalMetronomeEnabled.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
    ) {
        if (isAmbient) {
            Column(
                modifier = Modifier.fillMaxSize().background(Color.Black),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(exerciseName.uppercase(), fontSize = 9.sp, color = Color.Gray, letterSpacing = 1.sp, maxLines = 1)
                Spacer(Modifier.height(6.dp))
                Text("$currentSet / $totalSets", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                Spacer(Modifier.height(8.dp))
                SetDots(currentSet = currentSet, totalSets = totalSets)
            }
        } else {
            val pulseTransition = rememberInfiniteTransition(label = "btnPulse")
            val borderAlpha by pulseTransition.animateFloat(
                initialValue = 0.20f, targetValue = 0.55f,
                animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
                label = "borderAlpha",
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                // ── TOP: name + set dots ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formatWorkoutHoursMinutes(workoutElapsedSeconds),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = exerciseName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(5.dp))
                    SetDots(currentSet = currentSet, totalSets = totalSets)
                }

                Spacer(Modifier.weight(1f))

                // ── CENTER: stats ──
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (weightKg > 0f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = weightKg.formatWeight(),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colors.primary,
                                    letterSpacing = (-1).sp,
                                )
                                Text(
                                    text = "KG",
                                    fontSize = 8.sp,
                                    letterSpacing = 2.sp,
                                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colors.onBackground.copy(alpha = 0.12f)),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$repsPerSet",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.80f),
                                    letterSpacing = (-1).sp,
                                )
                                Text(
                                    text = strings.repsLabel.uppercase(),
                                    fontSize = 8.sp,
                                    letterSpacing = 2.sp,
                                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$repsPerSet",
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colors.primary,
                                letterSpacing = (-2).sp,
                            )
                            Text(
                                text = strings.repsLabel.uppercase(),
                                fontSize = 9.sp,
                                letterSpacing = 3.sp,
                                color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                            )
                        }
                    }
                    if (metronomeEnabled) {
                        Spacer(Modifier.height(8.dp))
                        MetronomeDot()
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── BOTTOM: complete sopra, impostazioni sotto ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colors.primary.copy(alpha = borderAlpha * 0.18f)),
                    ) {
                        Button(
                            onClick = onSetCompleted,
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                        ) {
                            Text(strings.setDone, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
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

@Composable
private fun SetDots(currentSet: Int, totalSets: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "setDotPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.5f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "currentDotAlpha",
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(totalSets.coerceIn(1, 8)) { i ->
            val isCurrent = i == currentSet - 1
            val isPast = i < currentSet - 1
            val size by animateDpAsState(
                targetValue = if (isCurrent) 10.dp else 7.dp,
                animationSpec = tween(200),
                label = "dotSize$i",
            )
            val dotColor by animateColorAsState(
                targetValue = when {
                    isCurrent -> MaterialTheme.colors.primary.copy(alpha = pulseAlpha)
                    isPast -> MaterialTheme.colors.primary.copy(alpha = 0.40f)
                    else -> MaterialTheme.colors.onBackground.copy(alpha = 0.15f)
                },
                animationSpec = tween(300),
                label = "dotColor$i",
            )
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}

@Composable
private fun MetronomeDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "metronome")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "metronomeDotAlpha",
    )
    Box(
        modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colors.primary.copy(alpha = alpha)),
    )
}
