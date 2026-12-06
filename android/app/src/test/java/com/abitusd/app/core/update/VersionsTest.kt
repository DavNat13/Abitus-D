package com.abitusd.app.core.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionsTest {
    @Test
    fun comparesSemanticVersions() {
        assertTrue(Versions.isNewer("1.0.0", "0.1.0"))
        assertTrue(Versions.isNewer("1.0.10", "1.0.9"))
        assertFalse(Versions.isNewer("1.0.0", "1.0.0"))
        assertFalse(Versions.isNewer("0.9.9", "1.0.0"))
        assertFalse(Versions.isNewer("latest", "1.0.0"))
        assertTrue(Versions.isNewer("1.1.0-rc1", "1.0.0"))
    }

    @Test
    fun crashReportLeavesMessagesOut() {
        val report = CrashLog.report(IllegalStateException("secret@gmail.com 72 kg", RuntimeException("token")))
        assertFalse(report.contains("secret@gmail.com"))
        assertFalse(report.contains("token"))
        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("Caused by: java.lang.RuntimeException"))
    }
}
