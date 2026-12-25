package com.prictice.intelligentrecipe.data.remote.interceptor

import com.prictice.intelligentrecipe.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private val SKIP_AUTH_PATHS = setOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
            "/api/auth/server-time"
        )
        private const val PUBLIC_FILES_PREFIX = "/api/files/public/"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        if (SKIP_AUTH_PATHS.any { path.endsWith(it) } ||
            path.startsWith(PUBLIC_FILES_PREFIX) ||
            originalRequest.header("Authorization") != null
        ) {
            return chain.proceed(originalRequest)
        }

        val token = tokenManager.getAccessTokenSync()
        val request = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }
}
