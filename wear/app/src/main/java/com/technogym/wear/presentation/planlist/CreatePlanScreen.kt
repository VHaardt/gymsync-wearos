package com.technogym.wear.presentation.planlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.*
import com.technogym.wear.presentation.theme.NeonRed

private val PLAN_NAMES = listOf(
    "Push Day", "Pull Day", "Leg Day", "Full Body",
    "Upper Body", "Lower Body", "Cardio", "HIIT",
    "Piano A", "Piano B", "Piano C",
    "Mattina", "Sera", "Settimana 1", "Settimana 2",
)

@Composable
fun CreatePlanScreen(
    onAddExercise: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CreatePlanViewModel,
) {
    val planName by viewModel.planName.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    var showNamePicker by remember { mutableStateOf(false) }

    if (showNamePicker) {
        NamePickerContent(
            onSelected = { viewModel.setName(it); showNamePicker = false },
            onDismiss = { showNamePicker = false },
        )
        return
    }

    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
        item { ListHeader { Text("Nuovo piano") } }

        item {
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showNamePicker = true },
                label = { Text(planName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                secondaryLabel = { Text("Tocca per cambiare nome", fontSize = 10.sp) },
            )
        }

        if (exercises.isEmpty()) {
            item {
                Text(
                    "Nessun esercizio",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
            }
        } else {
            items(exercises.size) { i ->
                val ex = exercises[i]
                PlanExerciseRow(
                    name = ex.name,
                    subtitle = if (ex.type == "strength")
                        "${ex.sets}×${ex.repsPerSet} • ${ex.weightKg?.toInt() ?: 0}kg"
                    else
                        "${(ex.durationSeconds ?: 0) / 60} min",
                    canMoveUp = i > 0,
                    canMoveDown = i < exercises.lastIndex,
                    onMoveUp = { viewModel.moveExerciseUp(i) },
                    onMoveDown = { viewModel.moveExerciseDown(i) },
                    onRemove = { viewModel.removeExercise(i) },
                )
            }
        }

        item {
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddExercise,
                label = { Text("+ Aggiungi esercizio") },
            )
        }

        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.savePlan(onSaved) },
                enabled = exercises.isNotEmpty() && planName.isNotBlank() && !isSaving,
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        indicatorColor = MaterialTheme.colors.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("Salva piano")
                }
            }
        }
    }
}

@Composable
private fun PlanExerciseRow(
    name: String,
    subtitle: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1A1A1A))
            .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White)
            Text(subtitle, fontSize = 10.sp, color = NeonRed.copy(alpha = 0.7f))
        }
        Button(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(28.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↑", fontSize = 12.sp) }
        Button(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(28.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↓", fontSize = 12.sp) }
        Button(onClick = onRemove, modifier = Modifier.size(28.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("×", fontSize = 13.sp) }
    }
}

@Composable
private fun NamePickerContent(onSelected: (String) -> Unit, onDismiss: () -> Unit) {
    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
        item { ListHeader { Text("Scegli nome") } }
        items(PLAN_NAMES.size) { i ->
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSelected(PLAN_NAMES[i]) },
                label = { Text(PLAN_NAMES[i]) },
            )
        }
        item {
            CompactChip(onClick = onDismiss, label = { Text("Annulla") })
        }
    }
}
