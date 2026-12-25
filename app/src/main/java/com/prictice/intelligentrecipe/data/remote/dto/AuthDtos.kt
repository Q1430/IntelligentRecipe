package com.prictice.intelligentrecipe.data.remote.dto

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class LogoutRequest(
    val refreshToken: String? = null
)

/**
 * 后端 /api/auth/login、/register、/refresh 统一返回的双令牌数据体
 */
data class AuthTokenDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long
)

/**
 * 后端 /api/auth/server-time 返回的服务器 UTC 毫秒时间戳，供客户端校时防签名漂移
 */
data class ServerTimeDto(
    val timestampMs: Long
)
