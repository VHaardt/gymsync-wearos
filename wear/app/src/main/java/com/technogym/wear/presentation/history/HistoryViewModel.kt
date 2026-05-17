package com.technogym.wear.presentation.history

import androidx.lifecycle.ViewModel
import com.technogym.wear.data.local.WorkoutSessionDao
import com.technogym.wear.data.model.WorkoutSessionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val workoutSessionDao: WorkoutSessionDao,
) : ViewModel() {
    val sessions: Flow<List<WorkoutSessionEntity>> = workoutSessionDao.observeAll()
}
