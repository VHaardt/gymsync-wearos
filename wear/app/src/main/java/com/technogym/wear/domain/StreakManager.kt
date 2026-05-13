package com.technogym.wear.domain

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StreakManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs by lazy {
        context.getSharedPreferences("streak", Context.MODE_PRIVATE)
    }

    fun getStreak(): Int = prefs.getInt("streak_count", 0)

    suspend fun recordWorkout() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val lastMs = prefs.getLong("last_workout_date", 0L)
        val streak = prefs.getInt("streak_count", 0)

        val today = dayOf(now)
        val lastDay = dayOf(lastMs)

        val newStreak = when {
            lastMs == 0L -> 1
            today == lastDay -> streak
            today == lastDay + 1 -> streak + 1
            else -> 1
        }

        prefs.edit()
            .putInt("streak_count", newStreak)
            .putLong("last_workout_date", now)
            .apply()
    }

    private fun dayOf(epochMs: Long): Int {
        if (epochMs == 0L) return 0
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        return cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
    }
}
