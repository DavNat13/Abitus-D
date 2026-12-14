package com.abitusd.app

import android.app.Application
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.abitusd.app.core.i18n.AppLanguage
import com.abitusd.app.core.timer.RestNotifications
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Application entry. WorkManager uses Hilt to build workers (on-demand initialization). */
@HiltAndroidApp
class AbitusApp :
    Application(),
    Configuration.Provider {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLanguage.wrap(base))
    }

    @Inject lateinit var workerFactory: HiltWorkerFactory

    @Inject lateinit var routineSchedule: com.abitusd.app.feature.train.data.RoutineSchedule

    override fun onCreate() {
        super.onCreate()
        com.abitusd.app.core.update.CrashLog
            .install(this)
        RestNotifications.createChannels(this)
        com.abitusd.app.feature.clock.data.ClockNotifications
            .createChannel(this)
        com.abitusd.app.core.timer.WorkoutReminders
            .createChannel(this)
        // Created up front so Settings can open its system page before the first activity.
        com.abitusd.app.feature.cardio.data.CardioNotifications
            .createChannel(this)
        com.abitusd.app.core.update.UpdateNotifications
            .createChannel(this)
        com.abitusd.app.core.update.UpdateWorker
            .schedule(this)
        com.abitusd.app.core.timer.DayReminders
            .arm(this)
        // Adds to the calendar the weeks that entered the window since the last start.
        CoroutineScope(Dispatchers.IO).launch { routineSchedule.refill() }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
