package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import kotlin.math.abs

/** A performed set seen as the typed fields, and back. Assistance is stored as negative added load. */
object SetValues {
    fun of(set: SetEntity) =
        PlannedSet(
            type = set.setType,
            repsMin = set.reps,
            loadKg = set.loadKg ?: set.addedLoadKg?.let(::abs),
            durationS = set.durationS,
            distanceM = set.distanceM,
            heightM = set.heightM,
            calories = set.calories,
            speedMps = set.speedMps,
            paceSPerKm = set.paceSPerKm,
            inclinePct = set.inclinePct,
            tempo = set.tempo,
            rpe = set.rpe,
            rir = set.rir,
            restS = set.restS,
        )

    /** [added] means the weight is lastre or assistance; [assisted] that it takes load away. */
    fun write(
        set: SetEntity,
        values: PlannedSet,
        added: Boolean,
        assisted: Boolean,
    ) = set.copy(
        reps = values.repsMin,
        loadKg = values.loadKg.takeUnless { added },
        addedLoadKg = values.loadKg?.takeIf { added }?.let { if (assisted) -it else it },
        durationS = values.durationS,
        distanceM = values.distanceM,
        heightM = values.heightM,
        calories = values.calories,
        speedMps = values.speedMps,
        paceSPerKm = values.paceSPerKm,
        inclinePct = values.inclinePct,
        tempo = values.tempo,
        rpe = values.rpe,
        rir = values.rir,
        restS = values.restS,
    )

    /** The measures a set already holds, so nothing recorded is ever hidden. */
    fun present(set: SetEntity): Set<Measure> {
        val values = of(set)
        return SetFieldText
            .fields(Measure.entries.toSet())
            .filter { SetFieldText.read(values, it).isNotEmpty() }
            .map { it.measure }
            .toSet()
    }
}
