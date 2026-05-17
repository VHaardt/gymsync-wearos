package com.technogym.wear.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.ExerciseLapSummary
import androidx.health.services.client.data.ExerciseUpdate
import com.technogym.wear.MainActivity
import com.technogym.wear.R
import com.technogym.wear.domain.BiometricStateHolder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

data class BiometricUpdate(
    val heartRateBpm: Double?,
    val caloriesKcal: Double?,
    val distanceMeters: Double?,
    val speedKmh: Double?,
)

@AndroidEntryPoint
class ExerciseService : Service() {

    @Inject lateinit var exerciseClient: ExerciseClient
    @Inject lateinit var biometricStateHolder: BiometricStateHolder

    private var wakeLock: PowerManager.WakeLock? = null
    private var callbackRegistered = false

    private val updateCallback = object : ExerciseUpdateCallback {
        override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
            val metrics = update.latestMetrics
            val hr = metrics.getData(DataType.HEART_RATE_BPM).lastOrNull()?.value
            val cal = metrics.getData(DataType.CALORIES_TOTAL)?.total
            val dist = metrics.getData(DataType.DISTANCE_TOTAL)?.total
            val speed = metrics.getData(DataType.SPEED).lastOrNull()?.value
            biometricStateHolder.update(BiometricUpdate(hr, cal, dist, speed?.times(3.6)))
        }

        override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) {}
        override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) {}
        override fun onRegistered() {
            callbackRegistered = true
        }
        override fun onRegistrationFailed(throwable: Throwable) {
            callbackRegistered = false
            Log.e("ExerciseService", "ExerciseUpdateCallback registration failed", throwable)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "exercise_channel"
        val channel = NotificationChannel(channelId, "Allenamento", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Allenamento in corso")
            .setContentText("GymSync sta tracciando il tuo allenamento")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openAppIntent)
            .build()

        startForeground(1, notification)

        if (wakeLock?.isHeld != true) {
            wakeLock = getSystemService(PowerManager::class.java)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "GymSync:ExerciseWakeLock")
                .apply { acquire(4 * 60 * 60 * 1000L) }
        }

        if (!callbackRegistered) {
            exerciseClient.setUpdateCallback(updateCallback)
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        cleanup()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        cleanup()
    }

    private fun cleanup() {
        exerciseClient.clearUpdateCallbackAsync(updateCallback)
        callbackRegistered = false
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
