package com.technogym.wear.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val name: String,
    val type: String,
    val exerciseType: String,
    val order: Int,
    val durationSeconds: Int?,
    val targetDistanceMeters: Float?,
    val targetSpeedKmh: Float?,
    val sets: Int?,
    val repsPerSet: Int?,
    val weightKg: Float?,
    val restSeconds: Int?,
    val groupLabel: String? = null,
)
