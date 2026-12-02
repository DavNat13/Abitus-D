package com.abitusd.app.feature.settings.data

import com.abitusd.app.core.network.AccountApi
import com.abitusd.app.core.network.ApiResult
import com.abitusd.app.core.network.apiCall
import com.abitusd.app.core.network.dto.ActiveDeviceDto
import com.abitusd.app.core.network.dto.ChangePasswordRequest
import com.abitusd.app.core.network.toUnit
import com.abitusd.app.core.security.HealthKeys
import com.abitusd.app.core.session.SessionManager
import com.abitusd.app.feature.auth.data.LocalDataCleaner
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Password change, active devices and remote sign-out (Phase 9 settings). */
@Singleton
class SecurityRepository
    @Inject
    constructor(
        private val api: AccountApi,
        private val healthKeys: HealthKeys,
        private val localData: LocalDataCleaner,
        private val sessions: SessionManager,
    ) {
        /**
         * Changes the password and wraps the health key with the new one so other devices can
         * still open the health data. If the rewrap fails now, signing in again here repairs it.
         */
        suspend fun changePassword(
            current: String,
            new: String,
        ): ApiResult<Unit> =
            withContext(NonCancellable) {
                apiCall { api.changePassword(ChangePasswordRequest(current, new)) }.also {
                    if (it is ApiResult.Success && healthKeys.hasKey()) healthKeys.rewrap(new)
                }
            }.toUnit()

        suspend fun devices(): ApiResult<List<ActiveDeviceDto>> = apiCall { api.devices() }

        suspend fun revoke(id: String): ApiResult<Unit> = apiCall { api.revokeDevice(id) }

        /** Ends every session, this one included, so the device is cleared like a sign-out. */
        suspend fun signOutEverywhere(): ApiResult<Unit> =
            withContext(NonCancellable) {
                apiCall { api.logoutAll() }.also {
                    if (it is ApiResult.Success) {
                        localData.clear()
                        sessions.clear()
                    }
                }
            }.toUnit()
    }
