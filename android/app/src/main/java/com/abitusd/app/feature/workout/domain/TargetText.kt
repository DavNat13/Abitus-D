package com.abitusd.app.feature.workout.domain

/** Templates of the "A levantar hoy" line, read from resources by the screen. */
data class TargetStrings(
    val today: String,
    val load: String,
    val addedLoad: String,
    val reps: String,
    val repsRange: String,
    val seconds: String,
    val rpe: String,
    val rir: String,
    val times: String,
    val separator: String,
)

/**
 * Builds "A levantar hoy: 30 kg en lastre x 8-12 reps, RPE 8" from a target. Pure, so it is
 * tested with the real Spanish templates; [kg] formats a number of kilograms for the locale.
 */
object TargetText {
    fun format(
        target: ExerciseTarget,
        s: TargetStrings,
        kg: (Double) -> String,
    ): String? {
        val load = target.loadKg?.let { (if (target.addedLoad) s.addedLoad else s.load).format(kg(it)) }
        val amount =
            when {
                target.repsLow != null && target.repsHigh != null && target.repsLow != target.repsHigh -> {
                    s.repsRange.format(target.repsLow, target.repsHigh)
                }

                target.repsLow != null -> {
                    s.reps.format(target.repsLow)
                }

                target.durationS != null -> {
                    s.seconds.format(target.durationS)
                }

                else -> {
                    null
                }
            }
        val work = listOfNotNull(load, amount).joinToString(s.times).ifEmpty { null }
        val parts =
            listOfNotNull(work, target.rpe?.let { s.rpe.format(kg(it)) }, target.rir?.let { s.rir.format(it) })
        return if (parts.isEmpty()) null else s.today.format(parts.joinToString(s.separator))
    }
}
