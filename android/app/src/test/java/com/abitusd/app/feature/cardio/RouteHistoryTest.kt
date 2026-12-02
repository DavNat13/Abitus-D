package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.PastRoute
import com.abitusd.app.feature.cardio.domain.RouteHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteHistoryTest {
    private val home = -33.45 to -70.66
    private val park = -33.46 to -70.66

    private fun run(
        id: String,
        at: Long,
        km: Double,
        start: Pair<Double, Double> = home,
        end: Pair<Double, Double> = park,
        efforts: String = "[]",
    ) = PastRoute(id, at, km * 1000, (km * 300).toInt(), start, end, efforts)

    @Test
    fun matchesStartEndAndDistance() {
        val target = run("a", 3, 5.0)
        val others =
            listOf(
                run("b", 1, 5.1),
                run("c", 2, 5.6),
                run("d", 4, 5.0, start = park, end = home),
                target,
            )
        assertEquals(listOf("b", "a"), RouteHistory.sameRoute(target, others).map { it.sessionId })
    }

    @Test
    fun predictionMovesOnlyWhenRecordsImprove() {
        val runs =
            listOf(
                run("a", 1, 5.0, efforts = """[{"m":5000.0,"s":1500.0}]"""),
                run("b", 2, 5.0, efforts = """[{"m":5000.0,"s":1550.0}]"""),
                run("c", 3, 5.0, efforts = """[{"m":5000.0,"s":1440.0}]"""),
            )
        val line = RouteHistory.fiveKOverTime(runs)
        assertEquals(listOf(1L, 3L), line.map { it.first })
        assertEquals(1440.0, line.last().second, 0.01)
    }
}
