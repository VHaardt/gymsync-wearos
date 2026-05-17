package com.technogym.wear.domain

import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ExerciseTrackerTest {

    private lateinit var exerciseClient: ExerciseClientWrapper
    private lateinit var tracker: ExerciseTracker

    @Before
    fun setUp() {
        exerciseClient = mockk(relaxed = true)
        coEvery { exerciseClient.startExercise(any()) } just Runs
        coEvery { exerciseClient.endExercise() } just Runs
        tracker = ExerciseTracker(exerciseClient)
    }

    @Test
    fun `prima chiamata avvia ExerciseClient con il tipo corretto`() = runTest {
        tracker.startOrContinue("RUNNING")
        coVerify(exactly = 1) { exerciseClient.startExercise(any()) }
    }

    @Test
    fun `stesso exerciseType non riavvia il client`() = runTest {
        tracker.startOrContinue("RUNNING")
        tracker.startOrContinue("RUNNING")
        coVerify(exactly = 1) { exerciseClient.startExercise(any()) }
        coVerify(exactly = 1) { exerciseClient.endExercise() }
    }

    @Test
    fun `tipo diverso ferma la sessione corrente e ne avvia una nuova`() = runTest {
        tracker.startOrContinue("RUNNING")
        tracker.startOrContinue("STRENGTH_TRAINING")
        coVerify(exactly = 2) { exerciseClient.endExercise() }
        coVerify(exactly = 2) { exerciseClient.startExercise(any()) }
    }

    @Test
    fun `stop ferma la sessione e resetta il tipo corrente`() = runTest {
        tracker.startOrContinue("RUNNING")
        tracker.stop()
        coVerify(exactly = 2) { exerciseClient.endExercise() }
        tracker.startOrContinue("RUNNING")
        coVerify(exactly = 3) { exerciseClient.endExercise() }
        coVerify(exactly = 2) { exerciseClient.startExercise(any()) }
    }

    @Test
    fun `stop senza sessione attiva non lancia eccezioni`() = runTest {
        tracker.stop()
        coVerify(exactly = 0) { exerciseClient.endExercise() }
    }
}
