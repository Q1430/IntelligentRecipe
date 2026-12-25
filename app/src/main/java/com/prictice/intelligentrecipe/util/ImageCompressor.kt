package com.prictice.intelligentrecipe.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException

object ImageCompressor {
    const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024
    private const val TARGET_MAX_DIMENSION = 1920
    private const val JPEG_QUALITY = 85

    /**
     * 将本地图片 Uri 安全采样压缩为标准 JPEG MultipartBody.Part（匹配后端魔数与 ≤10MB 校验）
     */
    fun toMultipartPart(
        context: Context,
        uri: Uri,
        partName: String = "file",
        filePrefix: String = "img"
    ): Result<MultipartBody.Part> {
        return try {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                if (width > TARGET_MAX_DIMENSION || height > TARGET_MAX_DIMENSION) {
                    val ratio = TARGET_MAX_DIMENSION.toFloat() / maxOf(width, height).toFloat()
                    val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
                    val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
                    decoder.setTargetSize(targetWidth, targetHeight)
                }
            }

            val bytes = try {
                val output = ByteArrayOutputStream()
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
                    return Result.failure(IllegalStateException("图片压缩失败，请重试"))
                }
                output.toByteArray()
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }

            if (bytes.size > MAX_UPLOAD_BYTES) {
                return Result.failure(IllegalArgumentException("图片超过 10MB 限制，请重新选择"))
            }

            val requestBody = bytes.toRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData(
                name = partName,
                filename = "${filePrefix}_${System.currentTimeMillis()}.jpg",
                body = requestBody
            )
            Result.success(part)
        } catch (e: SecurityException) {
            Result.failure(IllegalStateException("没有读取所选图片的权限，请重新选择", e))
        } catch (e: FileNotFoundException) {
            Result.failure(IllegalArgumentException("无法读取所选图片", e))
        } catch (e: ImageDecoder.DecodeException) {
            Result.failure(IllegalArgumentException("所选文件不是有效的图片", e))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("读取或处理图片失败，请重试", e))
        }
    }
}
