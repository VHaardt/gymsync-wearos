package com.technogym.wear.presentation.exercise

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.wear.tiles.TileService
import com.technogym.wear.tile.GymSyncTileService
import dagger.hilt.android.qualifiers.ApplicationContext
import com.technogym.wear.data.local.PersonalRecordDao
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.local.WorkoutSessionDao
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PersonalRecordEntity
import com.technogym.wear.data.model.WorkoutSessionEntity
import com.technogym.wear.data.remote.FirestoreRepository
import com.technogym.wear.domain.AppSettings
import com.technogym.wear.domain.BiometricStateHolder
import com.technogym.wear.domain.ExerciseTracker
import com.technogym.wear.domain.RestTimer
import com.technogym.wear.domain.StreakManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgressionHint(val name: String, val currentWeightKg: Float)

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val planDao: PlanDao,
    private val workoutSessionDao: WorkoutSessionDao,
    private val personalRecordDao: PersonalRecordDao,
    private val tracker: ExerciseTracker,
    private val restTimer: RestTimer,
    private val firestoreRepo: FirestoreRepository,
    private val streakManager: StreakManager,
    private val appSettings: AppSettings,
    private val biometricStateHolder: BiometricStateHolder,
) : ViewModel() {

    private val _exercises = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    val exercises: StateFlow<List<ExerciseEntity>> = _exercises

    private val _restSecondsLeft = MutableStateFlow<Int?>(null)
    val restSecondsLeft: StateFlow<Int?> = _restSecondsLeft

    private val _restEndedEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val restEndedEvent: SharedFlow<Unit> = _restEndedEvent.asSharedFlow()

    private val _restTotalSeconds = MutableStateFlow(0)
    val restTotalSeconds: StateFlow<Int> = _restTotalSeconds

    private val _completedExerciseIds = MutableStateFlow<Set<String>>(emptySet())
    val completedExerciseIds: StateFlow<Set<String>> = _completedExerciseIds

    private val _totalSetsCompleted = MutableStateFlow(0)
    val totalSetsCompleted: StateFlow<Int> = _totalSetsCompleted

    private val _newPRsThisWorkout = MutableStateFlow(0)
    val newPRsThisWorkout: StateFlow<Int> = _newPRsThisWorkout.asStateFlow()

    private val _progressionExerciseIds = MutableStateFlow<Set<String>>(emptySet())
    val progressionHints: StateFlow<List<ProgressionHint>> = combine(
        _progressionExerciseIds,
        _exercises,
    ) { ids, exercises ->
        ids.mapNotNull { id ->
            val ex = exercises.find { it.id == id } ?: return@mapNotNull null
            val weight = ex.weightKg?.takeIf { it > 0f } ?: return@mapNotNull null
            ProgressionHint(ex.name, weight)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val timerSoundEnabled: StateFlow<Boolean> = appSettings.timerSoundEnabled
    val inactivityTimeoutSeconds: StateFlow<Int> = appSettings.inactivityTimeoutSeconds

    // Reordering
    private val _reorderingId = MutableStateFlow<String?>(null)
    val reorderingId: StateFlow<String?> = _reorderingId.asStateFlow()

    // Biometrics — sourced from injected BiometricStateHolder (lifecycle-safe singleton)
    val heartRateBpm: StateFlow<Double?> = biometricStateHolder.flow
        .map { it.heartRateBpm }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val caloriesKcal: StateFlow<Double?> = biometricStateHolder.flow
        .map { it.caloriesKcal }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val distanceMeters: StateFlow<Double?> = biometricStateHolder.flow
        .map { it.distanceMeters }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val speedKmh: StateFlow<Double?> = biometricStateHolder.flow
        .map { it.speedKmh }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Running average heart rate — uses scan for thread-safe accumulation
    private val _avgHeartRate = MutableStateFlow<Int?>(null)
    val avgHeartRate: StateFlow<Int?> = _avgHeartRate.asStateFlow()

    private val _sessionStartTimeMs = MutableStateFlow(0L)
    val sessionStartTimeMs: StateFlow<Long> = _sessionStartTimeMs.asStateFlow()

    private val _activeExerciseId = MutableStateFlow<String?>(null)
    val activeExerciseId: StateFlow<String?> = _activeExerciseId.asStateFlow()

    private val _currentSet = MutableStateFlow(1)
    val currentSet: StateFlow<Int> = _currentSet.asStateFlow()

    private val _setCompletedGuard = MutableStateFlow(false)
    val setCompletedGuard: StateFlow<Boolean> = _setCompletedGuard.asStateFlow()

    private val _exerciseElapsedSeconds = MutableStateFlow(0)
    val exerciseElapsedSeconds: StateFlow<Int> = _exerciseElapsedSeconds.asStateFlow()

    private val _isExerciseTimerRunning = MutableStateFlow(false)
    val isExerciseTimerRunning: StateFlow<Boolean> = _isExerciseTimerRunning.asStateFlow()

    private var planId: String = ""
    private var planName: String = ""
    private var sessionStartTime: Long = 0L
    private var restTimerJob: Job? = null
    private var exerciseTimerJob: Job? = null
    private var sessionId: String = ""
    private val sessionFinished = AtomicBoolean(false)
    // Accumulates CALORIES_TOTAL across exercise transitions — each endExercise+startExercise
    // resets the Health Services session counter, so we snapshot before each transition.
    private val accumulatedCalories = MutableStateFlow(0.0)
    private var heartRateSampleSum = 0.0
    private var heartRateSampleCount = 0

    init {
        viewModelScope.launch {
            heartRateBpm
                .filterNotNull()
                .collect { bpm ->
                    heartRateSampleSum += bpm
                    heartRateSampleCount += 1
                    _avgHeartRate.value = (heartRateSampleSum / heartRateSampleCount).toInt()
                }
        }
    }

    fun loadPlan(id: String) {
        planId = id
        viewModelScope.launch {
            val planWithExercises = planDao.getPlanWithExercises(id) ?: return@launch
            planName = planWithExercises.plan.name
            _exercises.value = planWithExercises.exercises.sortedBy { it.order }
        }
    }

    fun startSession(id: String) {
        sessionId = java.util.UUID.randomUUID().toString()
        sessionStartTime = System.currentTimeMillis()
        _sessionStartTimeMs.value = sessionStartTime
        biometricStateHolder.reset()
        heartRateSampleSum = 0.0
        heartRateSampleCount = 0
        _avgHeartRate.value = null
        accumulatedCalories.value = 0.0
        sessionFinished.set(false)
        val sid = sessionId
        viewModelScope.launch {
            firestoreRepo.createSession(planId = id, sessionId = sid)
        }
    }

    fun startExercise(
        exerciseType: String,
        exerciseId: String? = null,
        autoStartTimedExercise: Boolean = false,
        targetDurationSeconds: Int? = null,
    ) {
        // Snapshot calories before endExercise resets the Health Services counter.
        accumulatedCalories.update { it + (caloriesKcal.value ?: 0.0) }
        restTimerJob?.cancel()
        _restSecondsLeft.value = null
        val exerciseChanged = exerciseId != null && exerciseId != _activeExerciseId.value
        if (exerciseChanged) {
            _activeExerciseId.value = exerciseId
            _currentSet.value = 1
            _setCompletedGuard.value = false
            resetExerciseTimer()
        }
        if (exerciseChanged && autoStartTimedExercise && targetDurationSeconds != null) {
            startExerciseTimer(targetDurationSeconds)
        }
        viewModelScope.launch { tracker.startOrContinue(exerciseType) }
    }

    fun setSetCompletedGuard(value: Boolean) {
        _setCompletedGuard.value = value
    }

    fun tryActivateSetCompletedGuard(): Boolean {
        return _setCompletedGuard.compareAndSet(expect = false, update = true)
    }

    fun advanceToNextSet() {
        _currentSet.value += 1
        _setCompletedGuard.value = false
        resetExerciseTimer()
    }

    fun resetSetState(exerciseId: String) {
        _activeExerciseId.value = exerciseId
        _currentSet.value = 1
        _setCompletedGuard.value = false
        resetExerciseTimer()
    }

    fun startExerciseTimer(targetDurationSeconds: Int) {
        if (_isExerciseTimerRunning.value || targetDurationSeconds <= 0) return
        exerciseTimerJob?.cancel()
        _isExerciseTimerRunning.value = true
        exerciseTimerJob = viewModelScope.launch {
            while (_exerciseElapsedSeconds.value < targetDurationSeconds) {
                kotlinx.coroutines.delay(500L)
                val nextValue = (_exerciseElapsedSeconds.value + 1).coerceAtMost(targetDurationSeconds)
                _exerciseElapsedSeconds.value = nextValue
            }
            _isExerciseTimerRunning.value = false
        }
    }

    fun stopExerciseTimer(resetElapsed: Boolean = false) {
        exerciseTimerJob?.cancel()
        exerciseTimerJob = null
        _isExerciseTimerRunning.value = false
        if (resetElapsed) {
            _exerciseElapsedSeconds.value = 0
        }
    }

    fun resetExerciseTimer() {
        stopExerciseTimer(resetElapsed = true)
    }

    fun markExerciseDone(exerciseId: String, allSetsCompleted: Boolean = false) {
        _completedExerciseIds.value = _completedExerciseIds.value + exerciseId
        if (allSetsCompleted) {
            appSettings.incrementConsecutiveCompletions(exerciseId)
            if (appSettings.getConsecutiveCompletions(exerciseId) >= 2) {
                _progressionExerciseIds.value = _progressionExerciseIds.value + exerciseId
            }
        } else {
            appSettings.resetConsecutiveCompletions(exerciseId)
        }
    }

    fun areAllDone(): Boolean {
        val ids = _exercises.value.map { it.id }
        return ids.isNotEmpty() && _completedExerciseIds.value.containsAll(ids)
    }

    fun startRestTimer(seconds: Int) {
        _restTotalSeconds.value = seconds
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            restTimer.start(seconds).collect { remaining ->
                _restSecondsLeft.value = remaining
            }
            _restEndedEvent.tryEmit(Unit)
            _restSecondsLeft.value = null
        }
    }

    fun logCompletedSet(exerciseId: String, setNumber: Int, actualWeightKg: Float) {
        _totalSetsCompleted.value += 1
        val sid = sessionId.takeIf { it.isNotEmpty() } ?: return
        viewModelScope.launch {
            firestoreRepo.appendExerciseLog(
                sid,
                mapOf(
                    "exerciseId" to exerciseId,
                    "setNumber" to setNumber,
                    "actualWeightKg" to actualWeightKg.toDouble(),
                    "completedAt" to System.currentTimeMillis(),
                ),
            )
        }
        if (actualWeightKg > 0f) {
            viewModelScope.launch {
                val exerciseName = _exercises.value.find { it.id == exerciseId }?.name ?: exerciseId
                val existing = personalRecordDao.getForExercise(exerciseId)
                if (existing == null || actualWeightKg > existing.maxWeightKg) {
                    val repsAtPR = _exercises.value.find { it.id == exerciseId }?.repsPerSet ?: 0
                    personalRecordDao.upsert(
                        PersonalRecordEntity(
                            exerciseId = exerciseId,
                            exerciseName = exerciseName,
                            maxWeightKg = actualWeightKg,
                            achievedAt = System.currentTimeMillis(),
                            repsAtPR = repsAtPR,
                        )
                    )
                    _newPRsThisWorkout.value += 1
                }
            }
        }
    }

    fun finishSession() {
        val sid = sessionId.takeIf { it.isNotEmpty() } ?: return
        if (!sessionFinished.compareAndSet(false, true)) return
        val startTime = sessionStartTime
        val duration = ((System.currentTimeMillis() - startTime) / 1000).toInt()
        val completedIds = _completedExerciseIds.value
        val sets = _totalSetsCompleted.value
        val hr = _avgHeartRate.value
        val kcal = (accumulatedCalories.value + (caloriesKcal.value ?: 0.0)).takeIf { it > 0.0 }
        val name = planName
        val pid = planId
        appSettings.setLastWorkout(name, System.currentTimeMillis())
        TileService.getUpdater(context).requestUpdate(GymSyncTileService::class.java)
        viewModelScope.launch {
            firestoreRepo.completeSession(sid)
            workoutSessionDao.insert(
                WorkoutSessionEntity(
                    id = sid,
                    planId = pid,
                    planName = name,
                    completedAt = System.currentTimeMillis(),
                    durationSeconds = duration,
                    exercisesCompleted = completedIds.size,
                    totalSets = sets,
                    avgHeartRate = hr,
                    totalCalories = kcal,
                )
            )
            streakManager.recordWorkout()
        }
    }

    // ── Reordering ──

    fun startReorder(id: String) { _reorderingId.value = id }
    fun cancelReorder() { _reorderingId.value = null }

    fun moveUp(exerciseId: String) = viewModelScope.launch {
        val list = _exercises.value.sortedBy { it.order }
        val idx = list.indexOfFirst { it.id == exerciseId }.takeIf { it > 0 } ?: return@launch
        val above = list[idx - 1]
        val current = list[idx]
        _exercises.value = list.mapIndexed { i, ex ->
            when (i) {
                idx - 1 -> ex.copy(order = current.order)
                idx -> ex.copy(order = above.order)
                else -> ex
            }
        }.sortedBy { it.order }
        planDao.swapExerciseOrders(current.id, above.order, above.id, current.order)
    }

    fun moveDown(exerciseId: String) = viewModelScope.launch {
        val list = _exercises.value.sortedBy { it.order }
        val idx = list.indexOfFirst { it.id == exerciseId }.takeIf { it < list.lastIndex } ?: return@launch
        val below = list[idx + 1]
        val current = list[idx]
        _exercises.value = list.mapIndexed { i, ex ->
            when (i) {
                idx + 1 -> ex.copy(order = current.order)
                idx -> ex.copy(order = below.order)
                else -> ex
            }
        }.sortedBy { it.order }
        planDao.swapExerciseOrders(current.id, below.order, below.id, current.order)
    }

    // ── Settings persistence ──

    fun saveRepsChange(exerciseId: String, newReps: Int) {
        viewModelScope.launch {
            val updated = _exercises.value.map { ex ->
                if (ex.id == exerciseId) ex.copy(repsPerSet = newReps) else ex
            }
            _exercises.value = updated
            updated.find { it.id == exerciseId }?.let { planDao.updateExercise(it) }
            firestoreRepo.updateExerciseInPlan(planId, exerciseId, mapOf("repsPerSet" to newReps))
        }
    }

    fun saveWeightChange(exerciseId: String, newWeightKg: Float) {
        viewModelScope.launch {
            val updated = _exercises.value.map { ex ->
                if (ex.id == exerciseId) ex.copy(weightKg = newWeightKg) else ex
            }
            _exercises.value = updated
            updated.find { it.id == exerciseId }?.let { planDao.updateExercise(it) }
            firestoreRepo.updateExerciseInPlan(planId, exerciseId, mapOf("weightKg" to newWeightKg.toDouble()))
        }
    }

    fun saveSetsChange(exerciseId: String, newSets: Int) {
        viewModelScope.launch {
            val updated = _exercises.value.map { ex ->
                if (ex.id == exerciseId) ex.copy(sets = newSets) else ex
            }
            _exercises.value = updated
            updated.find { it.id == exerciseId }?.let { planDao.updateExercise(it) }
            firestoreRepo.updateExerciseInPlan(planId, exerciseId, mapOf("sets" to newSets))
        }
    }

    fun saveRestSecondsChange(exerciseId: String, newRestSeconds: Int) {
        viewModelScope.launch {
            val updated = _exercises.value.map { ex ->
                if (ex.id == exerciseId) ex.copy(restSeconds = newRestSeconds) else ex
            }
            _exercises.value = updated
            updated.find { it.id == exerciseId }?.let { planDao.updateExercise(it) }
            firestoreRepo.updateExerciseInPlan(planId, exerciseId, mapOf("restSeconds" to newRestSeconds))
        }
    }

    fun saveDurationChange(exerciseId: String, newDurationSeconds: Int) {
        viewModelScope.launch {
            val updated = _exercises.value.map { ex ->
                if (ex.id == exerciseId) ex.copy(durationSeconds = newDurationSeconds) else ex
            }
            _exercises.value = updated
            updated.find { it.id == exerciseId }?.let { planDao.updateExercise(it) }
            firestoreRepo.updateExerciseInPlan(planId, exerciseId, mapOf("durationSeconds" to newDurationSeconds.toLong()))
        }
    }

    override fun onCleared() {
        super.onCleared()
        // viewModelScope is already cancelled here — use a dedicated scope so tracker.stop()
        // actually executes and ends the Health Services session + releases the wake lock.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { tracker.stop() }
    }
}
