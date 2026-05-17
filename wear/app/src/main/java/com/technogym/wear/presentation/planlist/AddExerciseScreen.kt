package com.technogym.wear.presentation.planlist

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.*

private val GROUP_LABELS = listOf(
    "Cardio", "Addominali", "Petto", "Schiena", "Spalle",
    "Bicipiti", "Tricipiti", "Gambe", "Core",
)

private val STRENGTH_EXERCISES = listOf(
    "Panca Piana", "Squat", "Stacco", "Trazioni", "Spinte Spalle",
    "Curl Bicipiti", "Tricipiti Polia", "Affondi", "Rematore", "Croci",
    "Leg Press", "Calf Raise", "Military Press", "Lat Machine", "Plank",
)

private val CARDIO_EXERCISES = listOf(
    "Corsa", "Camminata", "Cyclette", "Ellittica",
    "Nuoto", "Salto Corda", "Rowing Machine",
)

@Composable
fun AddExerciseScreen(
    onAdded: () -> Unit,
    viewModel: CreatePlanViewModel,
) {
    val draft by viewModel.draft.collectAsState()
    val isCardio = draft.type == "cardio"
    val exerciseList = if (isCardio) CARDIO_EXERCISES else STRENGTH_EXERCISES

    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
        item { ListHeader { Text("Aggiungi esercizio") } }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Chip(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        viewModel.updateDraft(
                            draft.copy(
                                type = "strength", exerciseType = "STRENGTH_TRAINING",
                                name = STRENGTH_EXERCISES.first(),
                                sets = 3, repsPerSet = 10, weightKg = 50f, restSeconds = 60,
                                durationSeconds = null,
                            )
                        )
                    },
                    label = { Text("Forza", fontSize = 11.sp) },
                    colors = if (!isCardio) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
                Chip(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        viewModel.updateDraft(
                            draft.copy(
                                type = "cardio", exerciseType = "RUNNING",
                                name = CARDIO_EXERCISES.first(),
                                durationSeconds = 1800,
                                sets = null, repsPerSet = null, weightKg = null, restSeconds = null,
                            )
                        )
                    },
                    label = { Text("Cardio", fontSize = 11.sp) },
                    colors = if (isCardio) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
            }
        }

        item { ListHeader { Text("Esercizio") } }

        items(exerciseList.size) { i ->
            val name = exerciseList[i]
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.updateDraft(draft.copy(name = name)) },
                label = { Text(name, fontSize = 12.sp) },
                colors = if (draft.name == name) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
            )
        }

        item { ListHeader { Text("Gruppo") } }
        item {
            CompactChip(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.updateDraft(draft.copy(groupLabel = null)) },
                label = { Text("Nessuno", fontSize = 11.sp) },
                colors = if (draft.groupLabel == null) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
            )
        }
        items(GROUP_LABELS.size) { i ->
            val label = GROUP_LABELS[i]
            CompactChip(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.updateDraft(draft.copy(groupLabel = if (draft.groupLabel == label) null else label)) },
                label = { Text(label, fontSize = 11.sp) },
                colors = if (draft.groupLabel == label) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
            )
        }

        item { ListHeader { Text("Parametri") } }

        if (!isCardio) {
            item { StepperItem("Serie", draft.sets ?: 3, 1, 10) { viewModel.updateDraft(draft.copy(sets = it)) } }
            item { StepperItem("Reps", draft.repsPerSet ?: 10, 1, 30) { viewModel.updateDraft(draft.copy(repsPerSet = it)) } }
            item { StepperItem("Peso kg", (draft.weightKg ?: 0f).toInt(), 0, 300, step = 5) { viewModel.updateDraft(draft.copy(weightKg = it.toFloat())) } }
            item { StepperItem("Riposo s", draft.restSeconds ?: 60, 10, 300, step = 10) { viewModel.updateDraft(draft.copy(restSeconds = it)) } }
        } else {
            item { StepperItem("Durata min", (draft.durationSeconds ?: 1800) / 60, 5, 120, step = 5) { viewModel.updateDraft(draft.copy(durationSeconds = it * 60)) } }
        }

        item { Spacer(Modifier.height(4.dp)) }

        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.commitDraft(); onAdded() },
            ) {
                Text("Aggiungi al piano")
            }
        }
    }
}

@Composable
private fun StepperItem(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    step: Int = 1,
    onChange: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("$label: $value", fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { if (value - step >= min) onChange(value - step) },
                modifier = Modifier.size(48.dp),
            ) { Text("−", fontSize = 20.sp) }
            Button(
                onClick = { if (value + step <= max) onChange(value + step) },
                modifier = Modifier.size(48.dp),
            ) { Text("+", fontSize = 20.sp) }
        }
    }
}
