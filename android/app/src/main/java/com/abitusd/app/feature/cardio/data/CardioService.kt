package com.abitusd.app.feature.cardio.data

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.abitusd.app.core.i18n.AppLanguage
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.ui.live.elapsedS
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service of type location (09c) while a GPS activity runs, so fixes keep coming
 * with the screen off. Always started from the visible app; after process death the system
 * restarts it and the recorder replays the stored fixes.
 */
@AndroidEntryPoint
class CardioService : Service() {
    @Inject lateinit var recorder: CardioRecorder

    @Inject lateinit var prefs: CardioPrefs

    private val scope = CoroutineScope(SupervisorJob())
    private val voice by lazy { CardioVoice(this) }
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    // The notification and the voice speak the app language, not the device one (19e F: "Run").
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLanguage.wrap(base))
    }

    override fun onDestroy() {
        scope.cancel()
        voice.shutdown()
        super.onDestroy()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        // Starting a location service from the background throws; then the app resumes it when opened.
        val started =
            hasPermission(this) &&
                runCatching {
                    ServiceCompat.startForeground(
                        this,
                        CardioNotifications.ID,
                        CardioNotifications.build(this, null, prefs.settings.value.unit),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
                    )
                }.isSuccess
        if (!started) {
            stopSelf()
        } else if (job == null) {
            job = scope.launch { run() }
        }
        return if (started) START_STICKY else START_NOT_STICKY
    }

    private suspend fun run() {
        val active = recorder.restore()
        if (active == null) {
            stopSelf()
            return
        }
        scope.launch {
            recorder.state.sample(NOTIFY_EVERY_MS).collect { live ->
                if (live != null) CardioNotifications.show(this@CardioService, live, prefs.settings.value.unit)
            }
        }
        scope.launch(Dispatchers.Main) {
            recorder.state.collect { live ->
                val s = prefs.settings.value
                if (live != null) {
                    voice.update(live, s.unit, s.voice)
                    voice.step(live, s.voice)
                    val test = FieldTest.of(live.active.test)
                    if (test != null &&
                        test.done(live.active.elapsedS(System.currentTimeMillis()), live.stats.distanceM)
                    ) {
                        launch { recorder.finish() }
                    }
                }
            }
        }
        scope.launch { StepCounter.steps(this@CardioService).collect { recorder.onSteps(it) } }
        LocationSource.fixes(this, active.batterySaver).collect { recorder.onFix(it) }
    }

    companion object {
        private const val NOTIFY_EVERY_MS = 3000L

        fun hasPermission(context: Context) =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

        fun start(context: Context) {
            runCatching { ContextCompat.startForegroundService(context, Intent(context, CardioService::class.java)) }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, CardioService::class.java))
        }
    }
}
