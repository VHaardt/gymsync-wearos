package com.technogym.wear.domain

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RestTimer @Inject constructor() {
    fun start(durationSeconds: Int): Flow<Int> = flow {
        for (remaining in durationSeconds.coerceAtLeast(0) downTo 0) {
            emit(remaining)
            if (remaining == 0) break
            delay(1_000L)
        }
    }
}
