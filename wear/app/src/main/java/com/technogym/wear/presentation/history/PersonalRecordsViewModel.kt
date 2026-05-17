package com.technogym.wear.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.technogym.wear.data.local.PersonalRecordDao
import com.technogym.wear.data.model.PersonalRecordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PersonalRecordsViewModel @Inject constructor(
    personalRecordDao: PersonalRecordDao,
) : ViewModel() {
    val records: StateFlow<List<PersonalRecordEntity>> = personalRecordDao
        .observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
