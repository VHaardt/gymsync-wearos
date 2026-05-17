package com.technogym.wear.presentation.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.*
import com.technogym.wear.data.model.ExerciseEntity
import androidx.wear.compose.material.MaterialTheme

@Composable
fun ExerciseSettingsScreen(
    exercise: ExerciseEntity,
    onWeightChanged: (Float) -> Unit,
    onRepsChanged: (Int) -> Unit,
    onSetsChanged: (Int) -> Unit,
    onRestChanged: (Int) -> Unit,
    onDurationChanged: (Int) -> Unit,
) {
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            ListHeader {
                Text(
                    exercise.name,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                )
            }
        }

        if (exercise.type == "strength") {
            item {
                SettingsRow(
                    label = "Peso",
                    value = "${exercise.weightKg ?: 0f}kg",
                    onMinus = {
                        onWeightChanged(((exercise.weightKg ?: 0f) - 0.5f).coerceAtLeast(0f))
                    },
                    onPlus = { onWeightChanged((exercise.weightKg ?: 0f) + 0.5f) },
                )
            }
            item {
                SettingsRow(
                    label = "Ripetizioni",
                    value = "${exercise.repsPerSet ?: 10}",
                    onMinus = { onRepsChanged(((exercise.repsPerSet ?: 10) - 1).coerceAtLeast(1)) },
                    onPlus = { onRepsChanged((exercise.repsPerSet ?: 10) + 1) },
                )
            }
            item {
                SettingsRow(
                    label = "Serie",
                    value = "${exercise.sets ?: 3}",
                    onMinus = { onSetsChanged(((exercise.sets ?: 3) - 1).coerceAtLeast(1)) },
                    onPlus = { onSetsChanged((exercise.sets ?: 3) + 1) },
                )
            }
            item {
                SettingsRow(
                    label = "Riposo",
                    value = "${exercise.restSeconds ?: 60}s",
                    onMinus = { onRestChanged(((exercise.restSeconds ?: 60) - 10).coerceAtLeast(10)) },
                    onPlus = { onRestChanged((exercise.restSeconds ?: 60) + 10) },
                )
            }
        } else {
            item {
                SettingsRow(
                    label = "Durata",
                    value = "${(exercise.durationSeconds ?: 600) / 60} min",
                    onMinus = { onDurationChanged(((exercise.durationSeconds ?: 600) - 60).coerceAtLeast(60)) },
                    onPlus = { onDurationChanged((exercise.durationSeconds ?: 600) + 60) },
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Button(
            onClick = onMinus,
            modifier = Modifier.size(42.dp),
            colors = ButtonDefaults.secondaryButtonColors(),
        ) {
            Text("−", fontSize = 20.sp, fontWeight = FontWeight.Light)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                fontSize = 10.sp,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f),
            )
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colors.primary,
            )
        }
        Button(
            onClick = onPlus,
            modifier = Modifier.size(42.dp),
            colors = ButtonDefaults.secondaryButtonColors(),
        ) {
            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Light)
        }
    }
}
