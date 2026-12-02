package com.abitusd.app.core.security

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * End-to-end encryption of health data (Phase 9, 02q). Pure JVM, tested without a device.
 * - Data key: 32 random bytes, AES-256-GCM, never sent in clear.
 * - Wrapping key: PBKDF2-HMAC-SHA256 of the password with a random 16-byte salt and 600000
 *   iterations (OWASP Password Storage Cheat Sheet, PBKDF2-HMAC-SHA256 recommendation).
 * - Every blob is IV (12 bytes) + ciphertext + tag (128 bits), base64; the associated data
 *   binds a blob to its table and row so it cannot be moved to another one.
 */
object HealthCrypto {
    private const val KEY_BITS = 256
    private const val KEY_BYTES = 32
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val ITERATIONS = 600_000
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private val random = SecureRandom()

    fun newDataKey(): ByteArray = ByteArray(KEY_BYTES).also(random::nextBytes)

    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also(random::nextBytes)

    fun wrappingKey(
        password: String,
        salt: ByteArray,
        iterations: Int = ITERATIONS,
    ): SecretKey {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        try {
            val raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(raw, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    fun aes(raw: ByteArray): SecretKey = SecretKeySpec(raw, "AES")

    fun encrypt(
        key: SecretKey,
        plain: ByteArray,
        aad: String,
    ): String {
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad.toByteArray())
        return Base64.getEncoder().encodeToString(iv + cipher.doFinal(plain))
    }

    /** Null when the key is wrong, the blob was altered or it belongs to another row. */
    fun decrypt(
        key: SecretKey,
        blob: String,
        aad: String,
    ): ByteArray? =
        runCatching {
            val bytes = Base64.getDecoder().decode(blob)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, bytes, 0, IV_BYTES))
            cipher.updateAAD(aad.toByteArray())
            cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES)
        }.getOrNull()

    fun base64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    fun fromBase64(text: String): ByteArray? = runCatching { Base64.getDecoder().decode(text) }.getOrNull()
}
