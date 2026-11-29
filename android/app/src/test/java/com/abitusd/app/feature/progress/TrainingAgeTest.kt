package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.TrainingAgeCalc
import com.abitusd.app.feature.progress.domain.TrainingLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class TrainingAgeTest {
    private val zone = ZoneOffset.UTC
    private val now =
        LocalDate
            .of(2026, 11, 29)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

    private fun at(date: String) =
        LocalDate
            .parse(date)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

    @Test
    fun noEvidenceIsNone() {
        val age = TrainingAgeCalc.of(emptyList(), null, now, zone)
        assertEquals(TrainingLevel.NONE, age.level)
        assertNull(age.loggedMonths)
        assertEquals(0.0, age.perWeek, 0.0)
    }

    @Test
    fun loggedMonthsAndFrequency() {
        // First session 5 months and 28 days ago: 5 whole months, still a beginner.
        // Sixteen sessions in the last 8 weeks: 2.0 per week.
        val recent = (1..16).map { now - it * 3L * 86_400_000L }
        val age = TrainingAgeCalc.of(recent + at("2026-06-01"), null, now, zone)
        assertEquals(5, age.loggedMonths)
        assertEquals(TrainingLevel.BEGINNER, age.level)
        assertEquals(2.0, age.perWeek, 1e-9)
        assertEquals(LocalDate.of(2026, 6, 1), age.firstSession)
    }

    @Test
    fun boundariesUseTheLongerBasis() {
        // Exactly 6 months logged: intermediate. 24 months: still intermediate; 25: advanced.
        assertEquals(TrainingLevel.INTERMEDIATE, TrainingAgeCalc.of(listOf(at("2026-05-29")), null, now, zone).level)
        assertEquals(TrainingLevel.INTERMEDIATE, TrainingAgeCalc.of(listOf(at("2024-11-29")), null, now, zone).level)
        assertEquals(TrainingLevel.ADVANCED, TrainingAgeCalc.of(listOf(at("2024-10-29")), null, now, zone).level)
        // One logged month but three reported years: the longer basis wins (36 months).
        val reported = TrainingAgeCalc.of(listOf(at("2026-10-29")), 3, now, zone)
        assertEquals(1, reported.loggedMonths)
        assertEquals(TrainingLevel.ADVANCED, reported.level)
    }
}
