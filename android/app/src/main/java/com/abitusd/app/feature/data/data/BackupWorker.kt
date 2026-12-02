package com.abitusd.app.feature.data.data

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/** Weekly encrypted backup into the chosen folder; skipped quietly while it cannot run. */
@HiltWorker
class BackupWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted params: WorkerParameters,
        private val backups: BackupRepository,
    ) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val tree = BackupFolder.get(applicationContext) ?: return Result.success()
            val done = runCatching { backups.backupToFolder(tree) }.getOrDefault(false)
            return if (done || runAttemptCount >= MAX_ATTEMPTS) Result.success() else Result.retry()
        }

        companion object {
            private const val WORK_NAME = "abitusd_weekly_backup"
            private const val DAYS = 7L
            private const val MAX_ATTEMPTS = 3

            fun schedule(context: Context) {
                val request = PeriodicWorkRequestBuilder<BackupWorker>(DAYS, TimeUnit.DAYS).build()
                WorkManager
                    .getInstance(context)
                    .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
            }

            fun cancel(context: Context) = WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
