package com.abitusd.app.feature.auth.data

import android.content.Context
import com.abitusd.app.core.network.AccountApi
import com.abitusd.app.core.network.ApiResult
import com.abitusd.app.core.network.apiCall
import com.abitusd.app.core.network.dto.PasswordRequest
import com.abitusd.app.core.security.HealthKeys
import com.abitusd.app.core.session.SessionManager
import com.abitusd.app.core.sync.ExportOpener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Account data rights (Phase 9, 02q): full export and permanent deletion. */
@Singleton
class AccountData
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val api: AccountApi,
        private val healthKeys: HealthKeys,
        private val localData: LocalDataCleaner,
        private val sessions: SessionManager,
        private val rememberedEmail: com.abitusd.app.core.security.RememberedEmail,
    ) {
        /** Downloads every row of the account, opens the health data and writes it to the share cache. */
        suspend fun export(): ApiResult<File> =
            apiCall {
                val raw = api.export().use { it.string() }
                withContext(Dispatchers.Default) {
                    val readable = ExportOpener.open(raw, healthKeys.current())
                    val dir = File(context.cacheDir, "share").apply { mkdirs() }
                    File(dir, FILE_NAME).apply { writeText(readable) }
                }
            }

        /** Deletes the account on the server; on success nothing of it is left on the device. */
        suspend fun delete(password: String): ApiResult<Unit> =
            withContext(NonCancellable) {
                apiCall { api.deleteAccount(PasswordRequest(password)) }.also {
                    if (it is ApiResult.Success) {
                        localData.clear()
                        rememberedEmail.clear()
                        sessions.clear()
                    }
                }
            }

        private companion object {
            const val FILE_NAME = "abitus-d-export.json"
        }
    }
