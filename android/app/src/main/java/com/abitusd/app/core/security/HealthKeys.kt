package com.abitusd.app.core.security

import android.content.Context
import com.abitusd.app.core.network.AccountApi
import com.abitusd.app.core.network.dto.SaveHealthKeyRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Singleton

/** Result of [HealthKeys.setup]; RESET means a new key replaced one the password cannot open. */
enum class HealthKeyResult { READY, CREATED, RESET, FAILED }

/**
 * Health data key of the signed-in account (02q). On the device it is kept wrapped by the
 * Keystore ([TokenCipher]); on the server only wrapped with the password-derived key.
 */
@Singleton
class HealthKeys
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val cipher: TokenCipher,
        private val api: AccountApi,
    ) {
        @Volatile private var cached: SecretKey? = null
        private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        fun current(): SecretKey? =
            cached ?: prefs
                .getString(ENTRY, null)
                ?.let(cipher::decrypt)
                ?.let(HealthCrypto::fromBase64)
                ?.let(HealthCrypto::aes)
                .also { cached = it }

        fun hasKey(): Boolean = current() != null

        /** Opens the account key with the password, or creates one. Needs network; never throws. */
        suspend fun setup(password: String): HealthKeyResult =
            withContext(Dispatchers.Default) {
                runCatching {
                    val remote = api.healthKey()
                    val salt = remote.salt?.let(HealthCrypto::fromBase64)
                    val opened =
                        if (salt != null && remote.wrapped != null) {
                            HealthCrypto.decrypt(HealthCrypto.wrappingKey(password, salt), remote.wrapped, AAD)
                        } else {
                            null
                        }
                    // After a password reset this device may still hold the key: wrap it again.
                    val local = current()?.encoded
                    when {
                        opened != null -> store(opened).let { HealthKeyResult.READY }
                        local != null -> if (upload(password, local)) HealthKeyResult.READY else HealthKeyResult.FAILED
                        !upload(password, HealthCrypto.newDataKey()) -> HealthKeyResult.FAILED
                        remote.wrapped == null -> HealthKeyResult.CREATED
                        else -> HealthKeyResult.RESET
                    }
                }.getOrDefault(HealthKeyResult.FAILED)
            }

        /** Wraps the current key with a new password (after a password change). */
        suspend fun rewrap(newPassword: String): Boolean =
            withContext(Dispatchers.Default) {
                val raw = current()?.encoded ?: return@withContext false
                runCatching { upload(newPassword, raw) }.getOrDefault(false)
            }

        fun clear() {
            cached = null
            prefs.edit().clear().apply()
        }

        private suspend fun upload(
            password: String,
            raw: ByteArray,
        ): Boolean {
            val salt = HealthCrypto.newSalt()
            val wrapped = HealthCrypto.encrypt(HealthCrypto.wrappingKey(password, salt), raw, AAD)
            val body = SaveHealthKeyRequest(password, HealthCrypto.base64(salt), wrapped)
            if (!api.saveHealthKey(body).isSuccessful) return false
            store(raw)
            return true
        }

        private fun store(raw: ByteArray) {
            prefs.edit().putString(ENTRY, cipher.encrypt(HealthCrypto.base64(raw))).apply()
            cached = HealthCrypto.aes(raw)
        }

        private companion object {
            const val PREFS = "health_key"
            const val ENTRY = "wrapped"
            const val AAD = "health-key"
        }
    }
