package com.abitusd.app.feature.library.ui.list

import com.abitusd.app.core.database.catalog.ExerciseListRow
import com.abitusd.app.core.database.catalog.NamedRef

data class LibraryFilters(
    val disciplineId: Int? = null,
    val muscleId: Int? = null,
    val equipmentId: Int? = null,
    val difficulty: Int? = null,
    val favoritesOnly: Boolean = false,
    val ownOnly: Boolean = false,
) {
    val activeCount: Int
        get() = listOfNotNull(disciplineId, muscleId, equipmentId, difficulty).size + if (favoritesOnly) 1 else 0
}

data class LibraryState(
    val query: String = "",
    val filters: LibraryFilters = LibraryFilters(),
    val items: List<ExerciseListRow> = emptyList(),
    val disciplines: List<NamedRef> = emptyList(),
    val muscles: List<NamedRef> = emptyList(),
    val equipment: List<NamedRef> = emptyList(),
    val catalogEmpty: Boolean = false,
    val icons: Map<Int, String> = emptyMap(),
    val loading: Boolean = true,
)
