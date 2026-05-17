package com.technogym.wear.presentation.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import com.technogym.wear.data.model.WorkoutSessionEntity
import com.technogym.wear.presentation.theme.AppStrings
import com.technogym.wear.presentation.theme.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val sessions by viewModel.sessions.collectAsState(initial = emptyList())
    val strings = LocalAppStrings.current

    if (sessions.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center,
        ) {
            Text(strings.noHistory, fontSize = 13.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f), textAlign = TextAlign.Center)
        }
        return
    }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            Text(strings.historyHeader, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.4f), modifier = Modifier.padding(bottom = 4.dp))
        }

        if (sessions.size >= 2) {
            item {
                SparklineCard(sessions = sessions)
            }
        }

        items(sessions) { session ->
            SessionCard(session = session, strings = strings)
        }
    }
}

@Composable
private fun SparklineCard(sessions: List<WorkoutSessionEntity>) {
    val recent = sessions.take(7).reversed()
    val maxDuration = recent.maxOf { it.durationSeconds }.coerceAtLeast(1)
    val accentColor = MaterialTheme.colors.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colors.onBackground.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            modifier = Modifier.fillMaxWidth().height(36.dp),
        ) {
            val count = recent.size
            val gap = 4.dp.toPx()
            val totalGaps = gap * (count - 1)
            val barWidth = (size.width - totalGaps) / count

            recent.forEachIndexed { i, session ->
                val barHeight = (session.durationSeconds.toFloat() / maxDuration) * size.height
                val x = i * (barWidth + gap)
                val y = size.height - barHeight
                val isLast = i == count - 1
                drawRoundRect(
                    color = if (isLast) accentColor else accentColor.copy(alpha = 0.45f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        val strings = LocalAppStrings.current
        Text(
            "${strings.recentWorkoutsLabel} ${recent.size} ${strings.workoutsLabel}",
            fontSize = 9.sp,
            color = MaterialTheme.colors.onBackground.copy(alpha = 0.35f),
        )
    }
}

@Composable
private fun SessionCard(session: WorkoutSessionEntity, strings: AppStrings) {
    val dateStr = remember(session.completedAt) {
        SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(Date(session.completedAt))
    }
    val durationStr = remember(session.durationSeconds) {
        val m = session.durationSeconds / 60
        val s = session.durationSeconds % 60
        if (s == 0) "${m}m" else "${m}m ${s}s"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colors.onBackground.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(session.planName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colors.primary)
        Spacer(Modifier.height(2.dp))
        Text(dateStr, fontSize = 11.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f))
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(durationStr, fontSize = 11.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f))
            if (session.totalSets > 0) {
                Text("${session.totalSets} ${strings.setsLabel}", fontSize = 11.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f))
            }
        }
        if (session.avgHeartRate != null || session.totalCalories != null) {
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                session.avgHeartRate?.let { Text("♥ $it bpm", fontSize = 11.sp, color = MaterialTheme.colors.primary.copy(alpha = 0.8f)) }
                session.totalCalories?.let { Text("${it.toInt()} kcal", fontSize = 11.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.6f)) }
            }
        }
    }
}
