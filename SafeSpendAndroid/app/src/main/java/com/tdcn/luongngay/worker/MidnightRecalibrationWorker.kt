package com.tdcn.luongngay.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.tdcn.luongngay.data.BudgetRepository
import com.tdcn.luongngay.notification.CognitivePauseNotifier
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MidnightRecalibrationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = BudgetRepository.getInstance(applicationContext)
        val morningMessage = repo.simulateMidnightRollover()
        if (!morningMessage.isNullOrBlank()) {
            CognitivePauseNotifier.showMorningSummary(applicationContext, morningMessage)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "luong_ngay_midnight_recalibration"

        fun scheduleDaily(context: Context) {
            val now = Calendar.getInstance()
            val nextMidnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 5)
                set(Calendar.SECOND, 0)
            }
            val initialDelayMs = (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)

            val request = PeriodicWorkRequestBuilder<MidnightRecalibrationWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
