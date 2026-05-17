package com.technogym.wear.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.technogym.wear.data.model.ExerciseEntity
import com.technogym.wear.data.model.PersonalRecordEntity
import com.technogym.wear.data.model.PlanEntity
import com.technogym.wear.data.model.WorkoutSessionEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE plans ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
        database.execSQL(
            """CREATE TABLE IF NOT EXISTS workout_sessions (
                id TEXT NOT NULL PRIMARY KEY,
                planId TEXT NOT NULL,
                planName TEXT NOT NULL,
                completedAt INTEGER NOT NULL,
                durationSeconds INTEGER NOT NULL,
                exercisesCompleted INTEGER NOT NULL,
                totalSets INTEGER NOT NULL,
                avgHeartRate INTEGER,
                totalCalories REAL
            )"""
        )
        database.execSQL(
            """CREATE TABLE IF NOT EXISTS personal_records (
                exerciseId TEXT NOT NULL PRIMARY KEY,
                exerciseName TEXT NOT NULL,
                maxWeightKg REAL NOT NULL,
                achievedAt INTEGER NOT NULL
            )"""
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE exercises ADD COLUMN groupLabel TEXT")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE personal_records ADD COLUMN repsAtPR INTEGER NOT NULL DEFAULT 0")
    }
}

@Database(
    entities = [PlanEntity::class, ExerciseEntity::class, WorkoutSessionEntity::class, PersonalRecordEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun personalRecordDao(): PersonalRecordDao
}
