package com.technogym.wear.presentation.navigation

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.technogym.wear.presentation.exercise.*
import com.technogym.wear.presentation.planlist.PlanListScreen

@Composable
fun NavGraph() {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(navController = navController, startDestination = "plans") {
        composable("plans") {
            PlanListScreen(onPlanSelected = { planId -> navController.navigate("exercise/$planId") })
        }
        composable(
            route = "exercise/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType }),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val viewModel: ExerciseViewModel = hiltViewModel()

            LaunchedEffect(planId) { viewModel.loadPlan(planId) }

            val exercises by viewModel.exercises.collectAsState()
            val currentIndex by viewModel.currentIndex.collectAsState()
            val restSecondsLeft by viewModel.restSecondsLeft.collectAsState()
            val currentExercise = exercises.getOrNull(currentIndex)

            var currentSet by rememberSaveable { mutableIntStateOf(1) }

            LaunchedEffect(currentIndex) {
                currentSet = 1
                viewModel.startCurrentExercise()
            }

            when {
                restSecondsLeft != null -> {
                    RestTimerScreen(
                        secondsLeft = restSecondsLeft!!,
                        onSkip = { viewModel.startRestTimer(0) },
                    )
                }
                currentExercise == null -> return@composable
                currentExercise.type == "strength" -> {
                    StrengthScreen(
                        exerciseName = currentExercise.name,
                        currentSet = currentSet,
                        totalSets = currentExercise.sets ?: 1,
                        repsPerSet = currentExercise.repsPerSet ?: 0,
                        weightKg = currentExercise.weightKg ?: 0f,
                        onSetCompleted = {
                            if (currentSet < (currentExercise.sets ?: 1)) {
                                viewModel.startRestTimer(currentExercise.restSeconds ?: 60)
                                currentSet++
                            } else if (!viewModel.isLastExercise()) {
                                viewModel.nextExercise()
                            } else {
                                navController.popBackStack()
                            }
                        },
                        onWeightChanged = { newWeight ->
                            viewModel.saveWeightChange(currentExercise.id, newWeight)
                        },
                    )
                }
                else -> {
                    CardioScreen(
                        exerciseName = currentExercise.name,
                        elapsedSeconds = 0,
                        targetDurationSeconds = currentExercise.durationSeconds ?: 600,
                        heartRateBpm = null,
                        distanceMeters = null,
                        speedKmh = null,
                        onFinish = {
                            if (!viewModel.isLastExercise()) viewModel.nextExercise()
                            else navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}
