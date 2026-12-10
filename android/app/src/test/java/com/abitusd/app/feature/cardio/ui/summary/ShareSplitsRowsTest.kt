package com.abitusd.app.feature.cardio.ui.summary

import com.abitusd.app.core.i18n.DistanceUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Splits with a long ride (section 17): every row stays in the safe zone, and the rows are grouped into blocks. */
class ShareSplitsRowsTest {
    private val tolerance = 1.5f

    @Test
    fun hundredSplitsKeepEveryRowInsideTheSafeZone() {
        for (format in ShareFormat.entries) {
            val f = frameOf(format)
            placed(ShareLayout.Splits, testCard(splits = 100), format).forEach { p ->
                val b = p.box
                val inside =
                    b.left >= f.left - tolerance && b.right <= f.right + tolerance &&
                        b.top >= f.z0 - tolerance && b.bottom <= f.z1 + tolerance
                assertTrue("$format outside the zone: $p", inside)
            }
        }
    }

    @Test
    fun storyDrawsTwelveRowsAndNoFormatDrawsMore() {
        for (format in ShareFormat.entries) {
            val rows = placed(ShareLayout.Splits, testCard(splits = 100), format).count { it is Placed.Bar && it.tone == Tone.ROUTE }
            assertTrue("$format draws $rows rows", rows <= ShareLayoutSplits.MAX_ROWS)
        }
        assertEquals(12, placed(ShareLayout.Splits, testCard(splits = 100)).count { it is Placed.Bar && it.tone == Tone.ROUTE })
    }

    @Test
    fun blocksAverageTheirPaceAndAreLabelledWithTheirLastKilometre() {
        val splits = (1..4).map { ShareSplit("$it", 300.0 + 60.0 * (it - 1), DistanceUnit.KM) }
        val rows = ShareLayoutSplits.blocks(splits, 2)
        assertEquals(listOf("2", "4"), rows.map { it.label })
        assertEquals(330.0, rows[0].secondsPerKm, 0.001)
        assertEquals(450.0, rows[1].secondsPerKm, 0.001)
    }

    @Test
    fun sixtySplitsMakeTwelveBlocksOfFiveAndShortListsAreNotGrouped() {
        val ride = (1..60).map { ShareSplit("$it", 300.0, DistanceUnit.KM) }
        assertEquals(12, ShareLayoutSplits.blocks(ride, 12).size)
        assertEquals(ride.take(5), ShareLayoutSplits.blocks(ride.take(5), 12))
    }
}
