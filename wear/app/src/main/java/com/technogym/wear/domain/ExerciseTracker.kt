package com.technogym.wear.domain

import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.ExerciseConfig
import androidx.health.services.client.data.ExerciseType
import androidx.health.services.client.endExercise
import androidx.health.services.client.startExercise
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Abstraction over [ExerciseClient] exposing only the operations used by
 * [ExerciseTracker]. Accepts a plain exercise type name so the tracker
 * logic stays free of Android framework types, enabling pure JVM unit tests.
 */
interface ExerciseClientWrapper {
    suspend fun startExercise(exerciseTypeName: String)
    suspend fun endExercise()
}

/** Production implementation backed by the real Health Services [ExerciseClient]. */
class HealthExerciseClientWrapper @Inject constructor(
    private val client: ExerciseClient,
) : ExerciseClientWrapper {

    override suspend fun startExercise(exerciseTypeName: String) {
        val config = buildConfig(exerciseTypeName)
        client.startExercise(config)
    }

    override suspend fun endExercise() {
        client.endExercise()
    }

    private fun buildConfig(exerciseTypeName: String): ExerciseConfig {
        val exerciseType = exerciseTypeFromString(exerciseTypeName)
        val cardioTypes = setOf(ExerciseType.RUNNING, ExerciseType.BIKING, ExerciseType.ELLIPTICAL)
        val dataTypes = buildSet {
            add(DataType.HEART_RATE_BPM)
            add(DataType.CALORIES_TOTAL)
            if (exerciseType in cardioTypes) {
                add(DataType.DISTANCE_TOTAL)
                add(DataType.SPEED)
            }
        }
        return ExerciseConfig.builder(exerciseType)
            .setDataTypes(dataTypes)
            .setIsAutoPauseAndResumeEnabled(false)
            .build()
    }

    private fun exerciseTypeFromString(type: String): ExerciseType = when (type) {
        "RUNNING" -> ExerciseType.RUNNING
        "BIKING" -> ExerciseType.BIKING
        "STRENGTH_TRAINING" -> ExerciseType.STRENGTH_TRAINING
        "HIGH_INTENSITY_INTERVAL_TRAINING" -> ExerciseType.HIGH_INTENSITY_INTERVAL_TRAINING
        "YOGA" -> ExerciseType.YOGA
        "ELLIPTICAL" -> ExerciseType.ELLIPTICAL
        else -> ExerciseType.UNKNOWN
    }
}

/**
 * Tracks the current exercise session.
 *
 * Guarantees:
 * - Same exercise type → no restart (idempotent)
 * - Different exercise type → stop current, start new
 * - stop() with no active session → no-op, no exception
 */
@Singleton
class ExerciseTracker @Inject constructor(
    private val exerciseClient: ExerciseClientWrapper,
) {
    private val mutex = Mutex()
    private var currentType: String? = null

    suspend fun startOrContinue(exerciseTypeName: String) = mutex.withLock {
        if (currentType == exerciseTypeName) return@withLock
        // End any running exercise (current session or stale from a previous app session)
        runCatching { exerciseClient.endExercise() }
        exerciseClient.startExercise(exerciseTypeName)
        currentType = exerciseTypeName
    }

    suspend fun stop() = mutex.withLock {
        if (currentType == null) return@withLock
        exerciseClient.endExercise()
        currentType = null
    }
}
