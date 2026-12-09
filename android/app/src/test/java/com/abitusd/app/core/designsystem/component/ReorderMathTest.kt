package com.abitusd.app.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class ReorderMathTest {
    private val heights = listOf(100, 100, 200, 100)

    @Test
    fun staysUntilHalfOfTheNeighbourIsPassed() {
        assertEquals(ReorderMath.Step(0, 50f), ReorderMath.step(0, 50f, heights, 10f))
        assertEquals(ReorderMath.Step(0, -30f), ReorderMath.step(0, -30f, heights, 10f))
    }

    @Test
    fun swapsDownAndUpKeepingTheFingerOffset() {
        assertEquals(ReorderMath.Step(1, -40f), ReorderMath.step(0, 70f, heights, 10f))
        assertEquals(ReorderMath.Step(2, -30f), ReorderMath.step(3, -240f, heights, 10f))
    }

    @Test
    fun longDragCrossesSeveralItemsAndStopsAtTheEnds() {
        assertEquals(3, ReorderMath.step(0, 900f, heights, 10f).index)
        assertEquals(0, ReorderMath.step(3, -900f, heights, 10f).index)
    }

    @Test
    fun movedPlacesTheItemAndIgnoresInvalidPositions() {
        val list = listOf("a", "b", "c", "d")
        assertEquals(listOf("b", "c", "a", "d"), ReorderMath.moved(list, 0, 2))
        assertEquals(listOf("d", "a", "b", "c"), ReorderMath.moved(list, 3, 0))
        assertEquals(list, ReorderMath.moved(list, 1, 9))
        assertEquals(list, ReorderMath.moved(list, 2, 2))
    }
}
