package com.abitusd.app.core.update

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/** Asks once a day for a new version and notifies it once. */
@HiltWorker
class UpdateWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted params: WorkerParameters,
        private val checker: UpdateChecker,
    ) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            checker.check()
            checker.update.value?.let { UpdateNotifications.showOnce(applicationContext, it) }
            return Result.success()
        }

        companion object {
            private const val WORK_NAME = "abitusd_update_check"

            fun schedule(context: Context) {
                val request =
                    PeriodicWorkRequestBuilder<UpdateWorker>(1, TimeUnit.DAYS)
                        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                        .build()
                WorkManager
                    .getInstance(context)
                    .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
            }
        }
    }
