package com.abitusd.app.feature.data.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.security.BackupCipher
import com.abitusd.app.core.security.DatabaseKey
import com.abitusd.app.core.security.HealthKeys
import com.abitusd.app.core.security.TokenCipher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Outcome of a restore; on success the app restarts with the restored data. */
enum class RestoreResult { DONE, NO_KEY, WRONG_ACCOUNT, NEWER_APP, FAILED }

/**
 * Encrypted local backups (Phase 9): one file with the whole local database, keyed with the
 * account data key. Writing never stops the app; restoring replaces the database and restarts.
 */
@Singleton
class BackupRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val cipher: TokenCipher,
        private val healthKeys: HealthKeys,
    ) {
        private val dbFile get() = context.getDatabasePath(AbitusDatabase.NAME)

        fun available(): Boolean = healthKeys.hasKey()

        /** Writes a backup to [uri]. False when there is no account key on this device yet. */
        suspend fun backupTo(uri: Uri): Boolean =
            withContext(Dispatchers.IO) {
                val temp = snapshot() ?: return@withContext false
                try {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                        temp.inputStream().use { it.copyTo(out) }
                    } ?: error("no output")
                } finally {
                    temp.delete()
                }
                true
            }

        /** Encrypted copy of the live database in the cache, or null without an account key. */
        private fun snapshot(): File? {
            val key = healthKeys.current()?.encoded
            val passphrase = DatabaseKey.passphrase(context, cipher)
            if (key == null || passphrase == null) return null
            val temp = File(context.cacheDir, "backup-${System.nanoTime()}.abk")
            BackupCipher.copy(dbFile, passphrase, temp, BackupCipher.rawKey(key))
            return temp
        }

        suspend fun restoreFrom(uri: Uri): RestoreResult =
            withContext(Dispatchers.IO) {
                val key = healthKeys.current()?.encoded ?: return@withContext RestoreResult.NO_KEY
                val passphrase = DatabaseKey.passphrase(context, cipher) ?: return@withContext RestoreResult.FAILED
                val incoming = File(context.cacheDir, "restore.abk")
                val rebuilt = File(dbFile.parentFile, "${dbFile.name}.restore")
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        incoming.outputStream().use { input.copyTo(it) }
                    } ?: return@withContext RestoreResult.FAILED
                    val raw = BackupCipher.rawKey(key)
                    val version =
                        BackupCipher.versionOf(incoming, raw) ?: return@withContext RestoreResult.WRONG_ACCOUNT
                    val current = BackupCipher.versionOf(dbFile, passphrase) ?: return@withContext RestoreResult.FAILED
                    if (version > current) return@withContext RestoreResult.NEWER_APP
                    BackupCipher.copy(incoming, raw, rebuilt, passphrase)
                    database.close()
                    SIDE_FILES.forEach { File(dbFile.path + it).delete() }
                    check(dbFile.delete() && rebuilt.renameTo(dbFile)) { "swap failed" }
                    RestoreResult.DONE
                } finally {
                    incoming.delete()
                    rebuilt.delete()
                }
            }

        /** Starts the app again so Room opens the restored file (and migrates it if older). */
        fun restart() {
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
            context.startActivity(Intent.makeRestartActivityTask(launch.component))
            Runtime.getRuntime().exit(0)
        }

        /** Weekly backup into the folder the person picked; replaces the previous weekly file. */
        suspend fun backupToFolder(tree: Uri): Boolean =
            withContext(Dispatchers.IO) {
                val target = BackupFolder.weeklyFile(context, tree) ?: return@withContext false
                backupTo(target)
            }

        private companion object {
            val SIDE_FILES = listOf("-wal", "-shm", "-journal")
        }
    }
