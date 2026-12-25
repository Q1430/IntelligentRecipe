package com.prictice.intelligentrecipe.data.remote.interceptor

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSignatureInterceptorTest {

    private val testSecret = "super-secret-android-key-2026"
    private val testAppId = "android-v1"
    private val fixedNonce = "nonce1234567890ab"

    @Test
    fun `disabled interceptor passes request through without signature headers`() {
        val clock = ServerClockManager({ 1766661600000L }, { 1766661600000L })
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = false,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val original = Request.Builder().url("http://localhost:18080/api/recipes").get().build()
        val captured = captureProceededRequest(interceptor, original)

        assertNull(captured.header(AppSignatureInterceptor.HEADER_SIGNATURE))
        assertNull(captured.header(AppSignatureInterceptor.HEADER_APP_ID))
    }

    @Test
    fun `exempt paths and OPTIONS requests are not signed`() {
        val clock = ServerClockManager({ 1766661600000L }, { 1766661600000L })
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = true,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val exemptRequests = listOf(
            Request.Builder().url("http://localhost:18080/api/auth/server-time").get().build(),
            Request.Builder().url("http://localhost:18080/api/files/public/u/1/abc.jpg").get().build(),
            Request.Builder().url("http://localhost:18080/actuator/health").get().build(),
            Request.Builder().url("http://localhost:18080/api/recipes").method("OPTIONS", null).build()
        )

        exemptRequests.forEach { req ->
            val captured = captureProceededRequest(interceptor, req)
            assertNull("Expected no signature for ${req.url.encodedPath}", captured.header(AppSignatureInterceptor.HEADER_SIGNATURE))
        }
    }

    @Test
    fun `signs GET request with sorted query parameters and calibrated server timestamp`() {
        // 本机时钟比服务端慢 5000ms
        val clock = ServerClockManager(
            serverTimeFetcher = { 1766661605000L },
            localTimeProvider = { 1766661600000L }
        )
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = true,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val request = Request.Builder()
            .url("http://localhost:18080/api/recipes/advanced-search?size=10&page=1&category=hot")
            .get()
            .build()

        val signed = captureProceededRequest(interceptor, request)

        assertTrue(clock.isSynced())
        assertEquals(5000L, clock.currentOffsetMs())
        assertEquals(testAppId, signed.header(AppSignatureInterceptor.HEADER_APP_ID))
        assertEquals("1766661605000", signed.header(AppSignatureInterceptor.HEADER_TIMESTAMP))
        assertEquals(fixedNonce, signed.header(AppSignatureInterceptor.HEADER_NONCE))

        val emptySha = AppSignatureInterceptor.sha256Hex(ByteArray(0))
        val expectedCanonical =
            "GET\n/api/recipes/advanced-search\ncategory=hot&page=1&size=10\n$emptySha\n1766661605000\n$fixedNonce"
        val expectedSig = AppSignatureInterceptor.hmacSha256Hex(testSecret, expectedCanonical)
        assertEquals(expectedSig, signed.header(AppSignatureInterceptor.HEADER_SIGNATURE))
    }

    @Test
    fun `signs POST JSON request using SHA-256 of body bytes`() {
        val clock = ServerClockManager({ 1766661600000L }, { 1766661600000L })
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = true,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val json = """{"username":"chef_li","password":"password123"}"""
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("http://localhost:18080/api/auth/login")
            .post(body)
            .build()

        val signed = captureProceededRequest(interceptor, request)

        val expectedBodyDigest = AppSignatureInterceptor.sha256Hex(json.toByteArray(Charsets.UTF_8))
        val expectedCanonical =
            "POST\n/api/auth/login\n\n$expectedBodyDigest\n1766661600000\n$fixedNonce"
        val expectedSig = AppSignatureInterceptor.hmacSha256Hex(testSecret, expectedCanonical)
        assertEquals(expectedSig, signed.header(AppSignatureInterceptor.HEADER_SIGNATURE))
    }

    @Test
    fun `signs multipart upload request using MULTIPART contentLength digest without buffering`() {
        val clock = ServerClockManager({ 1766661600000L }, { 1766661600000L })
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = true,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "dish.jpg",
                byteArrayOf(1, 2, 3, 4, 5).toRequestBody("image/jpeg".toMediaType())
            )
            .build()
        val request = Request.Builder()
            .url("http://localhost:18080/api/files/upload")
            .post(multipart)
            .build()

        val signed = captureProceededRequest(interceptor, request)

        val expectedCanonical =
            "POST\n/api/files/upload\n\nMULTIPART:${multipart.contentLength()}\n1766661600000\n$fixedNonce"
        val expectedSig = AppSignatureInterceptor.hmacSha256Hex(testSecret, expectedCanonical)
        assertEquals(expectedSig, signed.header(AppSignatureInterceptor.HEADER_SIGNATURE))
    }

    @Test
    fun `signs multipart upload request with category query parameter`() {
        val clock = ServerClockManager({ 1766661600000L }, { 1766661600000L })
        val interceptor = AppSignatureInterceptor(
            serverClockManager = clock,
            enabled = true,
            appId = testAppId,
            secret = testSecret,
            nonceGenerator = { fixedNonce }
        )

        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "avatar.jpg",
                byteArrayOf(10, 20, 30, 40, 50, 60).toRequestBody("image/jpeg".toMediaType())
            )
            .build()
        val request = Request.Builder()
            .url("http://localhost:18080/api/files/upload?category=avatar")
            .post(multipart)
            .build()

        val signed = captureProceededRequest(interceptor, request)

        val expectedCanonical =
            "POST\n/api/files/upload\ncategory=avatar\nMULTIPART:${multipart.contentLength()}\n1766661600000\n$fixedNonce"
        val expectedSig = AppSignatureInterceptor.hmacSha256Hex(testSecret, expectedCanonical)
        assertEquals(expectedSig, signed.header(AppSignatureInterceptor.HEADER_SIGNATURE))
    }

    @Test
    fun `clock skew retry interceptor re-syncs and retries once on 403 timestamp error`() {
        var syncCalls = 0
        val clock = ServerClockManager(
            serverTimeFetcher = {
                syncCalls++
                1766661999000L
            },
            localTimeProvider = { 1766661600000L }
        )
        val retryInterceptor = ClockSkewRetryInterceptor(
            serverClockManager = clock,
            enabled = true,
            secret = testSecret
        )

        val request = Request.Builder().url("http://localhost:18080/api/pantry").get().build()
        var proceedCount = 0
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns request
        every { chain.proceed(any()) } answers {
            proceedCount++
            if (proceedCount == 1) {
                buildResponse(request, 403, """{"code":403,"message":"请求时间戳已过期","data":null}""")
            } else {
                buildResponse(request, 200, """{"code":200,"message":"success","data":[]}""")
            }
        }

        val finalResp = retryInterceptor.intercept(chain)

        assertEquals(200, finalResp.code)
        assertEquals(2, proceedCount)
        assertEquals(1, syncCalls)
        assertEquals(399000L, clock.currentOffsetMs())
    }

    @Test
    fun `clock skew retry interceptor does not retry non-timestamp 403 permission error`() {
        var syncCalls = 0
        val clock = ServerClockManager(
            serverTimeFetcher = {
                syncCalls++
                1766661600000L
            },
            localTimeProvider = { 1766661600000L }
        )
        val retryInterceptor = ClockSkewRetryInterceptor(
            serverClockManager = clock,
            enabled = true,
            secret = testSecret
        )

        val request = Request.Builder().url("http://localhost:18080/api/admin/users").get().build()
        var proceedCount = 0
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns request
        every { chain.proceed(any()) } answers {
            proceedCount++
            buildResponse(request, 403, """{"code":403,"message":"权限不足，仅管理员可访问","data":null}""")
        }

        val finalResp = retryInterceptor.intercept(chain)

        assertEquals(403, finalResp.code)
        assertEquals(1, proceedCount)
        assertEquals(0, syncCalls)
    }

    private fun captureProceededRequest(
        interceptor: AppSignatureInterceptor,
        request: Request
    ): Request {
        val chain = mockk<Interceptor.Chain>()
        val reqSlot = slot<Request>()
        every { chain.request() } returns request
        every { chain.proceed(capture(reqSlot)) } answers {
            buildResponse(reqSlot.captured, 200, """{"code":200,"message":"success","data":null}""")
        }
        interceptor.intercept(chain)
        assertNotNull(reqSlot.captured)
        return reqSlot.captured
    }

    private fun buildResponse(request: Request, code: Int, bodyJson: String): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code == 200) "OK" else "Forbidden")
            .body(bodyJson.toResponseBody("application/json".toMediaType()))
            .build()
    }
}
