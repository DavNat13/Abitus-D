package com.abitusd.app.feature.auth.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.security.HealthKeyResult
import com.abitusd.app.core.security.HealthKeys
import com.abitusd.app.core.sync.SyncScheduler
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Turns on end-to-end encryption of health data with the account password (02q) and pushes
 * every health row again sealed, replacing any copy the server kept in clear.
 */
@Singleton
class HealthEncryption
    @Inject
    constructor(
        private val keys: HealthKeys,
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
    ) {
        val enabled: Boolean get() = keys.hasKey()

        suspend fun enable(password: String): HealthKeyResult {
            val result = keys.setup(password)
            if (result != HealthKeyResult.FAILED) {
                database.healthResealDao().run {
                    measurements()
                    cardio()
                    athlete()
                }
                sync.requestSync()
            }
            return result
        }
    }
