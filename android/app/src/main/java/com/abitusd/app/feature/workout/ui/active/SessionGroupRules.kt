package com.abitusd.app.feature.workout.ui.active

import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.workout.domain.Grouping
import com.abitusd.app.feature.workout.domain.SessionGuards

/** A letter without a group row is a plain superset. */
internal fun ActiveSessionState.kindOf(code: String): String? =
    code.takeIf { it.isNotBlank() }?.let { c -> groups.firstOrNull { it.code == c }?.kind ?: GroupKind.SUPERSET }

internal fun ActiveSessionState.restAfter(
    set: SetEntity,
    block: ExerciseBlock?,
): Int {
    val code = block?.exercise?.groupId.orEmpty()
    val last = blocks.lastOrNull { it.exercise.groupId == code }?.exercise?.id == block?.exercise?.id
    val own = SessionGuards.restSeconds(set.restS, block?.defaultRestS)
    return Grouping.restSeconds(kindOf(code), last, groups.firstOrNull { it.code == code }?.restS, own)
}

/** In a superset the next exercise with work left opens after a set; null keeps the current one. */
internal fun ActiveSessionState.nextInSuperset(exerciseId: String): String? {
    val code = blocks.firstOrNull { it.exercise.id == exerciseId }?.exercise?.groupId.orEmpty()
    if (kindOf(code) == null) return null
    val members = blocks.filter { it.exercise.groupId == code }
    val at = members.indexOfFirst { it.exercise.id == exerciseId }
    return (members.drop(at + 1) + members.take(at)).firstOrNull { !it.finished }?.exercise?.id
}
