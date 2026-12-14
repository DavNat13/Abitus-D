package com.abitusd.app.core.sync

import org.junit.Assert.assertEquals
import org.junit.Test

class RejectedChangesTest {
    @Test
    fun `rejected ids are kept until the server accepts them`() {
        val first = RejectedChanges.merge(null, listOf("a"), listOf("b", "c"))
        assertEquals(2, RejectedChanges.count(first))
        val second = RejectedChanges.merge(first, listOf("b"), listOf("c"))
        assertEquals("c", second)
        assertEquals(0, RejectedChanges.count(RejectedChanges.merge(second, listOf("c"), emptyList())))
    }
}
