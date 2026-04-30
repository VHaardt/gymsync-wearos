package com.technogym.wear.presentation.exercise

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.wear.compose.material.*

@Composable
fun StrengthScreen(
    exerciseName: String,
    currentSet: Int,
    totalSets: Int,
    repsPerSet: Int,
    weightKg: Float,
    onSetCompleted: () -> Unit,
    onWeightChanged: (Float) -> Unit,
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var pendingWeight by remember { mutableFloatStateOf(weightKg) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(exerciseName, fontSize = 14.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(
            "Serie $currentSet / $totalSets",
            fontSize = 20.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        )
        Text("$repsPerSet ripetizioni", fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    pendingWeight = (pendingWeight - 0.5f).coerceAtLeast(0f)
                    showSaveDialog = true
                },
                modifier = Modifier.size(36.dp),
            ) { Text("-") }
            Text("  ${pendingWeight}kg  ", fontSize = 16.sp)
            Button(
                onClick = {
                    pendingWeight += 0.5f
                    showSaveDialog = true
                },
                modifier = Modifier.size(36.dp),
            ) { Text("+") }
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = onSetCompleted, modifier = Modifier.fillMaxWidth()) {
            Text("✓ Serie completata")
        }
    }

    if (showSaveDialog) {
        Dialog(onDismissRequest = { showSaveDialog = false; pendingWeight = weightKg }) {
            Card(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Salvare ${pendingWeight}kg per la prossima volta?",
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { showSaveDialog = false; pendingWeight = weightKg },
                            modifier = Modifier.weight(1f),
                        ) { Text("No") }
                        Button(
                            onClick = {
                                onWeightChanged(pendingWeight)
                                showSaveDialog = false
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Si") }
                    }
                }
            }
        }
    }
}
