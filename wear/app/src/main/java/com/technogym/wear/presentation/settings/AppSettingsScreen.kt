package com.technogym.wear.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.*
import com.technogym.wear.presentation.theme.LocalAppStrings

@Composable
fun AppSettingsScreen(
    viewModel: AppSettingsViewModel = hiltViewModel(),
) {
    val strings = LocalAppStrings.current
    val metronome by viewModel.metronomeEnabled.collectAsState()
    val timerSound by viewModel.timerSoundEnabled.collectAsState()
    val inactivityTimeout by viewModel.inactivityTimeoutSeconds.collectAsState()
    val language by viewModel.language.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val autoTheme by viewModel.autoTheme.collectAsState()
    val themeMode = when {
        autoTheme -> "auto"
        isDark -> "dark"
        else -> "light"
    }

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            ListHeader { Text(strings.settingsHeader, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
        }

        item {
            ToggleChip(
                checked = metronome,
                onCheckedChange = { viewModel.toggleMetronome() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.metronomeLabel, fontSize = 13.sp, color = MaterialTheme.colors.onSurface) },
                toggleControl = {
                    Text(
                        if (metronome) "ON" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (metronome) MaterialTheme.colors.primary else MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
                    )
                },
            )
        }

        item {
            ToggleChip(
                checked = timerSound,
                onCheckedChange = { viewModel.toggleTimerSound() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.timerSoundLabel, fontSize = 13.sp, color = MaterialTheme.colors.onSurface) },
                toggleControl = {
                    Text(
                        if (timerSound) "ON" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (timerSound) MaterialTheme.colors.primary else MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
                    )
                },
            )
        }

        item {
            Text(
                strings.themeLabel,
                fontSize = 11.sp,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Chip(
                    onClick = { viewModel.setThemeMode("light") },
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.themeLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (themeMode == "light") MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface) },
                    colors = if (themeMode == "light") ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
                Chip(
                    onClick = { viewModel.setThemeMode("auto") },
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.themeAuto, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (themeMode == "auto") MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface) },
                    colors = if (themeMode == "auto") ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
                Chip(
                    onClick = { viewModel.setThemeMode("dark") },
                    modifier = Modifier.weight(1f),
                    label = { Text(strings.themeDark, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (themeMode == "dark") MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface) },
                    colors = if (themeMode == "dark") ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
            }
        }

        item {
            Text(
                "${strings.inactivityLabel}: ${inactivityTimeout}s",
                fontSize = 11.sp,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                CompactChip(
                    onClick = { if (inactivityTimeout > 5) viewModel.setInactivityTimeout(inactivityTimeout - 5) },
                    label = { Text("−5s", fontSize = 11.sp, color = MaterialTheme.colors.onSurface) },
                    colors = ChipDefaults.secondaryChipColors(),
                )
                CompactChip(
                    onClick = { if (inactivityTimeout < 120) viewModel.setInactivityTimeout(inactivityTimeout + 5) },
                    label = { Text("+5s", fontSize = 11.sp, color = MaterialTheme.colors.onSurface) },
                    colors = ChipDefaults.secondaryChipColors(),
                )
            }
        }

        item {
            Text(strings.languageLabel, fontSize = 11.sp, color = MaterialTheme.colors.onBackground.copy(alpha = 0.5f), modifier = Modifier.padding(top = 4.dp))
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(
                    onClick = { viewModel.setLanguage("it") },
                    modifier = Modifier.weight(1f),
                    label = { Text("IT", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (language == "it") MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface) },
                    colors = if (language == "it") ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
                Chip(
                    onClick = { viewModel.setLanguage("en") },
                    modifier = Modifier.weight(1f),
                    label = { Text("EN", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (language == "en") MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface) },
                    colors = if (language == "en") ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors(),
                )
            }
        }
    }
}
