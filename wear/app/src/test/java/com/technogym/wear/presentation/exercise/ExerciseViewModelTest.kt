package com.technogym.wear.presentation.exercise

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.technogym.wear.data.local.PersonalRecordDao
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.local.WorkoutSessionDao
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PlanEntity
import com.technogym.wear.data.model.PlanWithExercises
import com.technogym.wear.data.remote.FirestoreRepository
import com.technogym.wear.domain.AppSettings
import com.technogym.wear.domain.BiometricStateHolder
import com.technogym.wear.domain.ExerciseTracker
import com.technogym.wear.domain.RestTimer
import com.technogym.wear.domain.StreakManager
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseViewModelTest {

    @get:Rule val instantTaskRule = InstantTaskExecutorRule()
    private val dispatcher = UnconfinedTestDispatcher()

    private lateinit var planDao: PlanDao
    private lateinit var context: Context
    private lateinit var workoutSessionDao: WorkoutSessionDao
    private lateinit var personalRecordDao: PersonalRecordDao
    private lateinit var tracker: ExerciseTracker
    private lateinit var restTimer: RestTimer
    private lateinit var firestoreRepo: FirestoreRepository
    private lateinit var streakManager: StreakManager
    private lateinit var appSettings: AppSettings
    private lateinit var biometricStateHolder: BiometricStateHolder
    private lateinit var viewModel: ExerciseViewModel

    private val ex1 = ExerciseEntity(
        id = "ex1", planId = "plan1", name = "Curl", type = "strength",
        exerciseType = "STRENGTH_TRAINING", order = 0,
        sets = 3, repsPerSet = 8, weightKg = 10f, restSeconds = 60,
        durationSeconds = null, targetDistanceMeters = null, targetSpeedKmh = null,
    )
    private val ex2 = ExerciseEntity(
        id = "ex2", planId = "plan1", name = "Corsa", type = "cardio",
        exerciseType = "RUNNING", order = 1,
        durationSeconds = 600, targetDistanceMeters = 1000f, targetSpeedKmh = null,
        sets = null, repsPerSet = null, weightKg = null, restSeconds = null,
    )
    private val planWith2 = PlanWithExercises(
        plan = PlanEntity(id = "plan1", name = "Piano A", createdAt = 0L),
        exercises = listOf(ex1, ex2),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        context = mockk(relaxed = true)
        planDao = mockk()
        workoutSessionDao = mockk(relaxed = true)
        personalRecordDao = mockk(relaxed = true)
        tracker = mockk(relaxed = true)
        restTimer = mockk()
        firestoreRepo = mockk(relaxed = true)
        streakManager = mockk(relaxed = true)
        appSettings = mockk(relaxed = true)
        biometricStateHolder = BiometricStateHolder()
        coEvery { planDao.getPlanWithExercises("plan1") } returns planWith2
        coEvery { planDao.swapExerciseOrders(any(), any(), any(), any()) } just Runs
        coEvery { planDao.updateExercise(any()) } just Runs
        every { appSettings.timerSoundEnabled } returns MutableStateFlow(true)
        every { appSettings.inactivityTimeoutSeconds } returns MutableStateFlow(30)
        every { appSettings.incrementConsecutiveCompletions(any()) } just Runs
        every { appSettings.getConsecutiveCompletions(any()) } returns 0
        every { appSettings.resetConsecutiveCompletions(any()) } just Runs
        every { appSettings.setLastWorkout(any(), any()) } just Runs
        viewModel = ExerciseViewModel(
            context = context,
            planDao = planDao,
            workoutSessionDao = workoutSessionDao,
            personalRecordDao = personalRecordDao,
            tracker = tracker,
            restTimer = restTimer,
            firestoreRepo = firestoreRepo,
            streakManager = streakManager,
            appSettings = appSettings,
            biometricStateHolder = biometricStateHolder,
        )
    }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    // ── loadPlan ──

    @Test
    fun `loadPlan carica gli esercizi ordinati per order`() = runTest {
        viewModel.loadPlan("plan1")
        assertEquals(2, viewModel.exercises.value.size)
        assertEquals("ex1", viewModel.exercises.value[0].id)
        assertEquals("ex2", viewModel.exercises.value[1].id)
    }

    @Test
    fun `loadPlan con lista invertita riordina correttamente`() = runTest {
        coEvery { planDao.getPlanWithExercises("plan1") } returns planWith2.copy(
            exercises = listOf(ex2.copy(order = 0), ex1.copy(order = 1))
        )
        viewModel.loadPlan("plan1")
        assertEquals("ex2", viewModel.exercises.value[0].id)
        assertEquals("ex1", viewModel.exercises.value[1].id)
    }

    // ── markExerciseDone / areAllDone ──

    @Test
    fun `markExerciseDone aggiunge id al set dei completati`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.markExerciseDone("ex1")
        assertTrue(viewModel.completedExerciseIds.value.contains("ex1"))
    }

    @Test
    fun `areAllDone restituisce false se non tutti completati`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.markExerciseDone("ex1")
        assertFalse(viewModel.areAllDone())
    }

    @Test
    fun `areAllDone restituisce true quando tutti gli esercizi sono completati`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.markExerciseDone("ex1")
        viewModel.markExerciseDone("ex2")
        assertTrue(viewModel.areAllDone())
    }

    @Test
    fun `areAllDone restituisce false con lista vuota`() = runTest {
        assertFalse(viewModel.areAllDone())
    }

    // ── startRestTimer ──

    @Test
    fun `startRestTimer emette il countdown dal RestTimer`() = runTest {
        every { restTimer.start(3) } returns flowOf(3, 2, 1, 0)
        var restEnded = false
        val collectJob: Job = backgroundScope.launch(dispatcher) {
            viewModel.restEndedEvent.collect {
                restEnded = true
            }
        }
        advanceUntilIdle()

        viewModel.startRestTimer(3)

        advanceUntilIdle()

        verify(exactly = 1) { restTimer.start(3) }
        assertEquals(3, viewModel.restTotalSeconds.value)
        assertTrue(restEnded)
        assertNull(viewModel.restSecondsLeft.value)
        collectJob.cancel()
    }

    @Test
    fun `startRestTimer imposta restSecondsLeft a null al termine`() = runTest {
        every { restTimer.start(1) } returns flowOf(1, 0)
        viewModel.startRestTimer(1)
        assertNull(viewModel.restSecondsLeft.value)
    }

    // ── startExercise ──

    @Test
    fun `startExercise delega al tracker`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.startExercise("STRENGTH_TRAINING")
        coVerify { tracker.startOrContinue("STRENGTH_TRAINING") }
    }

    @Test
    fun `startExercise resetta restSecondsLeft`() = runTest {
        every { restTimer.start(60) } returns flowOf(60)
        viewModel.startRestTimer(60)
        viewModel.startExercise("RUNNING")
        assertNull(viewModel.restSecondsLeft.value)
    }

    @Test
    fun `tryActivateSetCompletedGuard restituisce true solo la prima volta`() = runTest {
        assertTrue(viewModel.tryActivateSetCompletedGuard())
        assertFalse(viewModel.tryActivateSetCompletedGuard())
        assertTrue(viewModel.setCompletedGuard.value)
    }

    // ── reordering ──

    @Test
    fun `startReorder imposta reorderingId`() = runTest {
        viewModel.startReorder("ex1")
        assertEquals("ex1", viewModel.reorderingId.value)
    }

    @Test
    fun `cancelReorder azzera reorderingId`() = runTest {
        viewModel.startReorder("ex1")
        viewModel.cancelReorder()
        assertNull(viewModel.reorderingId.value)
    }

    @Test
    fun `moveUp chiama swapExerciseOrders con ordini scambiati`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.moveUp("ex2")
        coVerify { planDao.swapExerciseOrders("ex2", 0, "ex1", 1) }
    }

    @Test
    fun `moveUp non fa nulla per il primo esercizio`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.moveUp("ex1")
        coVerify(exactly = 0) { planDao.swapExerciseOrders(any(), any(), any(), any()) }
    }

    @Test
    fun `moveDown chiama swapExerciseOrders con ordini scambiati`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.moveDown("ex1")
        coVerify { planDao.swapExerciseOrders("ex1", 1, "ex2", 0) }
    }

    @Test
    fun `moveDown non fa nulla per l'ultimo esercizio`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.moveDown("ex2")
        coVerify(exactly = 0) { planDao.swapExerciseOrders(any(), any(), any(), any()) }
    }

    // ── biometrics / avgHeartRate ──

    @Test
    fun `avgHeartRate calcola la media dei campioni ricevuti`() = runTest {
        viewModel.loadPlan("plan1")
        biometricStateHolder.update(com.technogym.wear.service.BiometricUpdate(80.0, null, null, null))
        biometricStateHolder.update(com.technogym.wear.service.BiometricUpdate(100.0, null, null, null))
        // Give the init coroutine a chance to process
        advanceUntilIdle()
        val avg = viewModel.avgHeartRate.value
        // avg should be 90
        assertEquals(90, avg)
    }

    // ── current exercise state (RED for first refactor slice) ──

    @Test
    fun `startExercise inizializza lo stato del set per un nuovo esercizio`() = runTest {
        viewModel.loadPlan("plan1")

        viewModel.startExercise("STRENGTH_TRAINING", "ex1")

        assertEquals("ex1", viewModel.activeExerciseId.value)
        assertEquals(1, viewModel.currentSet.value)
        assertFalse(viewModel.setCompletedGuard.value)
    }

    @Test
    fun `advanceToNextSet incrementa il set corrente e resetta la guard`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.startExercise("STRENGTH_TRAINING", "ex1")
        viewModel.setSetCompletedGuard(true)

        viewModel.advanceToNextSet()

        assertEquals(2, viewModel.currentSet.value)
        assertFalse(viewModel.setCompletedGuard.value)
    }

    @Test
    fun `startExercise su un altro esercizio resetta il set corrente`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.startExercise("STRENGTH_TRAINING", "ex1")
        viewModel.advanceToNextSet()

        viewModel.startExercise("RUNNING", "ex2")

        assertEquals("ex2", viewModel.activeExerciseId.value)
        assertEquals(1, viewModel.currentSet.value)
    }

    @Test
    fun `setSetCompletedGuard evita riarmo implicito fino al cambio set`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.startExercise("STRENGTH_TRAINING", "ex1")

        viewModel.setSetCompletedGuard(true)

        assertTrue(viewModel.setCompletedGuard.value)
        viewModel.advanceToNextSet()
        assertFalse(viewModel.setCompletedGuard.value)
    }

    @Test
    fun `startExerciseTimer avvia il timer fino al target e poi si ferma`() = runTest {
        viewModel.startExerciseTimer(2)

        assertTrue(viewModel.isExerciseTimerRunning.value)
        advanceTimeBy(2_100)
        advanceUntilIdle()

        assertEquals(2, viewModel.exerciseElapsedSeconds.value)
        assertFalse(viewModel.isExerciseTimerRunning.value)
    }

    @Test
    fun `stopExerciseTimer con resetElapsed azzera il timer`() = runTest {
        viewModel.startExerciseTimer(10)
        advanceTimeBy(3_100)
        advanceUntilIdle()

        viewModel.stopExerciseTimer(resetElapsed = true)

        assertFalse(viewModel.isExerciseTimerRunning.value)
        assertEquals(0, viewModel.exerciseElapsedSeconds.value)
    }

    @Test
    fun `startExercise con auto start timed avvia il timer per cardio`() = runTest {
        viewModel.loadPlan("plan1")

        viewModel.startExercise(
            exerciseType = "RUNNING",
            exerciseId = "ex2",
            autoStartTimedExercise = true,
            targetDurationSeconds = 600,
        )

        assertTrue(viewModel.isExerciseTimerRunning.value)
        assertEquals("ex2", viewModel.activeExerciseId.value)

        viewModel.stopExerciseTimer(resetElapsed = true)
    }

    @Test
    fun `startSession resetta biometrie e media cardiaca della sessione precedente`() = runTest {
        biometricStateHolder.update(com.technogym.wear.service.BiometricUpdate(150.0, 20.0, null, null))
        advanceUntilIdle()
        assertEquals(150, viewModel.avgHeartRate.value)

        viewModel.startSession("plan1")
        advanceUntilIdle()

        assertNull(viewModel.avgHeartRate.value)
        assertNull(viewModel.heartRateBpm.value)
        assertNull(viewModel.caloriesKcal.value)
    }

    @Test
    fun `nuovi campioni dopo startSession ricomputano la media da zero`() = runTest {
        biometricStateHolder.update(com.technogym.wear.service.BiometricUpdate(150.0, null, null, null))
        advanceUntilIdle()
        viewModel.startSession("plan1")
        advanceUntilIdle()

        biometricStateHolder.update(com.technogym.wear.service.BiometricUpdate(70.0, null, null, null))
        advanceUntilIdle()

        assertEquals(70, viewModel.avgHeartRate.value)
    }

    // ── saveWeightChange ──

    @Test
    fun `saveWeightChange aggiorna il peso locale e persiste nel DAO`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.saveWeightChange("ex1", 15f)
        val updated = viewModel.exercises.value.find { it.id == "ex1" }
        assertEquals(15f, updated?.weightKg)
        coVerify { planDao.updateExercise(match { it.id == "ex1" && it.weightKg == 15f }) }
    }

    @Test
    fun `saveSetsChange aggiorna le serie e persiste nel DAO`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.saveSetsChange("ex1", 5)
        val updated = viewModel.exercises.value.find { it.id == "ex1" }
        assertEquals(5, updated?.sets)
        coVerify { planDao.updateExercise(match { it.id == "ex1" && it.sets == 5 }) }
    }

    @Test
    fun `saveRestSecondsChange aggiorna il riposo e persiste nel DAO`() = runTest {
        viewModel.loadPlan("plan1")
        viewModel.saveRestSecondsChange("ex1", 90)
        val updated = viewModel.exercises.value.find { it.id == "ex1" }
        assertEquals(90, updated?.restSeconds)
        coVerify { planDao.updateExercise(match { it.id == "ex1" && it.restSeconds == 90 }) }
    }
}
