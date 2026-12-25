package com.prictice.intelligentrecipe.data.remote.interceptor

import com.prictice.intelligentrecipe.data.local.SessionManager
import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.remote.api.AuthRefreshApi
import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AuthTokenDto
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Call

class TokenAuthenticatorTest {

    private lateinit var tokenManager: TokenManager
    private lateinit var sessionManager: SessionManager
    private lateinit var authRefreshApi: AuthRefreshApi
    private lateinit var authenticator: TokenAuthenticator

    @Before
    fun setUp() {
        tokenManager = mockk(relaxed = true)
        sessionManager = mockk(relaxed = true)
        authRefreshApi = mockk()
        authenticator = TokenAuthenticator(tokenManager, sessionManager, authRefreshApi)
    }

    @Test
    fun `skips refresh when access token was already refreshed by concurrent thread`() {
        every { tokenManager.getAccessTokenSync() } returns "new_access_token"
        val failedResponse = build401Response(
            url = "http://localhost:8080/api/pantry",
            authHeader = "Bearer old_access_token"
        )

        val retried = authenticator.authenticate(null, failedResponse)

        assertEquals("Bearer new_access_token", retried?.header("Authorization"))
        verify(exactly = 0) { authRefreshApi.refreshTokenCall(any()) }
    }

    @Test
    fun `rotates tokens and retries request on successful refresh`() {
        every { tokenManager.getAccessTokenSync() } returns "old_access_token"
        every { tokenManager.getRefreshTokenSync() } returns "old_refresh_token"
        val call = mockk<Call<ApiResponse<AuthTokenDto>>>()
        every { authRefreshApi.refreshTokenCall(any()) } returns call
        every { call.execute() } returns retrofit2.Response.success(
            ApiResponse(
                code = 200,
                message = "刷新成功",
                data = AuthTokenDto("fresh_access", "fresh_refresh", 1800)
            )
        )

        val failedResponse = build401Response(
            url = "http://localhost:8080/api/users/me",
            authHeader = "Bearer old_access_token"
        )

        val retried = authenticator.authenticate(null, failedResponse)

        assertEquals("Bearer fresh_access", retried?.header("Authorization"))
        verify(exactly = 1) {
            tokenManager.saveTokensBlocking("fresh_access", "fresh_refresh", 1800)
        }
        verify(exactly = 0) { sessionManager.notifySessionExpired(any()) }
    }

    @Test
    fun `clears tokens and notifies session expired when refresh fails`() {
        every { tokenManager.getAccessTokenSync() } returns "old_access_token"
        every { tokenManager.getRefreshTokenSync() } returns "revoked_refresh_token"
        val call = mockk<Call<ApiResponse<AuthTokenDto>>>()
        every { authRefreshApi.refreshTokenCall(any()) } returns call
        every { call.execute() } returns retrofit2.Response.success(
            ApiResponse(code = 401, message = "刷新令牌已失效", data = null)
        )

        val failedResponse = build401Response(
            url = "http://localhost:8080/api/users/me",
            authHeader = "Bearer old_access_token"
        )

        val retried = authenticator.authenticate(null, failedResponse)

        assertNull(retried)
        verify(exactly = 1) { tokenManager.clearTokenBlocking() }
        verify(exactly = 1) { sessionManager.notifySessionExpired(any()) }
    }

    @Test
    fun `clears tokens and notifies banned message when refresh returns 403`() {
        every { tokenManager.getAccessTokenSync() } returns "old_access_token"
        every { tokenManager.getRefreshTokenSync() } returns "banned_user_refresh_token"
        val call = mockk<Call<ApiResponse<AuthTokenDto>>>()
        every { authRefreshApi.refreshTokenCall(any()) } returns call
        every { call.execute() } returns retrofit2.Response.success(
            ApiResponse(code = 403, message = "", data = null)
        )

        val failedResponse = build401Response(
            url = "http://localhost:8080/api/users/me",
            authHeader = "Bearer old_access_token"
        )

        val retried = authenticator.authenticate(null, failedResponse)

        assertNull(retried)
        verify(exactly = 1) { tokenManager.clearTokenBlocking() }
        verify(exactly = 1) { sessionManager.notifySessionExpired(match { it.contains("封禁") }) }
    }

    @Test
    fun `never refreshes for auth or server-time endpoints`() {
        val failedLogin = build401Response(
            url = "http://localhost:8080/api/auth/login",
            authHeader = null
        )
        val failedServerTime = build401Response(
            url = "http://localhost:8080/api/auth/server-time",
            authHeader = null
        )

        assertNull(authenticator.authenticate(null, failedLogin))
        assertNull(authenticator.authenticate(null, failedServerTime))
        verify(exactly = 0) { authRefreshApi.refreshTokenCall(any()) }
    }

    private fun build401Response(url: String, authHeader: String?): Response {
        val reqBuilder = Request.Builder().url(url)
        if (authHeader != null) {
            reqBuilder.header("Authorization", authHeader)
        }
        return Response.Builder()
            .request(reqBuilder.build())
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .build()
    }
}
