package com.technogym.wear

import android.app.Application
import android.util.Log
import com.technogym.wear.data.local.DataSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GymSyncApp : Application() {

    @Inject lateinit var dataSeeder: DataSeeder

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            runCatching { dataSeeder.seedIfEmpty() }
                .onFailure { Log.e("GymSyncApp", "DB seed failed", it) }
        }
    }
}
