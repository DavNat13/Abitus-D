package com.abitusd.app.core.security

import android.content.Context
import androidx.sqlite.execSQL
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver
import java.io.File

/**
 * Prepares the SQLCipher database before Room opens it:
 * - an existing plain database (installs before Phase 9) is exported into an encrypted copy
 *   with sqlcipher_export, keeping the schema version, so no unsynced row is lost;
 * - when the passphrase cannot be unwrapped (Keystore key lost), the unreadable database is
 *   removed and recreated empty; synced data comes back from the server.
 */
object DatabaseEncryption {
    private val PLAIN_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    private val SIDE_FILES = listOf("-wal", "-shm", "-journal")

    fun prepare(
        context: Context,
        name: String,
        cipher: TokenCipher,
    ): ByteArray {
        System.loadLibrary("sqlcipher")
        val file = context.getDatabasePath(name)
        val passphrase =
            DatabaseKey.passphrase(context, cipher) ?: run {
                delete(file)
                DatabaseKey.reset(context)
                DatabaseKey.passphrase(context, cipher)
            } ?: error("Keystore unavailable")
        if (isPlain(file)) encrypt(file, passphrase)
        return passphrase.toByteArray(Charsets.US_ASCII)
    }

    private fun isPlain(file: File): Boolean {
        if (!file.exists() || file.length() < PLAIN_HEADER.size) return false
        val header = ByteArray(PLAIN_HEADER.size)
        file.inputStream().use { it.read(header) }
        return header.contentEquals(PLAIN_HEADER)
    }

    private fun encrypt(
        plain: File,
        passphrase: String,
    ) {
        val target = File(plain.parentFile, "${plain.name}.enc")
        target.delete()
        // One connection for the whole export: ATTACH only lives on the connection that ran it.
        val connection = SQLCipherDriver(ByteArray(0), null, null).open(plain.path)
        try {
            val version =
                connection.prepare("PRAGMA user_version").use {
                    it.step()
                    it.getLong(0)
                }
            connection.execSQL("ATTACH DATABASE '${target.path}' AS encrypted KEY '$passphrase'")
            connection.prepare("SELECT sqlcipher_export('encrypted')").use { it.step() }
            connection.execSQL("PRAGMA encrypted.user_version = $version")
            connection.execSQL("DETACH DATABASE encrypted")
        } finally {
            connection.close()
        }
        delete(plain)
        check(target.renameTo(plain)) { "Could not replace the plain database" }
    }

    private fun delete(file: File) {
        file.delete()
        SIDE_FILES.forEach { File(file.path + it).delete() }
    }
}
