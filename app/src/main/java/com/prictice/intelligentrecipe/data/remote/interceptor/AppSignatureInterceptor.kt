package com.prictice.intelligentrecipe.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.Buffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Android 客户端 HMAC-SHA256 请求签名与防重放网络拦截器（v2.1 规范）：
 * - 安装于 NetworkInterceptor 层，确保 TokenAuthenticator 401 重试等每一次真实网络请求都生成全新 X-Nonce 与签名，杜绝重放冲突
 * - 免签路径：/api/auth/server-time、/api/files/public/ **、/actuator/health 与 OPTIONS 请求
 * - 规范串：METHOD + "\n" + URI + "\n" + SortedQuery + "\n" + PayloadDigest + "\n" + Timestamp + "\n" + Nonce
 *   - 普通请求：PayloadDigest = SHA256(body)（小写十六进制）
 *   - multipart/ * 请求：PayloadDigest = "MULTIPART:" + ContentLength（免缓冲验签）
 */
class AppSignatureInterceptor(
    private val serverClockManager: ServerClockManager,
    private val enabled: Boolean,
    private val appId: String,
    private val secret: String,
    private val nonceGenerator: () -> String = { UUID.randomUUID().toString().replace("-", "") }
) : Interceptor {

    companion object {
        const val HEADER_APP_ID = "X-App-Id"
        const val HEADER_TIMESTAMP = "X-Timestamp"
        const val HEADER_NONCE = "X-Nonce"
        const val HEADER_SIGNATURE = "X-Signature"

        private val EXACT_EXEMPT_PATHS = setOf(
            "/api/auth/server-time",
            "/actuator/health"
        )
        private const val PUBLIC_FILES_PREFIX = "/api/files/public/"
        private const val EMPTY_SHA256 =
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"

        fun isExempt(request: Request): Boolean {
            if (request.method.equals("OPTIONS", ignoreCase = true)) return true
            val path = request.url.encodedPath
            return path in EXACT_EXEMPT_PATHS || path.startsWith(PUBLIC_FILES_PREFIX)
        }

        internal fun buildSortedQuery(encodedQuery: String?): String {
            if (encodedQuery.isNullOrEmpty()) return ""
            return encodedQuery
                .split("&")
                .filter { it.isNotEmpty() }
                .sortedWith(
                    compareBy<String>(
                        { it.substringBefore("=") },
                        { it.substringAfter("=", "") }
                    )
                )
                .joinToString("&")
        }

        internal fun sha256Hex(bytes: ByteArray): String {
            if (bytes.isEmpty()) return EMPTY_SHA256
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return digest.toHexString()
        }

        internal fun hmacSha256Hex(secret: String, data: String): String {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
            val raw = mac.doFinal(data.toByteArray(StandardCharsets.UTF_8))
            return raw.toHexString()
        }

        private fun ByteArray.toHexString(): String {
            val sb = StringBuilder(size * 2)
            for (b in this) {
                val v = b.toInt() and 0xFF
                sb.append(HEX_CHARS[v ushr 4])
                sb.append(HEX_CHARS[v and 0x0F])
            }
            return sb.toString()
        }

        private val HEX_CHARS = "0123456789abcdef".toCharArray()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        if (!enabled || secret.isBlank() || isExempt(originalRequest)) {
            return chain.proceed(originalRequest)
        }

        serverClockManager.ensureSyncedIfNeeded()
        val timestampMs = serverClockManager.currentTimestampMs()
        val nonce = nonceGenerator()
        val signedRequest = signRequest(originalRequest, timestampMs, nonce)
        return chain.proceed(signedRequest)
    }

    internal fun signRequest(request: Request, timestampMs: Long, nonce: String): Request {
        val method = request.method.uppercase(Locale.ROOT)
        val uri = request.url.encodedPath
        val sortedQuery = buildSortedQuery(request.url.encodedQuery)

        val body = request.body
        val requestBuilder = request.newBuilder()

        val payloadDigest = when {
            body == null -> EMPTY_SHA256
            body.contentType()?.type.equals("multipart", ignoreCase = true) -> {
                val len = runCatching { body.contentLength() }.getOrDefault(-1L).coerceAtLeast(0L)
                "MULTIPART:$len"
            }
            else -> {
                val buffer = Buffer()
                body.writeTo(buffer)
                val bytes = buffer.readByteArray()
                if (body.isOneShot()) {
                    requestBuilder.method(method, bytes.toRequestBody(body.contentType()))
                }
                sha256Hex(bytes)
            }
        }

        val canonical = "$method\n$uri\n$sortedQuery\n$payloadDigest\n$timestampMs\n$nonce"
        val signature = hmacSha256Hex(secret, canonical)

        return requestBuilder
            .header(HEADER_APP_ID, appId)
            .header(HEADER_TIMESTAMP, timestampMs.toString())
            .header(HEADER_NONCE, nonce)
            .header(HEADER_SIGNATURE, signature)
            .build()
    }
}

/**
 * 时钟漂移自愈应用层拦截器：
 * - 当启用签名且收到 403 时间戳过期/偏差提示时，自动重新调用 /api/auth/server-time 校时并重放一次
 * - 重放时会经过 NetworkInterceptor 层的 AppSignatureInterceptor 生成全新 Nonce 与签名
 */
class ClockSkewRetryInterceptor(
    private val serverClockManager: ServerClockManager,
    private val enabled: Boolean,
    private val secret: String
) : Interceptor {

    companion object {
        private val TIMESTAMP_ERROR_KEYWORDS = listOf(
            "时间戳",
            "timestamp",
            "时钟",
            "时间偏差",
            "签名已过期",
            "expired"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (!enabled || secret.isBlank() || AppSignatureInterceptor.isExempt(request)) {
            return response
        }

        if (response.code == 403 && isTimestampSkewResponse(response)) {
            if (serverClockManager.forceSync()) {
                response.close()
                return chain.proceed(request)
            }
        }
        return response
    }

    private fun isTimestampSkewResponse(response: Response): Boolean {
        val bodySnippet = runCatching {
            response.peekBody(4096).string().lowercase(Locale.ROOT)
        }.getOrNull().orEmpty()
        return TIMESTAMP_ERROR_KEYWORDS.any { keyword -> bodySnippet.contains(keyword) }
    }
}
