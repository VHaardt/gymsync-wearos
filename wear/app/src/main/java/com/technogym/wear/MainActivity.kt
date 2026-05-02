package com.technogym.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.technogym.wear.presentation.navigation.NavGraph
import com.technogym.wear.service.ExerciseService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startService(Intent(this, ExerciseService::class.java))
        setContent { NavGraph() }
    }
}
