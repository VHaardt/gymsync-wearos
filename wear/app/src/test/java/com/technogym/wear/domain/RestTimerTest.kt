package com.technogym.wear.domain

import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import org.junit.Test
import org.junit.Assert.*

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RestTimerTest {

    @Test
    fun `emette valori decrescenti fino a zero`() = runTest {
        val timer = RestTimer()
        val values = mutableListOf<Int>()
        val job = launch { timer.start(3).toList(values) }
        advanceTimeBy(3_100)
        advanceUntilIdle()
        assertEquals(listOf(3, 2, 1, 0), values)
        assertTrue(job.isCompleted)
    }

    @Test
    fun `si ferma a zero senza emettere valori negativi`() = runTest {
        val timer = RestTimer()
        val values = mutableListOf<Int>()
        val job = launch { timer.start(2).toList(values) }
        advanceTimeBy(2_100)
        advanceUntilIdle()
        assertTrue(values.none { it < 0 })
        assertEquals(0, values.last())
        assertTrue(job.isCompleted)
    }
}
