package com.technogym.wear.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PlanEntity
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val planDao: PlanDao,
) {
    private val userId get() = auth.currentUser?.uid

    suspend fun syncPlans() {
        val uid = userId ?: return
        runCatching {
            val snapshot = firestore.collection("users/$uid/plans").get().await()
            for (doc in snapshot.documents) {
                val id = doc.id
                val name = doc.getString("name") ?: continue
                val createdAt = doc.getLong("createdAt") ?: 0L
                @Suppress("UNCHECKED_CAST")
                val exercisesRaw = doc.get("exercises") as? List<Map<String, Any>> ?: emptyList()
                val plan = PlanEntity(id = id, name = name, createdAt = createdAt)
                val exercises = exercisesRaw.mapIndexed { index, map ->
                    ExerciseEntity(
                        id = map["id"] as? String ?: "$id-ex$index",
                        planId = id,
                        name = map["name"] as? String ?: "",
                        type = map["type"] as? String ?: "strength",
                        exerciseType = map["exerciseType"] as? String ?: "STRENGTH_TRAINING",
                        order = (map["order"] as? Long)?.toInt() ?: index,
                        durationSeconds = (map["durationSeconds"] as? Long)?.toInt(),
                        targetDistanceMeters = (map["targetDistanceMeters"] as? Double)?.toFloat(),
                        targetSpeedKmh = (map["targetSpeedKmh"] as? Double)?.toFloat(),
                        sets = (map["sets"] as? Long)?.toInt(),
                        repsPerSet = (map["repsPerSet"] as? Long)?.toInt(),
                        weightKg = (map["weightKg"] as? Double)?.toFloat(),
                        restSeconds = (map["restSeconds"] as? Long)?.toInt(),
                    )
                }
                planDao.upsertPlanWithExercises(plan, exercises)
            }
        }.onFailure { Log.w("Firestore", "syncPlans failed", it) }
    }

    suspend fun updateExerciseInPlan(planId: String, exerciseId: String, fields: Map<String, Any>) {
        val uid = userId ?: return
        runCatching {
            val planRef = firestore.document("users/$uid/plans/$planId")
            val snapshot = planRef.get().await()
            @Suppress("UNCHECKED_CAST")
            val exercises = (snapshot.get("exercises") as? List<Map<String, Any>>)
                ?.toMutableList() ?: return@runCatching
            val index = exercises.indexOfFirst { it["id"] == exerciseId }
            if (index == -1) return@runCatching
            exercises[index] = exercises[index].toMutableMap().apply { putAll(fields) }
            planRef.update("exercises", exercises).await()
        }.onFailure { Log.w("Firestore", "updateExerciseInPlan failed", it) }
    }

    suspend fun createSession(planId: String, sessionId: String) {
        val uid = userId ?: return
        runCatching {
            firestore.document("users/$uid/sessions/$sessionId").set(
                mapOf(
                    "id" to sessionId,
                    "planId" to planId,
                    "startedAt" to System.currentTimeMillis(),
                    "status" to "in_progress",
                    "exerciseLogs" to emptyList<Any>(),
                )
            ).await()
        }.onFailure { Log.w("Firestore", "createSession failed", it) }
    }

    suspend fun appendExerciseLog(sessionId: String, log: Map<String, Any>) {
        if (sessionId.isEmpty()) return
        val uid = userId ?: return
        runCatching {
            firestore.document("users/$uid/sessions/$sessionId")
                .update("exerciseLogs", FieldValue.arrayUnion(log))
                .await()
        }.onFailure { Log.w("Firestore", "appendExerciseLog failed", it) }
    }

    suspend fun completeSession(sessionId: String) {
        if (sessionId.isEmpty()) return
        val uid = userId ?: return
        runCatching {
            firestore.document("users/$uid/sessions/$sessionId").update(
                mapOf("status" to "completed", "completedAt" to System.currentTimeMillis())
            ).await()
        }.onFailure { Log.w("Firestore", "completeSession failed", it) }
    }

    suspend fun trySavePlan(plan: PlanEntity, exercises: List<ExerciseEntity>) {
        val uid = userId ?: return
        runCatching {
            firestore.document("users/$uid/plans/${plan.id}").set(
                mapOf(
                    "name" to plan.name,
                    "createdAt" to plan.createdAt,
                    "exercises" to exercises.map { ex ->
                        mapOf(
                            "id" to ex.id,
                            "name" to ex.name,
                            "type" to ex.type,
                            "exerciseType" to ex.exerciseType,
                            "order" to ex.order.toLong(),
                            "sets" to ex.sets,
                            "repsPerSet" to ex.repsPerSet,
                            "weightKg" to ex.weightKg?.toDouble(),
                            "restSeconds" to ex.restSeconds?.toLong(),
                            "durationSeconds" to ex.durationSeconds?.toLong(),
                        ).filterValues { it != null }
                    }
                )
            ).await()
        }.onFailure { Log.w("Firestore", "trySavePlan failed", it) }
    }
}
