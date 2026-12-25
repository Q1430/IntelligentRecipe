package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AuthTokenDto
import com.prictice.intelligentrecipe.data.remote.dto.LoginRequest
import com.prictice.intelligentrecipe.data.remote.dto.LogoutRequest
import com.prictice.intelligentrecipe.data.remote.dto.RefreshTokenRequest
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.data.remote.dto.ServerTimeDto
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthTokenDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthTokenDto>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiResponse<Unit?>

    @GET("api/auth/server-time")
    suspend fun getServerTime(): ApiResponse<ServerTimeDto>
}

/**
 * 专供 TokenAuthenticator 同步刷新与签名校时使用的无鉴权 Retrofit 接口，避免循环依赖与递归 401
 */
interface AuthRefreshApi {
    @POST("api/auth/refresh")
    fun refreshTokenCall(@Body request: RefreshTokenRequest): Call<ApiResponse<AuthTokenDto>>

    @GET("api/auth/server-time")
    fun getServerTimeCall(): Call<ApiResponse<ServerTimeDto>>
}
