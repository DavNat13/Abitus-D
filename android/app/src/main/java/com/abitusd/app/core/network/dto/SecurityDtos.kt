package com.abitusd.app.core.network.dto

import kotlinx.serialization.Serializable

/** Device with an open session (GET /v1/me/devices). */
@Serializable
data class ActiveDeviceDto(
    val id: String,
    val name: String,
    val appVersion: String,
    val lastSeenAt: String,
    val current: Boolean = false,
)

@Serializable
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
)
