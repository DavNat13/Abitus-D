package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.session.SetExportRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SetsCsvTest {
    private val session = "11111111-1111-4111-8111-111111111111"
    private val row =
        SetExportRow(
            session,
            "Pierna, \"pesada\"",
            1_700_000_000_000,
            1_700_000_360_000,
            "22222222-2222-4222-8222-222222222222",
            "33333333-3333-4333-8333-333333333333",
            0,
            "Back Squat",
            "44444444-4444-4444-8444-444444444444",
            1,
            "normal",
            "both",
            5,
            102.5,
            null,
            null,
            null,
            8.0,
            2,
            180,
            1_700_000_100_000,
            1_700_000_100_000,
            "linea 1\nlinea 2",
        )

    @Test
    fun roundTripKeepsIdsValuesAndText() {
        val batch = SetsCsv.read(SetsCsv.write(listOf(row, row)), now = 5)!!
        assertEquals(1, batch.sessions.size)
        assertEquals("Pierna, \"pesada\"", batch.sessions.single().title)
        assertEquals(1, batch.sets.size)
        val set = batch.sets.single()
        assertEquals(102.5, set.loadKg!!, 0.0)
        assertEquals(5, set.reps)
        assertEquals("linea 1\nlinea 2", set.notes)
        assertEquals(0, batch.skipped)
    }

    @Test
    fun rejectsForeignFilesAndBadLines() {
        assertNull(SetsCsv.read("Date,Workout Name,Exercise Name\n2024-01-01,A,B\n", 0))
        val bad = SetsCsv.write(listOf(row)) + Csv.line(listOf("not-an-id")) + "\r\n"
        assertEquals(1, SetsCsv.read(bad, 0)!!.skipped)
    }
}
