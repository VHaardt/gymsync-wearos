package com.technogym.wear.presentation.exercise

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.presentation.theme.LocalAppStrings

private sealed class ListRow {
    data class Header(val label: String) : ListRow()
    data class Item(val entity: ExerciseEntity) : ListRow()
}

private fun exerciseSubtitle(e: ExerciseEntity): String = when (e.type) {
    "strength" -> buildString {
        append("${e.sets ?: 3} serie")
        if ((e.repsPerSet ?: 0) > 0) append(" · ${e.repsPerSet}×")
        if ((e.weightKg ?: 0f) > 0f) append(" · ${e.weightKg}kg")
    }
    else -> "${(e.durationSeconds ?: 600) / 60} min"
}

private fun formatWorkoutHoursMinutes(elapsedSeconds: Long): String {
    val totalMinutes = elapsedSeconds / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "%02d:%02d".format(hours, minutes)
}

@Composable
fun ExerciseListScreen(
    exercises: List<ExerciseEntity>,
    completedIds: Set<String>,
    reorderingId: String?,
    elapsedSeconds: Long,
    onExerciseSelected: (ExerciseEntity) -> Unit,
    onStartReorder: (String) -> Unit,
    onCancelReorder: () -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onFinishWorkout: () -> Unit,
    onCancelWorkout: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var confirmCancel by remember { mutableStateOf(false) }

    val rawProgress = completedIds.size.toFloat() / exercises.size.coerceAtLeast(1).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 600),
        label = "workoutProgress",
    )

    val rows: List<ListRow> = remember(exercises) {
        buildList {
            var lastGroup: String? = null
            exercises.forEach { ex ->
                if (ex.groupLabel != null && ex.groupLabel != lastGroup) {
                    add(ListRow.Header(ex.groupLabel))
                    lastGroup = ex.groupLabel
                }
                add(ListRow.Item(ex))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CircularProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier.fillMaxSize().padding(2.dp),
            startAngle = 270f,
            endAngle = 270f,
            indicatorColor = MaterialTheme.colors.primary,
            trackColor = MaterialTheme.colors.primary.copy(alpha = 0.08f),
            strokeWidth = 4.dp,
        )

        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                ) {
                    Text(
                        text = formatWorkoutHoursMinutes(elapsedSeconds),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colors.primary,
                        letterSpacing = (-0.5).sp,
                    )
                    Text(
                        text = "${completedIds.size}/${exercises.size}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
                        letterSpacing = 1.sp,
                    )
                }
            }

            items(rows, key = { row ->
                when (row) {
                    is ListRow.Header -> "hdr_${row.label}"
                    is ListRow.Item -> row.entity.id
                }
            }) { row ->
                when (row) {
                    is ListRow.Header -> GroupDivider(row.label)
                    is ListRow.Item -> {
                        val exercise = row.entity
                        val done = exercise.id in completedIds
                        if (exercise.id == reorderingId) {
                            ReorderRow(
                                name = exercise.name,
                                onMoveUp = { onMoveUp(exercise.id) },
                                onMoveDown = { onMoveDown(exercise.id) },
                                onConfirm = onCancelReorder,
                            )
                        } else {
                            ExerciseRow(
                                exercise = exercise,
                                done = done,
                                onTap = { onExerciseSelected(exercise) },
                                onLongPress = { onStartReorder(exercise.id) },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }

            item {
                Chip(
                    onClick = onFinishWorkout,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(strings.finishWorkout, fontSize = 13.sp) },
                    colors = ChipDefaults.secondaryChipColors(),
                )
            }

            item {
                if (confirmCancel) {
                    Chip(
                        onClick = onCancelWorkout,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(strings.confirmCancelWorkout, fontSize = 12.sp, color = Color(0xFFFF6B6B)) },
                        colors = ChipDefaults.secondaryChipColors(),
                    )
                } else {
                    CompactChip(
                        onClick = { confirmCancel = true },
                        label = { Text(strings.cancelWorkout, fontSize = 11.sp) },
                        colors = ChipDefaults.secondaryChipColors(),
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupDivider(label: String) {
    Text(
        text = label.uppercase(),
        fontSize = 9.sp,
        letterSpacing = 1.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colors.primary.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseEntity,
    done: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.onBackground.copy(alpha = if (done) 0.05f else 0.08f))
            .pointerInput(exercise.id) {
                detectTapGestures(onTap = { onTap() }, onLongPress = { onLongPress() })
            }
            .padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (done) Color.Transparent else MaterialTheme.colors.primary.copy(alpha = 0.65f)),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                exercise.name,
                fontSize = 13.sp,
                fontWeight = if (done) FontWeight.Normal else FontWeight.SemiBold,
                color = MaterialTheme.colors.onBackground.copy(alpha = if (done) 0.3f else 1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (done) strings.exerciseDoneLabel else exerciseSubtitle(exercise),
                fontSize = 10.sp,
                color = if (done) MaterialTheme.colors.onBackground.copy(alpha = 0.2f) else MaterialTheme.colors.primary.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun ReorderRow(
    name: String,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colors.surface)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Button(onClick = onMoveUp, modifier = Modifier.size(36.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↑", fontSize = 16.sp) }
        Text(name, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Button(onClick = onMoveDown, modifier = Modifier.size(36.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↓", fontSize = 16.sp) }
        Button(onClick = onConfirm, modifier = Modifier.size(36.dp), colors = ButtonDefaults.primaryButtonColors()) { Text("✓", fontSize = 13.sp) }
    }
}
