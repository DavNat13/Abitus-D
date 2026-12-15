package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetTypeRecordTest {
    private fun set(
        type: String,
        kg: Double,
    ) = SetEntity(
        id = type,
        sessionExerciseId = "e",
        exerciseId = "x",
        performedAt = 0,
        setIndex = 0,
        setType = type,
        reps = 3,
        loadKg = kg,
        completedAt = 1,
        updatedAt = 0,
    )

    @Test
    fun aHeavierNegativeIsNotARecord() {
        val done = listOf(set(SetType.NORMAL, 80.0), set(SetType.NEGATIVE, 120.0))
        val records = SessionStats.summary(0, 0, done, mapOf("x" to 90.0)).records
        assertTrue(records.isEmpty())
    }

    @Test
    fun theNewTypesCanBeChosen() {
        val added = listOf(SetType.CLUSTER, SetType.NEGATIVE, SetType.ISOMETRIC)
        assertEquals(added, SetType.ALL.takeLast(3))
    }
}
