package com.technogym.wear

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.wear.ambient.AmbientLifecycleObserver
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.technogym.wear.domain.AppSettings
import com.technogym.wear.presentation.navigation.NavGraph
import com.technogym.wear.presentation.theme.EnglishStrings
import com.technogym.wear.presentation.theme.GymSyncTheme
import com.technogym.wear.presentation.theme.ItalianStrings
import com.technogym.wear.presentation.theme.LocalAppStrings
import com.technogym.wear.presentation.theme.LocalIsAmbient
import com.technogym.wear.presentation.theme.LocalMetronomeEnabled
import com.technogym.wear.service.ExerciseService
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalTime
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var appSettings: AppSettings

    private val isAmbient = mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) startExerciseService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        lifecycle.addObserver(AmbientLifecycleObserver(this, object : AmbientLifecycleObserver.AmbientLifecycleCallback {
            override fun onEnterAmbient(ambientDetails: AmbientLifecycleObserver.AmbientDetails) {
                isAmbient.value = true
            }
            override fun onExitAmbient() {
                isAmbient.value = false
            }
            override fun onUpdateAmbient() {}
        }))
        requestMissingPermissions()
        setContent {
            val isDarkFromSettings by appSettings.isDarkTheme.collectAsState()
            val autoTheme by appSettings.autoTheme.collectAsState()
            val language by appSettings.language.collectAsState()
            val metronomeEnabled by appSettings.metronomeEnabled.collectAsState()
            val strings = if (language == "en") EnglishStrings else ItalianStrings

            var currentHour by remember { mutableStateOf(LocalTime.now().hour) }
            LaunchedEffect(Unit) {
                while (true) {
                    kotlinx.coroutines.delay(60_000)
                    currentHour = LocalTime.now().hour
                }
            }

            val isDarkTheme = if (autoTheme) {
                currentHour < 6 || currentHour >= 20
            } else {
                isDarkFromSettings
            }

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalMetronomeEnabled provides metronomeEnabled,
                LocalIsAmbient provides isAmbient.value,
            ) {
                GymSyncTheme(isDark = isDarkTheme) {
                    Scaffold(
                        timeText = { TimeText() },
                        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
                    ) {
                        NavGraph()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val missing = listOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) {
            startExerciseService()
        }
    }

    private fun requestMissingPermissions() {
        val missing = listOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }

        if (missing.isEmpty()) startExerciseService() else permissionLauncher.launch(missing.toTypedArray())
    }

    private fun startExerciseService() {
        runCatching {
            startService(Intent(this, ExerciseService::class.java))
        }.onFailure { e ->
            Log.w("MainActivity", "ExerciseService start failed: ${e.message}")
        }
    }
}
