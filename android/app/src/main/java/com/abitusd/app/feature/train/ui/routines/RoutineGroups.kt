package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.feature.workout.domain.Grouping
import java.util.UUID
import kotlinx.coroutines.flow.update

/** The group with [code]; a letter without a row is a plain superset, saved once it is edited. */
internal fun RoutineEditorState.group(code: String): RoutineGroupEntity =
    groups.firstOrNull { it.code == code }
        ?: RoutineGroupEntity(UUID.nameUUIDFromBytes("${routine.id}:$code".toByteArray()).toString(), routine.id, code, updatedAt = 0)

internal fun RoutineEditorState.withGroup(group: RoutineGroupEntity) =
    copy(groups = groups.filterNot { it.code == group.code } + group, changed = true)

/** Moves the exercise [id] into the group [code] (empty for none). */
internal fun RoutineEditorState.joined(
    id: String,
    code: String,
): RoutineEditorState {
    val index = items.indexOfFirst { it.id == id }
    if (index < 0) return this
    val next = Grouping.join(items, index, code, { it.groupId }, { item, c -> item.copy(groupId = c) })
    return copy(items = next, changed = true)
}

/** A new group of [kind] with the exercise [id]; returns it with the state. */
internal fun RoutineEditorState.withNewGroup(
    id: String,
    kind: String,
): Pair<RoutineEditorState, String> {
    val code = Grouping.nextCode(items.map { it.groupId }.toSet())
    val group = group(code).copy(kind = kind, timeCapS = DEFAULT_CAP_S.takeIf { kind == GroupKind.AMRAP })
    return joined(id, code).withGroup(group) to code
}

private const val DEFAULT_CAP_S = 600

internal fun RoutineEditorViewModel.join(
    id: String,
    code: String,
) = mutable.update { it.joined(id, code) }

internal fun RoutineEditorViewModel.newGroup(
    id: String,
    kind: String,
): String {
    val (next, code) = state.value.withNewGroup(id, kind)
    mutable.value = next
    return code
}

internal fun RoutineEditorViewModel.editGroup(group: RoutineGroupEntity) = mutable.update { it.withGroup(group) }
