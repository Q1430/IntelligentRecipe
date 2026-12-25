package com.prictice.intelligentrecipe.data.remote.interceptor

import com.prictice.intelligentrecipe.data.local.SessionManager
import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.remote.api.AuthRefreshApi
import com.prictice.intelligentrecipe.data.remote.dto.RefreshTokenRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 双令牌无感刷新器：
 * - 收到 401 时加锁串行刷新，防止多个并发请求同时消费一次性 Refresh Token 导致“刷新风暴”
 * - 刷新失败时清理本地凭据并通过 SessionManager 通知 UI 跳转登录
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager,
    private val authRefreshApi: AuthRefreshApi
) : Authenticator {

    companion object {
        private val SKIP_REFRESH_PATHS = setOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/auth/server-time"
        )
    }

    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (SKIP_REFRESH_PATHS.any { path.endsWith(it) }) {
            return null
        }

        // 单个请求最多自动重试一次，避免死循环
        if (responseCount(response) >= 2) {
            return null
        }

        // 游客态（无刷新令牌）不触发刷新，也不强制踢回登录
        val requestAuthHeader = response.request.header("Authorization")
        val requestToken = requestAuthHeader?.removePrefix("Bearer ")?.trim()

        synchronized(refreshLock) {
            val latestAccessToken = tokenManager.getAccessTokenSync()
            // 若内存中的 AccessToken 已与本次失败请求不同，说明并发线程已刷新成功，直接重放
            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestAccessToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshTokenSync()
            if (refreshToken.isNullOrBlank()) {
                return null
            }

            return try {
                val refreshResp = authRefreshApi
                    .refreshTokenCall(RefreshTokenRequest(refreshToken))
                    .execute()

                val body = refreshResp.body()
                val newTokens = body?.data
                if (refreshResp.isSuccessful && body?.code == 200 && newTokens != null) {
                    tokenManager.saveTokensBlocking(
                        accessToken = newTokens.accessToken,
                        refreshToken = newTokens.refreshToken,
                        expiresInSeconds = newTokens.expiresIn
                    )
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                } else {
                    val serverMsg = body?.message?.takeIf { it.isNotBlank() }
                    val reason = when {
                        refreshResp.code() == 403 || body?.code == 403 ->
                            serverMsg ?: "账号已被封禁或无权访问，请重新登录"
                        serverMsg != null -> serverMsg
                        else -> "登录状态已过期，请重新登录"
                    }
                    handleRefreshFailure(reason)
                    null
                }
            } catch (_: Exception) {
                // 网络异常不立即清空本地令牌，避免断网瞬间误登出
                null
            }
        }
    }

    private fun handleRefreshFailure(reason: String = "登录状态已过期，请重新登录") {
        tokenManager.clearTokenBlocking()
        sessionManager.notifySessionExpired(reason)
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
