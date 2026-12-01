package ch.solarwidget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class FetchWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        withContext(Dispatchers.IO) { Fetcher.run(applicationContext) }
        SolarWidget().updateAll(applicationContext)
        return Result.success()
    }
}

object Scheduler {
    private val needsNetwork = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Alle 15 Minuten (Minimum von WorkManager) im Hintergrund abrufen. */
    fun ensure(context: Context) {
        val request = PeriodicWorkRequestBuilder<FetchWorker>(15, TimeUnit.MINUTES)
            .setConstraints(needsNetwork)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "solar_periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Sofort einmal abrufen. */
    fun now(context: Context) {
        val request = OneTimeWorkRequestBuilder<FetchWorker>()
            .setConstraints(needsNetwork)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "solar_now",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("solar_periodic")
    }
}
