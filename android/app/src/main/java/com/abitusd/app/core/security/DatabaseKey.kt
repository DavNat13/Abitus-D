package com.abitusd.app.core.security

import android.content.Context
import java.security.SecureRandom

/**
 * Passphrase of the encrypted local database (SQLCipher): 32 random bytes as hex, stored
 * wrapped by [TokenCipher] (AES-256-GCM, key in the Android Keystore). Plain preferences are
 * used because Room is built synchronously; the stored value is ciphertext only.
 */
object DatabaseKey {
    private const val PREFS = "database_key"
    private const val ENTRY = "wrapped"
    private const val KEY_BYTES = 32

    /** Returns the passphrase, or null when the Keystore key was lost and it cannot be unwrapped. */
    fun passphrase(
        context: Context,
        cipher: TokenCipher,
    ): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(ENTRY, null)?.let { return cipher.decrypt(it) }
        val bytes = ByteArray(KEY_BYTES).also(SecureRandom()::nextBytes)
        val hex = bytes.joinToString("") { "%02x".format(it) }
        prefs.edit().putString(ENTRY, cipher.encrypt(hex)).commit()
        return hex
    }

    /** Forgets the wrapped passphrase so a new one is created with a fresh database. */
    fun reset(context: Context) {
        context
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }
}
