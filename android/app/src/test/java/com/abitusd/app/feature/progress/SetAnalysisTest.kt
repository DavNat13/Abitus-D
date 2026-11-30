package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.EffortBand
import com.abitusd.app.feature.progress.domain.RepBest
import com.abitusd.app.feature.progress.domain.SetAnalysis
import com.abitusd.app.feature.progress.domain.WorkSet
import org.junit.Assert.assertEquals
import org.junit.Test

class SetAnalysisTest {
    private fun set(
        reps: Int?,
        load: Double?,
        rpe: Double? = null,
        rir: Int? = null,
    ) = WorkSet("s", 0, reps, load, null, null, rpe, rir)

    @Test
    fun bandsFromRpeThenRir() {
        assertEquals(EffortBand.NEAR_FAILURE, SetAnalysis.band(set(5, 100.0, rpe = 9.0)))
        assertEquals(EffortBand.MODERATE, SetAnalysis.band(set(5, 100.0, rpe = 8.5)))
        assertEquals(EffortBand.EASY, SetAnalysis.band(set(5, 100.0, rpe = 6.5)))
        assertEquals(EffortBand.NEAR_FAILURE, SetAnalysis.band(set(5, 100.0, rir = 1)))
        assertEquals(EffortBand.MODERATE, SetAnalysis.band(set(5, 100.0, rir = 3)))
        assertEquals(EffortBand.EASY, SetAnalysis.band(set(5, 100.0, rir = 4)))
        // RPE wins over RIR.
        assertEquals(EffortBand.EASY, SetAnalysis.band(set(5, 100.0, rpe = 6.0, rir = 0)))
        assertEquals(EffortBand.UNKNOWN, SetAnalysis.band(set(5, 100.0)))
    }

    @Test
    fun distributionKeepsZeros() {
        val d = SetAnalysis.distribution(listOf(set(5, 1.0, rpe = 9.5), set(5, 1.0, rpe = 9.0), set(5, 1.0)))
        assertEquals(2, d[EffortBand.NEAR_FAILURE])
        assertEquals(0, d[EffortBand.MODERATE])
        assertEquals(1, d[EffortBand.UNKNOWN])
    }

    @Test
    fun repCurveKeepsTheHeaviestPerRepCount() {
        val sets = listOf(set(5, 80.0), set(5, 85.0), set(3, 90.0), set(15, 50.0), set(8, null))
        assertEquals(listOf(RepBest(3, 90.0), RepBest(5, 85.0)), SetAnalysis.repCurve(sets))
    }
}
