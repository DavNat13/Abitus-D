package com.abitusd.app.core.database.catalog

/** Row of the library list with the name already resolved for the locale. */
data class ExerciseListRow(
    val id: String,
    val isOwn: Boolean,
    val disciplineId: Int,
    val difficulty: Int,
    val name: String,
    val searchName: String,
)

/** Catalog id of a slug. */
data class SlugId(
    val id: String,
    val slug: String,
)

/** Icon key of a discipline (seed field icon). */
data class DisciplineIcon(
    val id: Int,
    val iconKey: String,
)

data class NamedRef(
    val id: Int,
    val name: String,
)

/** One row per exercise and piece of equipment (equipment columns null when it needs none). */
data class ExerciseFactRow(
    val slug: String,
    val metricType: String,
    val name: String,
    val equipmentSlug: String?,
    val equipmentName: String?,
)
