package com.technogym.wear.presentation.navigation

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager
import com.technogym.wear.presentation.theme.LocalAppStrings
import kotlinx.coroutines.delay
import android.os.VibrationEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.technogym.wear.presentation.exercise.*
import com.technogym.wear.presentation.history.PersonalRecordsScreen
import com.technogym.wear.presentation.planlist.AddExerciseScreen
import com.technogym.wear.presentation.planlist.CreatePlanScreen
import com.technogym.wear.presentation.planlist.CreatePlanViewModel
import com.technogym.wear.presentation.planlist.PlanListScreen
import com.technogym.wear.presentation.settings.AppSettingsViewModel

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val navController = rememberSwipeDismissableNavController()
    var isAuthenticated by remember {
        val firebaseAuthed = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null
        val skipped = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
            .getBoolean("skip_auth", false)
        mutableStateOf(firebaseAuthed || skipped)
    }

    if (!isAuthenticated) {
        com.technogym.wear.presentation.auth.SignInScreen(onSignedIn = { isAuthenticated = true })
        return
    }

    SwipeDismissableNavHost(navController = navController, startDestination = "plans") {

        composable("plans") { backStack ->
            val settingsVm: AppSettingsViewModel = hiltViewModel(backStack)
            val plansTimeout by settingsVm.inactivityTimeoutSeconds.collectAsState()
            InactivityDimOverlay(timeoutSeconds = plansTimeout) {
                PlanListScreen(
                    onPlanSelected = { planId -> navController.navigate("exercise_list/$planId") },
                    onNewPlan = { navController.navigate("create_plan") },
                    onHistory = { navController.navigate("history") },
                    onAppSettings = { navController.navigate("app_settings") },
                    onEditPlan = { planId -> navController.navigate("edit_plan/$planId") },
                    onPersonalRecords = { navController.navigate("personal_records") },
                )
            }
        }

        composable("history") {
            com.technogym.wear.presentation.history.HistoryScreen()
        }

        composable("personal_records") {
            PersonalRecordsScreen()
        }

        composable("app_settings") {
            com.technogym.wear.presentation.settings.AppSettingsScreen()
        }

        composable("create_plan") { backStack ->
            val vm: CreatePlanViewModel = hiltViewModel(backStack)
            CreatePlanScreen(
                viewModel = vm,
                onAddExercise = { navController.navigate("add_exercise") },
                onSaved = { navController.popBackStack() },
            )
        }

        composable("add_exercise") { backStack ->
            val parentEntry = remember(backStack) { navController.getBackStackEntry("create_plan") }
            val vm: CreatePlanViewModel = hiltViewModel(parentEntry)
            AddExerciseScreen(
                viewModel = vm,
                onAdded = { navController.popBackStack() },
            )
        }

        composable(
            route = "edit_plan/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType }),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val vm: CreatePlanViewModel = hiltViewModel(backStack)
            LaunchedEffect(planId) { vm.loadExistingPlan(planId) }
            CreatePlanScreen(
                viewModel = vm,
                onAddExercise = { navController.navigate("add_exercise_edit") },
                onSaved = { navController.popBackStack() },
            )
        }

        composable("add_exercise_edit") { backStack ->
            val parentEntry = remember(backStack) { navController.getBackStackEntry("edit_plan/{planId}") }
            val vm: CreatePlanViewModel = hiltViewModel(parentEntry)
            AddExerciseScreen(
                viewModel = vm,
                onAdded = { navController.popBackStack() },
            )
        }

        // ── Exercise list (owns the ViewModel for the whole workout session) ──
        composable(
            route = "exercise_list/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType }),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val viewModel: ExerciseViewModel = hiltViewModel(backStack)

            LaunchedEffect(planId) {
                viewModel.loadPlan(planId)
                viewModel.startSession(planId)
            }

            val exercises by viewModel.exercises.collectAsState()
            val completedIds by viewModel.completedExerciseIds.collectAsState()
            val reorderingId by viewModel.reorderingId.collectAsState()
            val listTimeout by viewModel.inactivityTimeoutSeconds.collectAsState()
            val sessionStartMs by viewModel.sessionStartTimeMs.collectAsState()

            var listElapsedSeconds by remember { mutableLongStateOf(0L) }
            LaunchedEffect(sessionStartMs) {
                while (true) {
                    listElapsedSeconds = if (sessionStartMs > 0L)
                        (System.currentTimeMillis() - sessionStartMs) / 1_000L
                    else 0L
                    delay(1_000L)
                }
            }

            val listDimContent: @Composable () -> Unit = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "%02d:%02d".format(
                            (listElapsedSeconds / 60) / 60,
                            (listElapsedSeconds / 60) % 60,
                        ),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${completedIds.size} / ${exercises.size}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.45f),
                    )
                }
            }
            InactivityDimOverlay(timeoutSeconds = listTimeout, dimContent = listDimContent) {
            ExerciseListScreen(
                exercises = exercises,
                completedIds = completedIds,
                reorderingId = reorderingId,
                elapsedSeconds = listElapsedSeconds,
                onExerciseSelected = { exercise ->
                    navController.navigate("exercise_detail/$planId/${exercise.id}")
                },
                onStartReorder = { viewModel.startReorder(it) },
                onCancelReorder = { viewModel.cancelReorder() },
                onMoveUp = { viewModel.moveUp(it) },
                onMoveDown = { viewModel.moveDown(it) },
                onFinishWorkout = {
                    viewModel.finishSession()
                    navController.navigate("workout_summary/$planId")
                },
                onCancelWorkout = { navController.popBackStack("plans", false) },
            )
            }
        }

        // ── Single exercise execution ──
        composable(
            route = "exercise_detail/{planId}/{exerciseId}",
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("exerciseId") { type = NavType.StringType },
            ),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val exerciseId = backStack.arguments?.getString("exerciseId") ?: return@composable
            val parentEntry = remember(backStack) {
                navController.getBackStackEntry("exercise_list/{planId}")
            }
            val viewModel: ExerciseViewModel = hiltViewModel(parentEntry)

            val exercises by viewModel.exercises.collectAsState()
            val exercise = exercises.find { it.id == exerciseId }

            // Navigate back if list is loaded but exercise is missing
            LaunchedEffect(exercises) {
                if (exercises.isNotEmpty() && exercise == null) navController.popBackStack()
            }
            if (exercise == null) return@composable

            val restSecondsLeft by viewModel.restSecondsLeft.collectAsState()
            val restTotalSeconds by viewModel.restTotalSeconds.collectAsState()
            val timerSoundEnabled by viewModel.timerSoundEnabled.collectAsState()
            val exerciseTimeout by viewModel.inactivityTimeoutSeconds.collectAsState()
            val sessionStartMs by viewModel.sessionStartTimeMs.collectAsState()
            val currentSet by viewModel.currentSet.collectAsState()
            val setCompletedGuard by viewModel.setCompletedGuard.collectAsState()
            val elapsedSeconds by viewModel.exerciseElapsedSeconds.collectAsState()
            val isExerciseTimerRunning by viewModel.isExerciseTimerRunning.collectAsState()
            val strings = LocalAppStrings.current

            val vibrator = LocalContext.current.getSystemService(android.os.Vibrator::class.java)
            val targetDuration = exercise.durationSeconds ?: 600
            val totalSets = when (exercise.type) {
                "isometric" -> 2
                else -> exercise.sets ?: 1
            }
            val restDurationSeconds = when (exercise.type) {
                "isometric" -> 30
                else -> exercise.restSeconds ?: 60
            }
            var sessionElapsedSeconds by remember { mutableLongStateOf(0L) }

            LaunchedEffect(sessionStartMs) {
                while (true) {
                    sessionElapsedSeconds = if (sessionStartMs > 0L) {
                        (System.currentTimeMillis() - sessionStartMs) / 1_000L
                    } else {
                        0L
                    }
                    delay(1_000L)
                }
            }

            LaunchedEffect(exerciseId) {
                viewModel.startExercise(
                    exerciseType = exercise.exerciseType,
                    exerciseId = exerciseId,
                    autoStartTimedExercise = exercise.type == "cardio",
                    targetDurationSeconds = targetDuration,
                )
            }

            // 3-2-1 countdown pulses
            LaunchedEffect(restSecondsLeft) {
                when (restSecondsLeft) {
                    3, 2, 1 -> vibrator?.vibrate(
                        VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                }
            }

            // Triple buzz + optional tone when rest ends
            LaunchedEffect(exerciseId) {
                viewModel.restEndedEvent.collect {
                    vibrator?.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 300, 100, 300, 100, 300), -1)
                    )
                    if (timerSoundEnabled) {
                        val tg = ToneGenerator(AudioManager.STREAM_ALARM, 80)
                        try {
                            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 600)
                            kotlinx.coroutines.delay(700)
                        } catch (_: Exception) {
                        } finally {
                            tg.release()
                        }
                    }
                }
            }

            // Countdown vibration for last 3 seconds of cardio/isometric exercises
            LaunchedEffect(elapsedSeconds) {
                if (exercise.type != "strength" && restSecondsLeft == null && isExerciseTimerRunning) {
                    val remaining = (targetDuration - elapsedSeconds).coerceAtLeast(0)
                    when (remaining) {
                        3, 2, 1 -> vibrator?.vibrate(
                            VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    }
                }
            }

            val exerciseDimContent: @Composable () -> Unit = {
                when {
                    restSecondsLeft != null -> {
                        val restProgress = if (restTotalSeconds > 0)
                            restSecondsLeft!!.toFloat() / restTotalSeconds.toFloat()
                        else 0f
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                progress = restProgress,
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                startAngle = 270f,
                                endAngle = 270f,
                                indicatorColor = Color.White.copy(alpha = 0.5f),
                                trackColor = Color.White.copy(alpha = 0.08f),
                                strokeWidth = 6.dp,
                            )
                            Text(
                                text = "${restSecondsLeft!!}",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                    exercise.type == "strength" -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "SERIE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.3f),
                                letterSpacing = 2.sp,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$currentSet / $totalSets",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                    else -> {
                        val dimRemaining = (targetDuration - elapsedSeconds).coerceAtLeast(0)
                        val dimMins = dimRemaining / 60
                        val dimSecs = dimRemaining % 60
                        Text(
                            text = "%02d:%02d".format(dimMins, dimSecs),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }
            }

            fun finishExercise(allSetsCompleted: Boolean = false) {
                viewModel.stopExerciseTimer(resetElapsed = true)
                viewModel.markExerciseDone(exerciseId, allSetsCompleted)
                if (viewModel.areAllDone()) {
                    viewModel.finishSession()
                    navController.popBackStack()
                    navController.navigate("workout_summary/$planId")
                } else {
                    navController.popBackStack()
                }
            }

            fun handleStrengthSetCompleted() {
                if (!viewModel.tryActivateSetCompletedGuard()) return
                viewModel.logCompletedSet(exerciseId, currentSet, exercise.weightKg ?: 0f)
                if (currentSet < totalSets) {
                    viewModel.startRestTimer(restDurationSeconds)
                    viewModel.advanceToNextSet()
                } else {
                    finishExercise(allSetsCompleted = true)
                }
            }

            fun handleIsometricPrimaryAction() {
                when {
                    restSecondsLeft != null -> viewModel.startRestTimer(0)
                    isExerciseTimerRunning -> {
                        if (!viewModel.tryActivateSetCompletedGuard()) return
                        viewModel.stopExerciseTimer()
                        viewModel.logCompletedSet(exerciseId, currentSet, 0f)
                        if (currentSet < totalSets) {
                            viewModel.startRestTimer(restDurationSeconds)
                            viewModel.advanceToNextSet()
                        } else {
                            finishExercise(allSetsCompleted = true)
                        }
                    }
                    else -> viewModel.startExerciseTimer(targetDuration)
                }
            }

            LaunchedEffect(exercise.type, elapsedSeconds, isExerciseTimerRunning, restSecondsLeft, currentSet) {
                if (exercise.type == "isometric" &&
                    restSecondsLeft == null &&
                    !isExerciseTimerRunning &&
                    elapsedSeconds >= targetDuration &&
                    !setCompletedGuard
                ) {
                    if (!viewModel.tryActivateSetCompletedGuard()) return@LaunchedEffect
                    viewModel.logCompletedSet(exerciseId, currentSet, 0f)
                    if (currentSet < totalSets) {
                        viewModel.startRestTimer(restDurationSeconds)
                        viewModel.advanceToNextSet()
                    } else {
                        finishExercise(allSetsCompleted = true)
                    }
                }
            }

            val stemFocus = remember { FocusRequester() }
            LaunchedEffect(exerciseId) { stemFocus.requestFocus() }

            InactivityDimOverlay(
                timeoutSeconds = exerciseTimeout,
                dimContent = exerciseDimContent,
            ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(stemFocus)
                    .focusable()
                    .onKeyEvent { event ->
                        when (
                            resolveStemButtonAction(
                                isKeyUp = event.type == KeyEventType.KeyUp,
                                keyCode = event.nativeKeyEvent.keyCode,
                                hasActiveRest = restSecondsLeft != null,
                                exerciseType = exercise.type,
                            )
                        ) {
                            StemButtonAction.SKIP_REST -> {
                                viewModel.startRestTimer(0)
                                true
                            }
                            StemButtonAction.COMPLETE_STRENGTH_SET -> {
                                handleStrengthSetCompleted()
                                true
                            }
                            StemButtonAction.HANDLE_ISOMETRIC_PRIMARY_ACTION -> {
                                handleIsometricPrimaryAction()
                                true
                            }
                            StemButtonAction.FINISH_EXERCISE -> {
                                finishExercise()
                                true
                            }
                            null -> false
                        }
                    }
            ) {
            when {
                restSecondsLeft != null -> RestTimerScreen(
                    workoutElapsedSeconds = sessionElapsedSeconds,
                    secondsLeft = restSecondsLeft!!,
                    totalSeconds = restTotalSeconds,
                    onSkip = { viewModel.startRestTimer(0) },
                )
                exercise.type == "strength" -> StrengthScreen(
                    exerciseName = exercise.name,
                    workoutElapsedSeconds = sessionElapsedSeconds,
                    currentSet = currentSet,
                    totalSets = totalSets,
                    repsPerSet = exercise.repsPerSet ?: 0,
                    weightKg = exercise.weightKg ?: 0f,
                    onSetCompleted = ::handleStrengthSetCompleted,
                    onOpenSettings = {
                        navController.navigate("exercise_settings/$planId/$exerciseId")
                    },
                )
                else -> {
                    val heartRateBpm by viewModel.heartRateBpm.collectAsState()
                    val distanceMeters by viewModel.distanceMeters.collectAsState()
                    val speedKmh by viewModel.speedKmh.collectAsState()

                    CardioScreen(
                        exerciseName = exercise.name,
                        workoutElapsedSeconds = sessionElapsedSeconds,
                        elapsedSeconds = elapsedSeconds,
                        targetDurationSeconds = targetDuration,
                        heartRateBpm = heartRateBpm,
                        distanceMeters = distanceMeters,
                        speedKmh = speedKmh,
                        currentSet = if (exercise.type == "isometric") currentSet else null,
                        totalSets = if (exercise.type == "isometric") totalSets else null,
                        isTimerRunning = isExerciseTimerRunning,
                        primaryActionLabel = when {
                            exercise.type == "isometric" && !isExerciseTimerRunning -> strings.startTimer
                            else -> strings.finishExercise
                        },
                        onPrimaryAction = {
                            if (exercise.type == "isometric") {
                                handleIsometricPrimaryAction()
                            } else {
                                finishExercise()
                            }
                        },
                        onOpenSettings = {
                            navController.navigate("exercise_settings/$planId/$exerciseId")
                        },
                    )
                }
            }
            } // Box
            }
        }

        // ── Per-exercise settings ──
        composable(
            route = "exercise_settings/{planId}/{exerciseId}",
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("exerciseId") { type = NavType.StringType },
            ),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val exerciseId = backStack.arguments?.getString("exerciseId") ?: return@composable
            val parentEntry = remember(backStack) {
                navController.getBackStackEntry("exercise_list/{planId}")
            }
            val viewModel: ExerciseViewModel = hiltViewModel(parentEntry)

            val exercises by viewModel.exercises.collectAsState()
            val exercise = exercises.find { it.id == exerciseId }

            LaunchedEffect(exercises) {
                if (exercises.isNotEmpty() && exercise == null) navController.popBackStack()
            }
            if (exercise == null) return@composable

            ExerciseSettingsScreen(
                exercise = exercise,
                onWeightChanged = { viewModel.saveWeightChange(exerciseId, it) },
                onRepsChanged = { viewModel.saveRepsChange(exerciseId, it) },
                onSetsChanged = { viewModel.saveSetsChange(exerciseId, it) },
                onRestChanged = { viewModel.saveRestSecondsChange(exerciseId, it) },
                onDurationChanged = { viewModel.saveDurationChange(exerciseId, it) },
            )
        }

        // ── Workout summary ──
        composable(
            route = "workout_summary/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType }),
        ) { backStack ->
            val planId = backStack.arguments?.getString("planId") ?: return@composable
            val parentEntry = remember(backStack) {
                navController.getBackStackEntry("exercise_list/{planId}")
            }
            val viewModel: ExerciseViewModel = hiltViewModel(parentEntry)

            val completedIds by viewModel.completedExerciseIds.collectAsState()
            val totalSets by viewModel.totalSetsCompleted.collectAsState()
            val exercises by viewModel.exercises.collectAsState()
            val avgHeartRate by viewModel.avgHeartRate.collectAsState()
            val totalCalories by viewModel.caloriesKcal.collectAsState()
            val newPRs by viewModel.newPRsThisWorkout.collectAsState()
            val progressionHints by viewModel.progressionHints.collectAsState()

            WorkoutSummaryScreen(
                exercisesCompleted = completedIds.size,
                totalExercises = exercises.size,
                totalSets = totalSets,
                avgHeartRate = avgHeartRate,
                totalCalories = totalCalories,
                newPRs = newPRs,
                progressionHints = progressionHints,
                onClose = { navController.popBackStack("plans", false) },
            )
        }
    }
}
