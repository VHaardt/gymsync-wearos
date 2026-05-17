package com.technogym.wear.di

import android.content.Context
import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.HealthServices
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.technogym.wear.data.local.AppDatabase
import com.technogym.wear.data.local.MIGRATION_1_2
import com.technogym.wear.data.local.MIGRATION_2_3
import com.technogym.wear.data.local.MIGRATION_3_4
import com.technogym.wear.data.local.PersonalRecordDao
import com.technogym.wear.data.local.PlanDao
import com.technogym.wear.data.local.WorkoutSessionDao
import com.technogym.wear.domain.ExerciseClientWrapper
import com.technogym.wear.domain.HealthExerciseClientWrapper
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "gymsync.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides @Singleton
    fun providePlanDao(db: AppDatabase): PlanDao = db.planDao()

    @Provides @Singleton
    fun provideWorkoutSessionDao(db: AppDatabase): WorkoutSessionDao = db.workoutSessionDao()

    @Provides @Singleton
    fun providePersonalRecordDao(db: AppDatabase): PersonalRecordDao = db.personalRecordDao()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = Firebase.firestore

    @Provides @Singleton
    fun provideAuth(): FirebaseAuth = Firebase.auth

    @Provides @Singleton
    fun provideExerciseClient(@ApplicationContext ctx: Context): ExerciseClient =
        HealthServices.getClient(ctx).exerciseClient
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ExerciseClientModule {

    @Binds @Singleton
    abstract fun bindExerciseClientWrapper(
        impl: HealthExerciseClientWrapper,
    ): ExerciseClientWrapper
}
