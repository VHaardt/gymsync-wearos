package com.technogym.wear.presentation.planlist

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.*
import com.technogym.wear.data.model.PlanWithExercises
import com.technogym.wear.presentation.theme.BarbellIcon
import com.technogym.wear.presentation.theme.LocalAppStrings

@Composable
fun PlanListScreen(
    onPlanSelected: (planId: String) -> Unit,
    onNewPlan: () -> Unit,
    onHistory: () -> Unit,
    onAppSettings: () -> Unit,
    onEditPlan: (planId: String) -> Unit,
    onPersonalRecords: () -> Unit,
    viewModel: PlanListViewModel = hiltViewModel(),
) {
    val strings = LocalAppStrings.current
    val plans by viewModel.plans.collectAsState()
    val managingId by viewModel.managingId.collectAsState()
    val streak by viewModel.streak.collectAsState()
    val completionCounts by viewModel.planCompletionCounts.collectAsState()
    var confirmDeleteId by remember { mutableStateOf<String?>(null) }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            ListHeader {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    BarbellIcon(modifier = Modifier.size(width = 22.dp, height = 13.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (plans.isEmpty()) strings.appName else strings.myPlans, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (streak > 1) {
                        Spacer(Modifier.width(6.dp))
                        Text("🔥$streak", fontSize = 13.sp)
                    }
                }
            }
        }

        if (plans.isEmpty()) {
            item {
                Text(
                    strings.noPlans,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                )
            }
        } else {
            items(plans.size) { index ->
                val pw = plans[index]
                val planId = pw.plan.id
                when {
                    managingId == planId -> PlanManageRow(
                        name = pw.plan.name,
                        isConfirmingDelete = confirmDeleteId == planId,
                        onMoveUp = { viewModel.movePlanUp(planId) },
                        onMoveDown = { viewModel.movePlanDown(planId) },
                        onEdit = { onEditPlan(planId) },
                        onDelete = {
                            if (confirmDeleteId == planId) {
                                viewModel.deletePlan(planId)
                                confirmDeleteId = null
                            } else {
                                confirmDeleteId = planId
                            }
                        },
                        onConfirm = {
                            viewModel.cancelManage()
                            confirmDeleteId = null
                        },
                    )
                    else -> PlanRow(
                        plan = pw,
                        exercisesLabel = strings.exercisesLabel,
                        completionCount = completionCounts[planId] ?: 0,
                        onTap = { onPlanSelected(planId) },
                        onLongPress = {
                            confirmDeleteId = null
                            viewModel.startManage(planId)
                        },
                    )
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
        item {
            Box(Modifier.fillMaxWidth(0.5f).height(1.dp).background(MaterialTheme.colors.onBackground.copy(alpha = 0.1f)))
        }
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Chip(
                onClick = onNewPlan,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.newPlan, fontSize = 13.sp) },
                colors = ChipDefaults.primaryChipColors(),
            )
        }

        item {
            CompactChip(
                onClick = onHistory,
                modifier = Modifier.fillMaxWidth(0.85f),
                label = { Text(strings.historyLink, fontSize = 12.sp) },
                colors = ChipDefaults.secondaryChipColors(),
            )
        }

        item {
            CompactChip(
                onClick = onPersonalRecords,
                modifier = Modifier.fillMaxWidth(0.85f),
                label = { Text(strings.personalRecordsLink, fontSize = 12.sp) },
                colors = ChipDefaults.secondaryChipColors(),
            )
        }

        item {
            CompactChip(
                onClick = onAppSettings,
                modifier = Modifier.fillMaxWidth(0.85f),
                label = { Text("⚙ ${strings.appSettings}", fontSize = 12.sp) },
                colors = ChipDefaults.secondaryChipColors(),
            )
        }
    }
}

@Composable
private fun PlanRow(
    plan: PlanWithExercises,
    exercisesLabel: String,
    completionCount: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.surface)
            .pointerInput(plan.plan.id) {
                detectTapGestures(onTap = { onTap() }, onLongPress = { onLongPress() })
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Red accent bar (full height of card)
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(MaterialTheme.colors.primary, MaterialTheme.colors.primary.copy(alpha = 0.3f))
                    )
                ),
        )
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
        ) {
            Text(
                plan.plan.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    "${plan.exercises.size} $exercisesLabel",
                    fontSize = 10.sp,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.45f),
                )
                if (completionCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colors.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            "🔥 $completionCount",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colors.primary,
                        )
                    }
                }
            }
        }
        Text(
            "›",
            fontSize = 18.sp,
            color = MaterialTheme.colors.primary.copy(alpha = 0.4f),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

@Composable
private fun PlanManageRow(
    name: String,
    isConfirmingDelete: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colors.secondaryVariant)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Button(onClick = onMoveUp, modifier = Modifier.size(30.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↑", fontSize = 13.sp) }
        Button(onClick = onMoveDown, modifier = Modifier.size(30.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("↓", fontSize = 13.sp) }
        Text(name, fontSize = 10.sp, color = MaterialTheme.colors.onSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Button(onClick = onEdit, modifier = Modifier.size(30.dp), colors = ButtonDefaults.secondaryButtonColors()) { Text("✏", fontSize = 11.sp) }
        Button(onClick = onDelete, modifier = Modifier.size(30.dp), colors = if (isConfirmingDelete) ButtonDefaults.primaryButtonColors() else ButtonDefaults.secondaryButtonColors()) { Text(if (isConfirmingDelete) "!" else "🗑", fontSize = 11.sp) }
        Button(onClick = onConfirm, modifier = Modifier.size(30.dp), colors = ButtonDefaults.primaryButtonColors()) { Text("✓", fontSize = 12.sp) }
    }
}
