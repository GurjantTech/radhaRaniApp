package com.radharani.app.data.sync

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.radharani.app.domian.repository.VideoRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit

/**
 * Wakes up every few hours (only with internet) and refreshes videos if an automatic
 * refresh is due — i.e. the user hasn't tapped "Check now" in the last 3.5 days.
 * Most runs make no network call at all; YouTube is called at most twice a week.
 */
class AutoRefreshWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface RepositoryEntryPoint {
        fun videoRepository(): VideoRepository
    }

    override suspend fun doWork(): Result {
        val repository = EntryPointAccessors
            .fromApplication(applicationContext, RepositoryEntryPoint::class.java)
            .videoRepository()
        return try {
            repository.autoRefreshIfDue()
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Automatic refresh failed (attempt $runAttemptCount)", e)
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val TAG = "AutoRefreshWorker"
        private const val UNIQUE_NAME = "auto-refresh-check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AutoRefreshWorker>(6, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
