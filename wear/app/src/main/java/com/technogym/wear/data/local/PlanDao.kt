package com.technogym.wear.data.local

import androidx.room.*
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PlanEntity
import com.technogym.wear.data.model.PlanWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PlanDao {
    @Transaction
    @Query("SELECT * FROM plans ORDER BY sortOrder ASC, createdAt DESC")
    abstract fun observeAllPlans(): Flow<List<PlanWithExercises>>

    @Transaction
    @Query("SELECT * FROM plans WHERE id = :planId")
    abstract suspend fun getPlanWithExercises(planId: String): PlanWithExercises?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPlan(plan: PlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE planId = :planId")
    abstract suspend fun deleteExercisesForPlan(planId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun updateExercise(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET `order` = :order WHERE id = :id")
    abstract suspend fun updateExerciseOrder(id: String, order: Int)

    @Query("UPDATE exercises SET groupLabel = :groupLabel WHERE id = :id AND groupLabel IS NULL")
    abstract suspend fun setGroupLabelIfNull(id: String, groupLabel: String)

    @Query("UPDATE exercises SET type = 'isometric', durationSeconds = repsPerSet, repsPerSet = NULL WHERE name LIKE '%(sec)%' AND type = 'strength'")
    abstract suspend fun fixStrengthToIsometricByName()

    @Transaction
    @Query("SELECT * FROM plans WHERE name = :name LIMIT 1")
    abstract suspend fun getPlanWithExercisesByName(name: String): PlanWithExercises?

    @Query("SELECT COUNT(*) FROM plans")
    abstract suspend fun getPlanCount(): Int

    @Query("DELETE FROM plans WHERE id = :planId")
    abstract suspend fun deletePlan(planId: String)

    @Query("UPDATE plans SET name = :name WHERE id = :id")
    abstract suspend fun updatePlanName(id: String, name: String)

    @Query("UPDATE plans SET sortOrder = :sortOrder WHERE id = :id")
    abstract suspend fun updatePlanSortOrder(id: String, sortOrder: Int)

    @Transaction
    open suspend fun upsertPlanWithExercises(plan: PlanEntity, exercises: List<ExerciseEntity>) {
        insertPlan(plan)
        deleteExercisesForPlan(plan.id)
        insertExercises(exercises)
    }

    @Transaction
    open suspend fun swapExerciseOrders(idA: String, orderA: Int, idB: String, orderB: Int) {
        updateExerciseOrder(idA, orderA)
        updateExerciseOrder(idB, orderB)
    }

    @Query("SELECT * FROM plans ORDER BY sortOrder ASC, createdAt DESC")
    abstract suspend fun getAllPlansOnce(): List<PlanEntity>

    @Transaction
    open suspend fun swapPlanSortOrders(idA: String, orderA: Int, idB: String, orderB: Int) {
        updatePlanSortOrder(idA, orderA)
        updatePlanSortOrder(idB, orderB)
    }
}
