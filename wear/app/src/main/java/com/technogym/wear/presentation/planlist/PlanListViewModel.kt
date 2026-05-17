package com.technogym.wear.presentation.planlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.local.WorkoutSessionDao
import com.technogym.wear.data.model.PlanWithExercises
import com.technogym.wear.data.remote.FirestoreRepository
import com.technogym.wear.domain.StreakManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlanListViewModel @Inject constructor(
    private val planDao: PlanDao,
    private val workoutSessionDao: WorkoutSessionDao,
    private val firestoreRepo: FirestoreRepository,
    private val streakManager: StreakManager,
) : ViewModel() {

    val plans: StateFlow<List<PlanWithExercises>> = planDao
        .observeAllPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val planCompletionCounts: StateFlow<Map<String, Int>> = workoutSessionDao
        .observeAll()
        .map { sessions -> sessions.groupingBy { it.planId }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val _managingId = MutableStateFlow<String?>(null)
    val managingId: StateFlow<String?> = _managingId.asStateFlow()

    private val _streak = MutableStateFlow(streakManager.getStreak())
    val streak: StateFlow<Int> = _streak.asStateFlow()

    init {
        viewModelScope.launch { firestoreRepo.syncPlans() }
        _streak.value = streakManager.getStreak()
    }

    fun startManage(id: String) { _managingId.value = id }

    fun cancelManage() { _managingId.value = null }

    fun deletePlan(planId: String) = viewModelScope.launch {
        planDao.deletePlan(planId)
        if (_managingId.value == planId) _managingId.value = null
    }

    fun movePlanUp(planId: String) = viewModelScope.launch {
        val list = plans.value
        val idx = list.indexOfFirst { it.plan.id == planId }.takeIf { it > 0 } ?: return@launch
        val above = list[idx - 1]
        val current = list[idx]
        planDao.swapPlanSortOrders(planId, above.plan.sortOrder, above.plan.id, current.plan.sortOrder)
    }

    fun movePlanDown(planId: String) = viewModelScope.launch {
        val list = plans.value
        val idx = list.indexOfFirst { it.plan.id == planId }.takeIf { it < list.lastIndex } ?: return@launch
        val below = list[idx + 1]
        val current = list[idx]
        planDao.swapPlanSortOrders(planId, below.plan.sortOrder, below.plan.id, current.plan.sortOrder)
    }
}
