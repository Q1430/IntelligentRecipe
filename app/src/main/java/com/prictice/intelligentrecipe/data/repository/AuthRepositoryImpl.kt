package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.SessionManager
import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.remote.api.AuthApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.LoginRequest
import com.prictice.intelligentrecipe.data.remote.dto.LogoutRequest
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Unit> {
        return safeApiCall {
            authApi.login(LoginRequest(username = username, password = password))
        }.map { tokens ->
            tokenManager.saveTokens(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                expiresInSeconds = tokens.expiresIn
            )
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<Unit> {
        return safeApiCall {
            authApi.register(RegisterRequest(username = username, email = email, password = password))
        }.map { tokens ->
            tokenManager.saveTokens(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                expiresInSeconds = tokens.expiresIn
            )
        }
    }

    override suspend fun logout() {
        val refreshToken = tokenManager.getRefreshTokenSync()
        // 尽量通知服务端吊销 AccessToken 与 RefreshToken，无论网络成败均清理本地会话
        safeUnitApiCall {
            authApi.logout(LogoutRequest(refreshToken = refreshToken))
        }
        tokenManager.clearToken()
        sessionManager.notifyLoggedOut()
    }

    override fun checkLoginStatus(): Flow<Boolean> = tokenManager.isLoggedInFlow
}
