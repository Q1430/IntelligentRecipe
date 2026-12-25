package com.prictice.intelligentrecipe.data.remote.common

import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException

class ApiResponseTest {

    @Test
    fun `safeApiCall returns success when code is 200 and data is non-null`() = runTest {
        val result = safeApiCall { ApiResponse(code = 200, message = "success", data = "ok") }
        assertTrue(result.isSuccess)
        assertEquals("ok", result.getOrNull())
    }

    @Test
    fun `safeApiCall returns failure with server message when business code is not 200`() = runTest {
        val result = safeApiCall<String> {
            ApiResponse(code = 409, message = "用户名已存在", data = null)
        }
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals(409, exception.code)
        assertEquals("用户名已存在", exception.message)
    }

    @Test
    fun `safeApiCall extracts JSON error message from HttpException`() = runTest {
        val errorJson = """{"code":429,"message":"AI 营养分析每小时最多 20 次","data":null}"""
        val httpException = HttpException(
            Response.error<Any>(429, errorJson.toResponseBody("application/json".toMediaType()))
        )

        val result = safeApiCall<String> { throw httpException }
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals(429, exception.code)
        assertEquals("AI 营养分析每小时最多 20 次", exception.message)
    }

    @Test
    fun `safeApiCall maps SocketTimeoutException to friendly 504 message`() = runTest {
        val result = safeApiCall<String> { throw SocketTimeoutException("timeout") }
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals(504, exception.code)
        assertTrue(exception.message.contains("超时"))
    }

    @Test
    fun `safeUnitApiCall succeeds when data is null and code is 200`() = runTest {
        val result = safeUnitApiCall { ApiResponse(code = 200, message = "删除成功", data = null) }
        assertTrue(result.isSuccess)
    }

    @Test
    fun `safeApiCall maps 503 circuit breaker to friendly AI busy message`() = runTest {
        val httpException = HttpException(
            Response.error<Any>(503, "".toResponseBody("application/json".toMediaType()))
        )

        val result = safeApiCall<String> { throw httpException }
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as ApiException
        assertEquals(503, exception.code)
        assertTrue(exception.message.contains("繁忙") || exception.message.contains("配额"))
    }
}
