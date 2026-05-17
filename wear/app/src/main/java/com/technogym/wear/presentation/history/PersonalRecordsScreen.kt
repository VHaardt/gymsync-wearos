package com.technogym.wear.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import com.technogym.wear.data.model.PersonalRecordEntity
import com.technogym.wear.presentation.theme.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PersonalRecordsScreen(
    viewModel: PersonalRecordsViewModel = hiltViewModel(),
) {
    val strings = LocalAppStrings.current
    val records by viewModel.records.collectAsState()

    if (records.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Nessun record ancora.\nCompleta un allenamento!",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f),
            )
        }
        return
    }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            Text(
                strings.personalRecordsHeader,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        items(records, key = { it.exerciseId }) { record ->
            PRCard(record)
        }
    }
}

@Composable
private fun PRCard(record: PersonalRecordEntity) {
    val dateStr = remember(record.achievedAt) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.achievedAt))
    }
    val oneRMStr = remember(record.maxWeightKg, record.repsAtPR) {
        if (record.repsAtPR > 1)
            "~${(record.maxWeightKg * (1 + record.repsAtPR / 30f)).toInt()}kg 1RM"
        else null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colors.onBackground.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                record.exerciseName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(dateStr, fontSize = 10.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.4f))
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${if (record.maxWeightKg % 1f == 0f) record.maxWeightKg.toInt().toString() else record.maxWeightKg} kg",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colors.primary,
            )
            if (oneRMStr != null) {
                Text(
                    oneRMStr,
                    fontSize = 9.sp,
                    color = MaterialTheme.colors.primary.copy(alpha = 0.6f),
                )
            }
        }
    }
}
