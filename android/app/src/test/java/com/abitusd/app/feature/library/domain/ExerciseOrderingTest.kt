package com.abitusd.app.feature.library.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseOrderingTest {
    private data class Row(
        val id: String,
        val own: Boolean = false,
    )

    private val rows = listOf(Row("a"), Row("b", own = true), Row("c"), Row("d", own = true), Row("e"))

    private fun arrange(
        favorites: Set<String> = emptySet(),
        onlyFavorites: Boolean = false,
        onlyOwn: Boolean = false,
    ) = ExerciseOrdering.arrange(rows, favorites, onlyFavorites, onlyOwn, { it.id }, { it.own }).map { it.id }

    @Test
    fun ownFirstThenFavoritesThenRest() {
        assertEquals(listOf("b", "d", "e", "a", "c"), arrange(favorites = setOf("e")))
    }

    @Test
    fun ownAndFavoriteAppearsOnce() {
        val result = arrange(favorites = setOf("b", "c"))
        assertEquals(listOf("b", "d", "c", "a", "e"), result)
        assertEquals(rows.size, result.size)
    }

    @Test
    fun onlyOwnKeepsOwn() {
        assertEquals(listOf("b", "d"), arrange(onlyOwn = true))
    }

    @Test
    fun onlyFavoritesIncludesOwnFavorites() {
        assertEquals(listOf("b", "c"), arrange(favorites = setOf("b", "c"), onlyFavorites = true))
    }
}
