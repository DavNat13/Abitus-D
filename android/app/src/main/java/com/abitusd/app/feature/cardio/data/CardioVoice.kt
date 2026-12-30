package com.abitusd.app.feature.cardio.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/**
 * Spoken split at every kilometer or mile (11c Avisos por voz de ritmo), with the device's
 * offline voice like the clock (ClockVoice). Lives in the location service so it also speaks
 * with the screen off. Requests transient audio focus so music ducks while the split is spoken.
 */
class CardioVoice(
    private val context: Context,
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val speechAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    private val focusRequest: AudioFocusRequest? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(speechAttributes)
                .setOnAudioFocusChangeListener {}
                .build()
        } else {
            null
        }
    private val tts =
        TextToSpeech(context.applicationContext) {}.apply {
            setAudioAttributes(speechAttributes)
            setOnUtteranceProgressListener(
                object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) = abandonFocus()
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = abandonFocus()
                },
            )
        }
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
        if (enabled) speak(phrase(done, live.stats.movingS, splitS, unit), TextToSpeech.QUEUE_FLUSH, "cardio")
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
                context.getString(R.string.cardio_workout_done)
            } else {
                WorkoutLabels.step(context, status.step, status.index, steps)
            }
        if (enabled) speak(text, TextToSpeech.QUEUE_ADD, "workout")
    }

    fun shutdown() {
        abandonFocus()
        tts.shutdown()
    }

    private fun speak(
        text: String,
        queueMode: Int,
        utteranceId: String,
    ) {
        requestFocus()
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, FULL_VOLUME) }
        tts.speak(text, queueMode, params, utteranceId)
    }

    @Suppress("DEPRECATION")
    private fun requestFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.requestAudioFocus(it) }
        } else {
            audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        }
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            audioManager.abandonAudioFocus(null)
        }
    }

    private fun phrase(
        split: Int,
        totalS: Double,
        splitS: Double,
        unit: DistanceUnit,
    ): String {
        val unitName =
            context.getString(
                if (unit == DistanceUnit.KM) R.string.cardio_voice_km else R.string.cardio_voice_mi,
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
        const val FULL_VOLUME = 1.0f
    }
}
