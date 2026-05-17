package com.technogym.wear.presentation.exercise

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import com.technogym.wear.presentation.theme.LocalAppStrings

private fun Float.formatWeight(): String =
    if (this % 1f == 0f) this.toInt().toString() else this.toString()

private fun Float.nextWeight(): Float = this + when {
    this < 10f -> 0.5f
    this < 30f -> 1f
    else -> 2.5f
}

@Composable
fun WorkoutSummaryScreen(
    exercisesCompleted: Int,
    totalExercises: Int,
    totalSets: Int,
    avgHeartRate: Int?,
    totalCalories: Double?,
    newPRs: Int = 0,
    progressionHints: List<ProgressionHint> = emptyList(),
    onClose: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val ringProgress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val animEx = remember { Animatable(0f) }
    val animSets = remember { Animatable(0f) }
    val animHR = remember { Animatable(0f) }
    val animCal = remember { Animatable(0f) }

    LaunchedEffect(Unit) { ringProgress.animateTo(1f, tween(900)) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(350)
        contentAlpha.animateTo(1f, tween(600))
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(450)
        launch { animEx.animateTo(exercisesCompleted.toFloat(), tween(700)) }
        kotlinx.coroutines.delay(130)
        launch { animSets.animateTo(totalSets.toFloat(), tween(650)) }
        kotlinx.coroutines.delay(130)
        avgHeartRate?.let { hr -> launch { animHR.animateTo(hr.toFloat(), tween(600)) } }
        kotlinx.coroutines.delay(130)
        totalCalories?.let { cal -> launch { animCal.animateTo(cal.toFloat(), tween(600)) } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CircularProgressIndicator(
            progress = ringProgress.value,
            modifier = Modifier.fillMaxSize().padding(4.dp),
            startAngle = 270f,
            endAngle = 270f,
            indicatorColor = MaterialTheme.colors.primary,
            trackColor = MaterialTheme.colors.primary.copy(alpha = 0.06f),
            strokeWidth = 8.dp,
        )

        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize().alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(
                    text = strings.workoutDone,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colors.primary,
                    letterSpacing = 2.sp,
                )
            }

            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${animEx.value.toInt()} / $totalExercises ${strings.exercisesLabel}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                    )
                    if (totalSets > 0) {
                        Text(
                            text = "${animSets.value.toInt()} ${strings.totalSetsLabel}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.50f),
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (avgHeartRate != null || totalCalories != null) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            avgHeartRate?.let {
                                Text(
                                    "♥ ${animHR.value.toInt()}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colors.primary.copy(alpha = 0.9f),
                                )
                            }
                            totalCalories?.let {
                                Text(
                                    "${animCal.value.toInt()} kcal",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.55f),
                                )
                            }
                        }
                    }
                    if (newPRs > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "★ $newPRs ${if (newPRs > 1) strings.newRecordPlural else strings.newRecordSingular}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colors.onBackground,
                        )
                    }
                }
            }

            if (progressionHints.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.progressionHeader.uppercase(),
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                    )
                }
                items(progressionHints, key = { it.name }) { hint ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            hint.name,
                            fontSize = 11.sp,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.75f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "↑ ${hint.currentWeightKg.nextWeight().formatWeight()} kg",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colors.primary,
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(10.dp))
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.close, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
