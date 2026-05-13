package com.technogym.wear.domain

import com.technogym.wear.service.BiometricUpdate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricStateHolder @Inject constructor() {
    private val _flow = MutableStateFlow(BiometricUpdate(null, null, null, null))
    val flow: StateFlow<BiometricUpdate> = _flow.asStateFlow()

    fun update(value: BiometricUpdate) {
        _flow.value = value
    }

    fun reset() {
        _flow.value = BiometricUpdate(null, null, null, null)
    }
}
