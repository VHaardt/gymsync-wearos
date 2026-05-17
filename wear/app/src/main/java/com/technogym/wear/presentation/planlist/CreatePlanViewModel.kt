package com.technogym.wear.presentation.planlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PlanEntity
import com.technogym.wear.data.remote.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreatePlanViewModel @Inject constructor(
    private val planDao: PlanDao,
    private val firestoreRepo: FirestoreRepository,
) : ViewModel() {

    private val _planName = MutableStateFlow("Piano")
    val planName: StateFlow<String> = _planName

    private val _exercises = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    val exercises: StateFlow<List<ExerciseEntity>> = _exercises

    private val _draft = MutableStateFlow(defaultDraft())
    val draft: StateFlow<ExerciseEntity> = _draft

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private var editingPlanId: String? = null
    private var editingPlanSortOrder: Int = 0

    fun setName(name: String) { _planName.value = name }

    fun updateDraft(ex: ExerciseEntity) { _draft.value = ex }

    fun commitDraft() {
        val size = _exercises.value.size
        _exercises.value = _exercises.value + _draft.value.copy(
            id = UUID.randomUUID().toString(),
            order = size,
        )
        resetDraft()
    }

    fun removeExercise(index: Int) {
        _exercises.value = _exercises.value.filterIndexed { i, _ -> i != index }
    }

    fun moveExerciseUp(index: Int) {
        if (index <= 0) return
        val list = _exercises.value.toMutableList()
        val item = list.removeAt(index)
        list.add(index - 1, item)
        _exercises.value = list
    }

    fun moveExerciseDown(index: Int) {
        val list = _exercises.value.toMutableList()
        if (index >= list.lastIndex) return
        val item = list.removeAt(index)
        list.add(index + 1, item)
        _exercises.value = list
    }

    fun loadExistingPlan(planId: String) {
        if (editingPlanId != null) return
        viewModelScope.launch {
            val pw = planDao.getPlanWithExercises(planId) ?: return@launch
            editingPlanId = pw.plan.id
            editingPlanSortOrder = pw.plan.sortOrder
            _planName.value = pw.plan.name
            _exercises.value = pw.exercises.sortedBy { it.order }
        }
    }

    fun savePlan(onComplete: () -> Unit) {
        if (_isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                val isNew = editingPlanId == null
                val planId = editingPlanId ?: UUID.randomUUID().toString()
                val sortOrder = if (isNew) {
                    (planDao.getAllPlansOnce().maxOfOrNull { it.sortOrder } ?: -1) + 1
                } else {
                    editingPlanSortOrder
                }
                val plan = PlanEntity(planId, _planName.value.ifBlank { "Piano" }, System.currentTimeMillis(), sortOrder = sortOrder)
                val exs = _exercises.value.mapIndexed { i, e -> e.copy(planId = planId, order = i) }
                planDao.upsertPlanWithExercises(plan, exs)
                firestoreRepo.trySavePlan(plan, exs)
                onComplete()
            } finally {
                _isSaving.value = false
            }
        }
    }

    private fun resetDraft() { _draft.value = defaultDraft() }

    private fun defaultDraft() = ExerciseEntity(
        id = "",
        planId = "",
        name = "Panca Piana",
        type = "strength",
        exerciseType = "STRENGTH_TRAINING",
        order = 0,
        durationSeconds = null,
        targetDistanceMeters = null,
        targetSpeedKmh = null,
        sets = 3,
        repsPerSet = 10,
        weightKg = 50f,
        restSeconds = 60,
    )
}
