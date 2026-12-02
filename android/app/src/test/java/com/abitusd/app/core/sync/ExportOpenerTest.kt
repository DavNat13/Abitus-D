package com.abitusd.app.core.sync

import com.abitusd.app.core.security.HealthCrypto
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportOpenerTest {
    private val key = HealthCrypto.aes(HealthCrypto.newDataKey())

    private fun export(blob: String) =
        """{"exportedAt":"x","tables":{"body_measurements":[{"id":"m1","sealed":"$blob"}],"routines":[]}}"""

    @Test
    fun opensSealedRows() {
        val blob = HealthCrypto.encrypt(key, """{"weightKg":72.5}""".toByteArray(), "body_measurements:m1")
        val out = ExportOpener.open(export(blob), key)
        assertTrue(out.contains("\"weightKg\": 72.5"))
        assertTrue(!out.contains(blob))
    }

    @Test
    fun keepsBlobItCannotOpen() {
        val other = HealthCrypto.aes(HealthCrypto.newDataKey())
        val blob = HealthCrypto.encrypt(other, "{}".toByteArray(), "body_measurements:m1")
        assertTrue(ExportOpener.open(export(blob), key).contains(blob))
        assertTrue(ExportOpener.open(export(blob), null).contains(blob))
    }
}
