package com.prictice.intelligentrecipe.data.remote.common

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * 后端统一响应包装结构 Result<T>
 */
data class ApiResponse<T>(
    val code: Int = 200,
    val message: String? = null,
    val data: T? = null
)

/**
 * 统一业务/网络异常，携带后端业务错误码、用户友好提示与链路追踪 ID
 */
class ApiException(
    val code: Int,
    override val message: String,
    val requestId: String? = null
) : Exception(message)

private val sharedGson = Gson()

/**
 * 执行返回非空 data 的 API 请求，统一解包 ApiResponse<T> 并映射错误码
 */
suspend fun <T> safeApiCall(
    call: suspend () -> ApiResponse<T>
): Result<T> {
    return try {
        val response = call()
        if (response.code == 200) {
            val data = response.data
            if (data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    ApiException(
                        code = response.code,
                        message = response.message ?: "服务器返回数据为空"
                    )
                )
            }
        } else {
            Result.failure(
                ApiException(
                    code = response.code,
                    message = resolveErrorMessage(response.code, response.message)
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(mapException(e))
    }
}

/**
 * 执行无 data（data 为 null）的写操作 API 请求
 */
suspend fun safeUnitApiCall(
    call: suspend () -> ApiResponse<Unit?>
): Result<Unit> {
    return try {
        val response = call()
        if (response.code == 200) {
            Result.success(Unit)
        } else {
            Result.failure(
                ApiException(
                    code = response.code,
                    message = resolveErrorMessage(response.code, response.message)
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(mapException(e))
    }
}

/**
 * 执行返回操作成功提示文案的写操作 API 请求
 */
suspend fun safeMessageApiCall(
    call: suspend () -> ApiResponse<Unit?>
): Result<String> {
    return try {
        val response = call()
        if (response.code == 200) {
            Result.success(response.message ?: "操作成功")
        } else {
            Result.failure(
                ApiException(
                    code = response.code,
                    message = resolveErrorMessage(response.code, response.message)
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(mapException(e))
    }
}

internal fun mapException(e: Exception): ApiException {
    return when (e) {
        is ApiException -> e
        is HttpException -> {
            val httpCode = e.code()
            val requestId = e.response()?.headers()?.get("X-Request-Id")
            val rawErrorBody = try {
                e.response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            val parsedMessage = parseServerMessage(rawErrorBody)
            ApiException(
                code = httpCode,
                message = resolveErrorMessage(httpCode, parsedMessage),
                requestId = requestId
            )
        }
        is SocketTimeoutException -> ApiException(
            code = 504,
            message = "请求超时，请检查网络或稍后重试"
        )
        is ConnectException, is UnknownHostException -> ApiException(
            code = -1,
            message = "无法连接服务器，请检查网络设置"
        )
        is IOException -> ApiException(
            code = -1,
            message = "网络异常，请稍后重试"
        )
        else -> ApiException(
            code = -1,
            message = e.message ?: "操作失败，请稍后重试"
        )
    }
}

private fun parseServerMessage(rawBody: String?): String? {
    if (rawBody.isNullOrBlank()) return null
    return try {
        val parsed = sharedGson.fromJson(rawBody, ApiResponse::class.java)
        parsed?.message?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

internal fun resolveErrorMessage(code: Int, serverMessage: String?): String {
    if (!serverMessage.isNullOrBlank() && serverMessage != "success") {
        return serverMessage
    }
    return when (code) {
        400 -> "请求参数有误，请检查后重试"
        401 -> "登录状态已失效，请重新登录"
        403 -> "权限不足或客户端校验失败，无法执行该操作"
        404 -> "目标内容不存在或已被删除"
        405 -> "不支持的请求方式"
        409 -> "数据冲突或存在待处理的重复提交"
        413 -> "上传图片过大，请控制在 10MB 以内"
        429 -> "操作过于频繁，请稍后再试"
        500 -> "服务器开小差了，请稍后重试"
        502 -> "AI 服务暂时不可用，请稍后重试"
        503 -> "AI 服务当前繁忙或已达今日配额上限，请稍后再试"
        504 -> "上游服务响应超时，请稍后重试"
        else -> "请求失败（错误码：$code）"
    }
}
