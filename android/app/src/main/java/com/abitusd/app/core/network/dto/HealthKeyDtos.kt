package com.abitusd.app.core.network.dto

import kotlinx.serialization.Serializable

/** Wrapped health data key as stored on the server; both null when none exists yet. */
@Serializable
data class HealthKeyDto(
    val salt: String? = null,
    val wrapped: String? = null,
)

/** The password lets the server refuse a key wrapped with a mistyped one. */
@Serializable
data class SaveHealthKeyRequest(
    val password: String,
    val salt: String,
    val wrapped: String,
)

/** Password confirmation for destructive account actions. */
@Serializable
data class PasswordRequest(
    val password: String,
)
