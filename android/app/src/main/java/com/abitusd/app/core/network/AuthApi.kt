package com.abitusd.app.core.network

import com.abitusd.app.core.network.dto.AcceptedDto
import com.abitusd.app.core.network.dto.EmailRequest
import com.abitusd.app.core.network.dto.LoginRequest
import com.abitusd.app.core.network.dto.ProfileDto
import com.abitusd.app.core.network.dto.RefreshRequest
import com.abitusd.app.core.network.dto.RegisterRequest
import com.abitusd.app.core.network.dto.ResetPasswordRequest
import com.abitusd.app.core.network.dto.TokensDto
import com.abitusd.app.core.network.dto.VerifyEmailRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

/** Public endpoints: no access token. */
interface PublicAuthApi {
    @POST("v1/auth/register")
    suspend fun register(
        @Body body: RegisterRequest,
    ): AcceptedDto

    @POST("v1/auth/verify-email")
    suspend fun verifyEmail(
        @Body body: VerifyEmailRequest,
    ): TokensDto

    @POST("v1/auth/resend-code")
    suspend fun resendCode(
        @Body body: EmailRequest,
    ): AcceptedDto

    @POST("v1/auth/login")
    suspend fun login(
        @Body body: LoginRequest,
    ): TokensDto

    @POST("v1/auth/refresh")
    suspend fun refresh(
        @Body body: RefreshRequest,
    ): TokensDto

    @POST("v1/auth/password/forgot")
    suspend fun forgotPassword(
        @Body body: EmailRequest,
    ): AcceptedDto

    @POST("v1/auth/password/reset")
    suspend fun resetPassword(
        @Body body: ResetPasswordRequest,
    ): AcceptedDto
}

/** Endpoints that need a session; the client adds and renews the access token. */
interface AccountApi {
    @GET("v1/me")
    suspend fun me(): ProfileDto

    @POST("v1/auth/logout")
    suspend fun logout(): AcceptedDto

    @GET("v1/me/health-key")
    suspend fun healthKey(): com.abitusd.app.core.network.dto.HealthKeyDto

    @PUT("v1/me/health-key")
    suspend fun saveHealthKey(
        @Body body: com.abitusd.app.core.network.dto.SaveHealthKeyRequest,
    ): retrofit2.Response<Unit>

    @GET("v1/me/devices")
    suspend fun devices(): List<com.abitusd.app.core.network.dto.ActiveDeviceDto>

    @retrofit2.http.DELETE("v1/me/devices/{id}")
    suspend fun revokeDevice(
        @retrofit2.http.Path("id") id: String,
    )

    @POST("v1/auth/logout-all")
    suspend fun logoutAll(): AcceptedDto

    @POST("v1/auth/password/change")
    suspend fun changePassword(
        @Body body: com.abitusd.app.core.network.dto.ChangePasswordRequest,
    ): AcceptedDto

    @GET("v1/me/export")
    suspend fun export(): okhttp3.ResponseBody

    @retrofit2.http.HTTP(method = "DELETE", path = "v1/me", hasBody = true)
    suspend fun deleteAccount(
        @Body body: com.abitusd.app.core.network.dto.PasswordRequest,
    )
}
