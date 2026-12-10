package com.abitusd.app.feature.cardio.ui.summary

import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Section 20 checks 3 and 9: the contrast of the pairs the design uses, and the automatic titles. */
class ShareColorAndTitleTest {
    private val white = 0xFFFFFFFF.toInt()
    private val route = 0xFF0135A8.toInt()
    private val ink = 0xFF101632.toInt()

    @Test
    fun whiteTextReadsOnTheRouteBlue() {
        assertTrue(ShareColorMath.contrast(white, route) >= 10.0)
    }

    @Test
    fun brandInkReadsOnWhite() {
        assertTrue(ShareColorMath.contrast(ink, white) >= 4.5)
    }

    @Test
    fun routeBlueOnDarkInkIsTheDocumentedWarning() {
        // Section 17 and 21: the route blue on a dark ground is below the 3 to 1 asked for graphics, so the track carries it.
        assertTrue(ShareColorMath.contrast(route, ink) < 3.0)
    }

    @Test
    fun pillFillIsBlackUnderLightTextAndWhiteUnderDarkText() {
        assertEquals(0x66, ShareColorMath.pillFill(white) ushr 24)
        assertEquals(0x00, ShareColorMath.pillFill(white) and 0xFFFFFF)
        assertEquals(0x8C, ShareColorMath.pillFill(ink) ushr 24)
        assertEquals(0xFFFFFF, ShareColorMath.pillFill(ink) and 0xFFFFFF)
    }

    @Test
    fun automaticNameOfTheActivityIsNeverTheTitle() {
        val automatic = setOf("Carrera", "Run")
        assertEquals("", customTitle("Carrera", automatic))
        assertEquals("", customTitle(" run ", automatic))
        assertEquals("", customTitle("   ", automatic))
    }

    @Test
    fun poolSwimAndFieldTestsAreAutomaticTitles() {
        val ids = automaticTitleRes()
        assertTrue(R.string.swim_pool in ids)
        FieldTest.entries.forEach { assertTrue(it.name, it.label in ids) }
    }

    @Test
    fun presetAndPlanWorkoutsAreAutomaticTitleKeys() {
        val keys = WorkoutLabels.automaticKeys()
        assertTrue(listOf("6x400", "fartlek", "plan5-w1", "plan10-w8").all { it in keys })
    }

    @Test
    fun aPersonalNameIsKept() {
        assertEquals("Subida al pico", customTitle("  Subida al pico ", setOf("Carrera")))
    }
}
