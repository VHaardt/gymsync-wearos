package com.technogym.wear.data.local

import androidx.room.*
import com.technogym.wear.data.model.PersonalRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalRecordDao {
    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId")
    suspend fun getForExercise(exerciseId: String): PersonalRecordEntity?

    @Query("SELECT * FROM personal_records ORDER BY achievedAt DESC")
    fun observeAll(): Flow<List<PersonalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: PersonalRecordEntity)
}
