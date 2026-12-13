package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Unsaved routine editor content, kept as text so it survives the process being killed. */
@Serializable
data class RoutineDraft(
    val routine: RoutineEntity,
    val items: List<RoutineExerciseEntity>,
    val picking: Boolean = false,
    val groups: List<RoutineGroupEntity> = emptyList(),
) {
    fun applyTo(state: RoutineEditorState) =
        state.copy(routine = routine, items = items, picking = picking, groups = groups, changed = true)

    fun encode(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun of(state: RoutineEditorState) = RoutineDraft(state.routine, state.items, state.picking, state.groups)

        fun decode(text: String): RoutineDraft? = runCatching { json.decodeFromString(serializer(), text) }.getOrNull()
    }
}

/** Moves the item [id] by [delta] places; the list is unchanged when that falls outside it. */
internal fun List<RoutineExerciseEntity>.moved(
    id: String,
    delta: Int,
): List<RoutineExerciseEntity> {
    val from = indexOfFirst { it.id == id }
    val to = from + delta
    if (from < 0 || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}
