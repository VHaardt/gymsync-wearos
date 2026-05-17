package com.technogym.wear.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val planName: String,
    val completedAt: Long,
    val durationSeconds: Int,
    val exercisesCompleted: Int,
    val totalSets: Int,
    val avgHeartRate: Int?,
    val totalCalories: Double?,
)
