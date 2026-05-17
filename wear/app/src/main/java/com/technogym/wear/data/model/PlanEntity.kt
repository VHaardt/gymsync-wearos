package com.technogym.wear.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val sortOrder: Int = 0,
)
