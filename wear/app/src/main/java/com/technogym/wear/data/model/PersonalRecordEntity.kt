package com.technogym.wear.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey val exerciseId: String,
    val exerciseName: String,
    val maxWeightKg: Float,
    val achievedAt: Long,
    val repsAtPR: Int = 0,
)
