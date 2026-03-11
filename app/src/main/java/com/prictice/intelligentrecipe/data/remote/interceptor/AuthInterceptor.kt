package com.prictice.intelligentrecipe.data.remote.interceptor

import com.prictice.intelligentrecipe.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
):Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // OkHttp 的拦截器是同步的，但 DataStore 是异步的。
        // 对于请求头组装这种必须等待的操作，使用 runBlocking 获取当前最新的 Token

        val token = runBlocking {
            tokenManager.tokenFlow.firstOrNull()
        }

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()){
            requestBuilder.addHeader("Authorization","Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }

}