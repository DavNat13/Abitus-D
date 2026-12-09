package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.home.CardioStarter
import com.abitusd.app.feature.cardio.ui.hub.LocationGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Start of a GPS activity from the cardio tab and its screens: permission, refusal and running. */
class CardioStarterTest {
    private val launched = mutableListOf<Triple<CardioActivity, String, String>>()
    private var asked = 0
    private var opened = 0

    private fun starter(
        permission: Boolean,
        running: Boolean = false,
    ) = CardioStarter(
        LocationGate({ permission }, { asked++ }),
        { a, t, w -> launched += Triple(a, t, w) },
        { running },
        { opened++ },
    )

    @Test
    fun withPermissionOneTapStartsTheActivity() {
        starter(permission = true).start(CardioActivity.RUN)
        assertEquals(listOf(Triple(CardioActivity.RUN, "", "")), launched)
    }

    @Test
    fun withAnActivityRunningItOpensThatOne() {
        starter(permission = true, running = true).start(CardioActivity.WALK)
        assertTrue(launched.isEmpty())
        assertEquals(1, opened)
    }

    @Test
    fun withoutPermissionItExplainsAsksAndStartsWhenGranted() {
        val s = starter(permission = false)
        s.start(CardioActivity.RUN, "cooper", "")
        assertTrue(s.explain)
        s.continueExplain()
        assertFalse(s.explain)
        assertEquals(1, asked)
        s.onPermission(true)
        assertEquals(listOf(Triple(CardioActivity.RUN, "cooper", "")), launched)
        assertNull(s.denied)
    }

    @Test
    fun refusalLeavesTheNoticeAndCancelForgetsThePendingStart() {
        val s = starter(permission = false)
        s.start(CardioActivity.HIKE)
        s.continueExplain()
        s.onPermission(false)
        assertEquals(CardioActivity.HIKE, s.denied)
        s.start(CardioActivity.RIDE)
        assertNull(s.denied)
        s.dismissExplain()
        s.onPermission(true)
        assertTrue(launched.isEmpty())
    }
}
