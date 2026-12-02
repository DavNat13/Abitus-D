package com.abitusd.app.core.security

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver
import java.io.File

/**
 * Encrypted backups of the local database (Phase 9). A backup is a SQLCipher database keyed with
 * the account data key (the same key that protects health data end to end), so only a device
 * signed in to the same account can open it and no extra password has to be remembered.
 * Copies are made with sqlcipher_export on a single connection, keeping the schema version.
 */
object BackupCipher {
    /** SQLCipher raw key for 32 key bytes: x'<64 hex digits>', used as is (no key derivation). */
    fun rawKey(bytes: ByteArray): String = "x'" + bytes.joinToString("") { "%02X".format(it) } + "'"

    /** KEY clause value for ATTACH: a raw key goes in double quotes, a passphrase in single ones. */
    fun literal(key: String): String = if (key.startsWith("x'")) "\"$key\"" else "'$key'"

    /**
     * Copies [source] (opened with [sourceKey]) into a new [target] encrypted with [targetKey].
     * Keys are hex only (raw keys or the device passphrase), so they never break the SQL text.
     */
    fun copy(
        source: File,
        sourceKey: String,
        target: File,
        targetKey: String,
    ) {
        System.loadLibrary("sqlcipher")
        target.delete()
        val connection = SQLCipherDriver(sourceKey.toByteArray(Charsets.US_ASCII), null, null).open(source.path)
        try {
            val version = version(connection)
            connection.execSQL("ATTACH DATABASE '${target.path}' AS target KEY ${literal(targetKey)}")
            connection.prepare("SELECT sqlcipher_export('target')").use { it.step() }
            connection.execSQL("PRAGMA target.user_version = $version")
            connection.execSQL("DETACH DATABASE target")
        } finally {
            connection.close()
        }
    }

    /** Schema version of [file] opened with [key], or null when the key does not open it. */
    fun versionOf(
        file: File,
        key: String,
    ): Long? =
        runCatching {
            System.loadLibrary("sqlcipher")
            val connection = SQLCipherDriver(key.toByteArray(Charsets.US_ASCII), null, null).open(file.path)
            try {
                // Reading the schema fails with a wrong key ("file is not a database").
                connection.prepare("SELECT count(*) FROM sqlite_master").use { it.step() }
                version(connection)
            } finally {
                connection.close()
            }
        }.getOrNull()

    private fun version(connection: SQLiteConnection): Long =
        connection.prepare("PRAGMA user_version").use {
            it.step()
            it.getLong(0)
        }
}
