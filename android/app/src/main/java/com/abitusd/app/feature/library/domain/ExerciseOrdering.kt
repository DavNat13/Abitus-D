package com.abitusd.app.feature.library.domain

/**
 * Library order: own exercises, then favorites, then the rest. Each row appears once and keeps its
 * original (alphabetical) order inside its group. Filters narrow the list before ordering.
 */
object ExerciseOrdering {
    fun <T> arrange(
        items: List<T>,
        favorites: Set<String>,
        onlyFavorites: Boolean,
        onlyOwn: Boolean,
        id: (T) -> String,
        isOwn: (T) -> Boolean,
    ): List<T> =
        items
            .filter { (!onlyOwn || isOwn(it)) && (!onlyFavorites || id(it) in favorites) }
            .sortedBy {
                when {
                    isOwn(it) -> 0
                    id(it) in favorites -> 1
                    else -> 2
                }
            }
}
