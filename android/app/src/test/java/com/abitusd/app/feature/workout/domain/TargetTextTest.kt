package com.abitusd.app.feature.workout.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TargetTextTest {
    private val es =
        TargetStrings(
            today = "A levantar hoy: %1\$s",
            load = "%1\$s kg",
            addedLoad = "%1\$s kg en lastre",
            reps = "%1\$d reps",
            repsRange = "%1\$d-%2\$d reps",
            seconds = "%1\$d s",
            rpe = "RPE %1\$s",
            rir = "RIR %1\$d",
            times = " x ",
            separator = ", ",
        )

    private fun kg(value: Double) =
        if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString().replace('.', ',')
        }

    private fun text(target: ExerciseTarget) = TargetText.format(target, es, ::kg)

    @Test
    fun addedLoadAlone() {
        assertEquals("A levantar hoy: 30 kg en lastre", text(ExerciseTarget(loadKg = 30.0, addedLoad = true)))
    }

    @Test
    fun loadRangeAndRpe() {
        val target = ExerciseTarget(loadKg = 82.5, repsLow = 8, repsHigh = 12, rpe = 8.0)
        assertEquals("A levantar hoy: 82,5 kg x 8-12 reps, RPE 8", text(target))
    }

    @Test
    fun repsAndRirWithoutLoad() {
        assertEquals("A levantar hoy: 10 reps, RIR 2", text(ExerciseTarget(repsLow = 10, repsHigh = 10, rir = 2)))
    }

    @Test
    fun onlyNotesShowNoLine() {
        assertNull(text(ExerciseTarget(notes = "Pausa abajo")))
    }
}
