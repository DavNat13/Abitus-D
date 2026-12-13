package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.GroupKind
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupingTest {
    private fun join(
        items: List<String>,
        index: Int,
        code: String,
    ) = Grouping.join(items, index, code, { it.drop(1) }, { item, c -> item.take(1) + c })

    @Test
    fun aNewMemberSitsNextToItsGroup() = assertEquals(listOf("aA", "cA", "b"), join(listOf("aA", "b", "c"), 2, "A"))

    @Test
    fun leavingFromTheMiddleDoesNotSplitTheGroup() =
        assertEquals(listOf("aA", "cA", "b"), join(listOf("aA", "bA", "cA"), 1, ""))

    @Test
    fun theFirstFreeLetterNamesANewGroup() = assertEquals("B", Grouping.nextCode(setOf("A", "C")))

    @Test
    fun supersetsRestAtTheEndAndAmrapsNever() {
        assertEquals(0, Grouping.restSeconds(GroupKind.SUPERSET, false, 90, 60))
        assertEquals(90, Grouping.restSeconds(GroupKind.SUPERSET, true, 90, 60))
        assertEquals(0, Grouping.restSeconds(GroupKind.AMRAP, true, 90, 60))
        assertEquals(60, Grouping.restSeconds(null, true, 90, 60))
    }
}
