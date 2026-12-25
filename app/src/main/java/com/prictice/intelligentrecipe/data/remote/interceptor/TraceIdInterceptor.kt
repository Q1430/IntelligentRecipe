package com.prictice.intelligentrecipe.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 全链路追踪拦截器：为每个请求自动附加 16 位 X-Request-Id（后端透传并写入 SLF4J MDC）
 */
@Singleton
class TraceIdInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = if (original.header("X-Request-Id").isNullOrBlank()) {
            val traceId = UUID.randomUUID().toString().replace("-", "").take(16)
            original.newBuilder()
                .header("X-Request-Id", traceId)
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
