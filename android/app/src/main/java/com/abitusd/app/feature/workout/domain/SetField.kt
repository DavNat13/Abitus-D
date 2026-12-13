package com.abitusd.app.feature.workout.domain

import kotlin.math.roundToInt

/**
 * One typed field of a set. The screen shows friendly units (cm, km/h, minutes per km); the set
 * keeps SI units. Every field is written by hand and may be empty (19h).
 */
enum class SetField(
    val measure: Measure,
    val keyboard: FieldKeyboard,
) {
    REPS_MIN(Measure.REPS, FieldKeyboard.WHOLE),
    REPS_MAX(Measure.REPS, FieldKeyboard.WHOLE),
    DURATION(Measure.DURATION, FieldKeyboard.WHOLE),
    DISTANCE(Measure.DISTANCE, FieldKeyboard.DECIMAL),
    LOAD(Measure.LOAD, FieldKeyboard.DECIMAL),
    TEMPO(Measure.TEMPO, FieldKeyboard.TEXT),
    HEIGHT(Measure.HEIGHT, FieldKeyboard.DECIMAL),
    CALORIES(Measure.CALORIES, FieldKeyboard.WHOLE),
    SPEED(Measure.SPEED, FieldKeyboard.DECIMAL),
    PACE(Measure.PACE, FieldKeyboard.TEXT),
    INCLINE(Measure.INCLINE, FieldKeyboard.DECIMAL),
    RPE(Measure.RPE, FieldKeyboard.DECIMAL),
    RIR(Measure.RIR, FieldKeyboard.WHOLE),
}

enum class FieldKeyboard { WHOLE, DECIMAL, TEXT }

/** Text of the fields of a [PlannedSet] and back; values outside the range are clamped. */
object SetFieldText {
    private const val CM_PER_M = 100.0
    private const val KMH_PER_MPS = 3.6
    private const val S_PER_MIN = 60
    private const val MAX_TEMPO = 12
    private const val MAX_EFFORT = 10.0

    fun read(
        set: PlannedSet,
        field: SetField,
    ): String =
        when (field) {
            SetField.REPS_MIN -> set.repsMin?.toString()
            SetField.REPS_MAX -> set.repsMax?.takeIf { it != set.repsMin }?.toString()
            SetField.DURATION -> set.durationS?.toString()
            SetField.DISTANCE -> set.distanceM?.let(::number)
            SetField.LOAD -> set.loadKg?.let(::number)
            SetField.TEMPO -> set.tempo
            SetField.HEIGHT -> set.heightM?.let { number(it * CM_PER_M) }
            SetField.CALORIES -> set.calories?.toString()
            SetField.SPEED -> set.speedMps?.let { number(it * KMH_PER_MPS) }
            SetField.PACE -> set.paceSPerKm?.let { "%d:%02d".format(it / S_PER_MIN, it % S_PER_MIN) }
            SetField.INCLINE -> set.inclinePct?.let(::number)
            SetField.RPE -> set.rpe?.let(::number)
            SetField.RIR -> set.rir?.toString()
        }.orEmpty()

    /** Whether [text] may be typed: RPE and RIR stop at 10. */
    fun accepts(
        field: SetField,
        text: String,
    ): Boolean {
        if (field != SetField.RPE && field != SetField.RIR) return true
        if (text.isEmpty()) return true
        val value = text.replace(',', '.').toDoubleOrNull() ?: return false
        return value in 0.0..MAX_EFFORT
    }

    fun write(
        set: PlannedSet,
        field: SetField,
        text: String,
    ): PlannedSet {
        val whole = text.trim().toIntOrNull()
        val decimal = text.trim().replace(',', '.').toDoubleOrNull()
        return when (field) {
            SetField.REPS_MIN -> minimumReps(set, whole?.coerceIn(0, 1000))
            SetField.REPS_MAX -> set.copy(repsMax = whole?.coerceIn(0, 1000))
            SetField.DURATION -> set.copy(durationS = whole?.coerceIn(0, 86_400))
            SetField.DISTANCE -> set.copy(distanceM = decimal?.coerceIn(0.0, 1_000_000.0))
            SetField.LOAD -> set.copy(loadKg = decimal?.coerceIn(0.0, 2000.0))
            SetField.TEMPO -> set.copy(tempo = text.take(MAX_TEMPO))
            SetField.HEIGHT -> set.copy(heightM = decimal?.let { (it / CM_PER_M).coerceIn(0.0, 20.0) })
            SetField.CALORIES -> set.copy(calories = whole?.coerceIn(0, 100_000))
            SetField.SPEED -> set.copy(speedMps = decimal?.let { (it / KMH_PER_MPS).coerceIn(0.0, 100.0) })
            SetField.PACE -> set.copy(paceSPerKm = seconds(text))
            SetField.INCLINE -> set.copy(inclinePct = decimal?.coerceIn(-50.0, 100.0))
            SetField.RPE -> set.copy(rpe = decimal?.coerceIn(0.0, MAX_EFFORT))
            SetField.RIR -> set.copy(rir = whole?.coerceIn(0, 10))
        }
    }

    /** A fixed number follows the field; a range keeps its top unless it falls below the bottom. */
    private fun minimumReps(
        set: PlannedSet,
        reps: Int?,
    ): PlannedSet {
        val top = set.repsMax?.takeIf { it != set.repsMin && reps != null && it > reps }
        return set.copy(repsMin = reps, repsMax = top)
    }

    /** The fields of the chosen [measures], in screen order. */
    fun fields(measures: Set<Measure>): List<SetField> = SetField.entries.filter { it.measure in measures }

    /** "5:30" or plain seconds. */
    private fun seconds(text: String): Int? {
        val parts = text.trim().split(':').map { it.toIntOrNull() ?: return null }
        val total = if (parts.size == 2) parts[0] * S_PER_MIN + parts[1] else parts.singleOrNull()
        return total?.coerceIn(0, 36_000)
    }

    private fun number(value: Double): String {
        val rounded = (value * CM_PER_M).roundToInt() / CM_PER_M
        return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    }
}
