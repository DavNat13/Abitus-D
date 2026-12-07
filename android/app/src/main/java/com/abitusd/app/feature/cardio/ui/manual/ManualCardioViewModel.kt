package com.abitusd.app.feature.cardio.ui.manual

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.data.CardioExercises
import com.abitusd.app.feature.cardio.data.CardioManualSaver
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.ManualCardio
import com.abitusd.app.feature.cardio.domain.CardioActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Form values as typed; the distance is in the unit the user sees. */
data class ManualForm(
    val title: String = "",
    val minutes: Double? = null,
    val distance: Double? = null,
    val effort: Int = DEFAULT_EFFORT,
    val result: String = "",
    val notes: String = "",
    val error: Boolean = false,
    val catalogMissing: Boolean = false,
    /** True once the user edits the form; drives the leave confirmation. */
    val changed: Boolean = false,
)

private const val DEFAULT_EFFORT = 5
private const val SECONDS_PER_MINUTE = 60
private const val MAX_MINUTES = 2880
private const val MAX_TEXT = 40

@HiltViewModel
class ManualCardioViewModel
    @Inject
    constructor(
        private val saver: CardioManualSaver,
        private val prefs: CardioPrefs,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(ManualForm())
        val form = mutable.asStateFlow()
        val settings = prefs.settings

        fun edit(change: (ManualForm) -> ManualForm) {
            mutable.value = change(mutable.value).copy(error = false, changed = true)
        }

        fun hasDistance(activity: CardioActivity) = activity in CardioExercises.SLUGS

        /** Validates and saves; [onSaved] gets the session id and whether it has a track. */
        fun save(
            activity: CardioActivity,
            defaultTitle: String,
            onSaved: (String, Boolean) -> Unit,
        ) {
            val f = mutable.value
            val minutes = f.minutes
            val distance = f.distance
            val needsDistance = hasDistance(activity)
            val valid =
                minutes != null && minutes > 0 && minutes <= MAX_MINUTES &&
                    (!needsDistance || (distance != null && distance > 0))
            if (!valid) {
                mutable.value = f.copy(error = true)
                return
            }
            val meters = distance?.let { UnitConversion.distanceToMeters(it, prefs.settings.value.unit) }
            val entry =
                ManualCardio(
                    activity = activity,
                    title =
                        f.title
                            .trim()
                            .ifEmpty { defaultTitle }
                            .take(MAX_TEXT),
                    durationS = (minutes * SECONDS_PER_MINUTE).toInt(),
                    distanceM = if (needsDistance) meters else null,
                    effort = f.effort.toDouble(),
                    result = if (activity == CardioActivity.MATCH) f.result.trim().take(MAX_TEXT) else "",
                    notes = f.notes.trim(),
                )
            viewModelScope.launch {
                val saved = saver.save(entry)
                if (saved == null) mutable.value = f.copy(catalogMissing = true) else onSaved(saved.first, saved.second)
            }
        }
    }
