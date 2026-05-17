package com.technogym.wear.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class PlanWithExercises(
    @Embedded val plan: PlanEntity,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val exercises: List<ExerciseEntity>,
)
