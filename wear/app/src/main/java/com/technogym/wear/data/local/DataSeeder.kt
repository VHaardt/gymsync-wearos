package com.technogym.wear.data.local

import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PlanEntity
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private fun strength(
    name: String,
    sets: Int,
    reps: Int,
    weightKg: Float = 0f,
    restSeconds: Int = 60,
    group: String? = null,
) = ExerciseEntity(
    id = "", planId = "", name = name, type = "strength", exerciseType = "STRENGTH_TRAINING",
    order = 0, durationSeconds = null, targetDistanceMeters = null, targetSpeedKmh = null,
    sets = sets, repsPerSet = reps, weightKg = weightKg, restSeconds = restSeconds,
    groupLabel = group,
)

private fun isometric(
    name: String,
    sets: Int,
    durationSeconds: Int,
    restSeconds: Int = 60,
    group: String? = null,
) = ExerciseEntity(
    id = "", planId = "", name = name, type = "isometric", exerciseType = "STRENGTH_TRAINING",
    order = 0, durationSeconds = durationSeconds, targetDistanceMeters = null, targetSpeedKmh = null,
    sets = sets, repsPerSet = null, weightKg = null, restSeconds = restSeconds,
    groupLabel = group,
)

private fun cardio(name: String, durationSeconds: Int, group: String? = null) = ExerciseEntity(
    id = "", planId = "", name = name, type = "cardio", exerciseType = "RUNNING",
    order = 0, durationSeconds = durationSeconds, targetDistanceMeters = null,
    targetSpeedKmh = null, sets = null, repsPerSet = null, weightKg = null, restSeconds = null,
    groupLabel = group,
)

private val SESSIONS: List<Pair<String, List<ExerciseEntity>>> = listOf(
    "Seduta 1" to listOf(
        cardio("Tapis roulant 8.5km/h", 600, group = "Cardio"),
        strength("Crunch", 3, 15, restSeconds = 30, group = "Addominali"),
        strength("Crunch gambe sollevate", 3, 15, restSeconds = 30, group = "Addominali"),
        isometric("Plank sui gomiti (sec)", 2, 60, restSeconds = 30, group = "Addominali"),
        strength("Curl presa a martello", 3, 8, 14f, group = "Bicipiti"),
        strength("Curl bilanciere EZ", 3, 8, 15f, group = "Bicipiti"),
        strength("Curl bicipiti cavo", 3, 8, 20f, group = "Bicipiti"),
        strength("Panca piana", 3, 8, 20f, group = "Petto"),
        strength("Panca inclinata", 3, 8, 14f, group = "Petto"),
        strength("Tricipiti al cavo", 4, 12, 16f, group = "Tricipiti"),
    ),
    "Seduta 2" to listOf(
        cardio("Stair climber vel.10", 480, group = "Cardio"),
        strength("Crunch", 3, 15, restSeconds = 30, group = "Addominali"),
        strength("Crunch gambe sollevate", 3, 15, restSeconds = 30, group = "Addominali"),
        isometric("Plank sui gomiti (sec)", 2, 60, restSeconds = 30, group = "Addominali"),
        strength("Lat machine", 3, 10, 45f, group = "Schiena"),
        strength("Pulley", 3, 10, 30f, group = "Schiena"),
        strength("Rematore", 3, 10, 60f, group = "Schiena"),
        strength("Leg extension", 3, 8, 60f, group = "Gambe"),
        strength("Leg curl", 3, 8, 60f, group = "Gambe"),
        strength("Dip alle parallele", 3, 10, group = "Tricipiti"),
    ),
    "Seduta 3" to listOf(
        cardio("Cyclette resistenza 9", 600, group = "Cardio"),
        strength("Crunch obliqui", 3, 10, restSeconds = 30, group = "Addominali"),
        strength("Leg raise", 3, 15, restSeconds = 30, group = "Addominali"),
        strength("Hip thrust", 3, 8, 50f, group = "Gambe"),
        strength("Leg press", 3, 8, 130f, group = "Gambe"),
        strength("Push up", 3, 10, group = "Petto"),
        strength("Shoulder press", 3, 8, 30f, group = "Spalle"),
        strength("Alzate laterali", 3, 8, 8f, group = "Spalle"),
    ),
)

@Singleton
class DataSeeder @Inject constructor(private val planDao: PlanDao) {

    suspend fun seedIfEmpty() {
        if (planDao.getPlanCount() == 0) {
            SESSIONS.forEachIndexed { idx, (name, exercises) ->
                val planId = UUID.randomUUID().toString()
                val plan = PlanEntity(planId, name, System.currentTimeMillis(), sortOrder = idx)
                val exs = exercises.mapIndexed { i, e ->
                    e.copy(id = UUID.randomUUID().toString(), planId = planId, order = i)
                }
                planDao.upsertPlanWithExercises(plan, exs)
            }
        } else {
            normalizePlanSortOrders()
            applyGroupLabelsToSeededPlans()
            fixIsometricExercises()
        }
    }

    // Backfill: assign distinct sortOrders to plans that all have sortOrder=0
    private suspend fun normalizePlanSortOrders() {
        val plans = planDao.getAllPlansOnce()
        if (plans.all { it.sortOrder == 0 }) {
            plans.forEachIndexed { i, plan ->
                planDao.updatePlanSortOrder(plan.id, i)
            }
        }
    }

    // Backfill: convert "(sec)" strength exercises to isometric type — idempotent via WHERE clause
    private suspend fun fixIsometricExercises() {
        planDao.fixStrengthToIsometricByName()
    }

    // Backfill group labels on existing installs — idempotent (only sets where null)
    private suspend fun applyGroupLabelsToSeededPlans() {
        SESSIONS.forEach { (name, template) ->
            val pw = planDao.getPlanWithExercisesByName(name) ?: return@forEach
            pw.exercises.sortedBy { it.order }.forEachIndexed { idx, ex ->
                val label = template.getOrNull(idx)?.groupLabel ?: return@forEachIndexed
                planDao.setGroupLabelIfNull(ex.id, label)
            }
        }
    }
}
