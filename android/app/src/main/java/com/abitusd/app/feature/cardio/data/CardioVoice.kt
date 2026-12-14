package com.abitusd.app.feature.cardio.data

import android.content.Context
import android.speech.tts.TextToSpeech
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/**
 * Spoken split at every kilometer or mile (11c Avisos por voz de ritmo), with the device's
 * offline voice like the clock (ClockVoice). Lives in the location service so it also speaks
 * with the screen off. Says the split number, total time and the pace of that split.
 */
class CardioVoice(
    private val context: Context,
) {
    private val tts = TextToSpeech(context.applicationContext) {}
    private var announced = -1
    private var lastMark = 0.0
    private var lastStep = -1

    /** Call after every update; speaks once per completed split. */
    fun update(
        live: CardioLive,
        unit: DistanceUnit,
        enabled: Boolean,
    ) {
        val unitM = if (unit == DistanceUnit.KM) METERS_PER_KM else UnitConversion.METERS_PER_MILE
        val done = (live.stats.distanceM / unitM).toInt()
        if (announced < 0) {
            announced = done
            lastMark = live.stats.movingS
            return
        }
        if (done <= announced) return
        val splitS = (live.stats.movingS - lastMark) / (done - announced)
        announced = done
        lastMark = live.stats.movingS
        if (enabled) tts.speak(phrase(done, live.stats.movingS, splitS, unit), TextToSpeech.QUEUE_FLUSH, null, "cardio")
    }

    /** Announces each new workout step ("Trabajo, 400 m"), also with the screen off. */
    fun step(
        live: CardioLive,
        enabled: Boolean,
    ) {
        val status = live.workout ?: return
        val steps = WorkoutTracker.decode(live.active.workout)?.steps?.size ?: 0
        val index = if (status.done) Int.MAX_VALUE else status.index
        if (index == lastStep) return
        lastStep = index
        val text =
            if (status.done) {
                context.getString(
                    R.string.cardio_workout_done,
                )
            } else {
                WorkoutLabels.step(context, status.step, status.index, steps)
            }
        if (enabled) tts.speak(text, TextToSpeech.QUEUE_ADD, null, "workout")
    }

    fun shutdown() = tts.shutdown()

    private fun phrase(
        split: Int,
        totalS: Double,
        splitS: Double,
        unit: DistanceUnit,
    ): String {
        val unitName =
            context.getString(
                if (unit ==
                    DistanceUnit.KM
                ) {
                    R.string.cardio_voice_km
                } else {
                    R.string.cardio_voice_mi
                },
            )
        return context.getString(R.string.cardio_voice_split, split, unitName, spoken(totalS), spoken(splitS), unitName)
    }

    private fun spoken(seconds: Double): String {
        val s = Math.round(seconds)
        return context.getString(R.string.cardio_voice_time, s / SECONDS_PER_MINUTE, s % SECONDS_PER_MINUTE)
    }

    private companion object {
        const val METERS_PER_KM = 1000.0
        const val SECONDS_PER_MINUTE = 60
    }
}
