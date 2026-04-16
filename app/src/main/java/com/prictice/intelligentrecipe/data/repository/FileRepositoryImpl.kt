package com.prictice.intelligentrecipe.data.repository

import android.content.Context
import android.net.Uri
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.repository.FileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import javax.inject.Inject

class FileRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: ApiService
) : FileRepository {

    override suspend fun uploadImage(uri: Uri): Result<String> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(Exception("无法读取图片文件"))

            val bytes = inputStream.use { it.readBytes() }
            val requestBody = bytes.toRequestBody("image/*".toMediaType())
            val part = MultipartBody.Part.createFormData(
                name = "file",
                filename = "img_${System.currentTimeMillis()}.jpg",
                body = requestBody
            )

            //发起上传请求
            val response:retrofit2.Response<ResponseBody> = apiService.uploadImage(part)

            //校验Http状态是否成功
            if(response.isSuccessful){
                // 成功：获取返回的URL字符串
                val cloudUrl = response.body()?.string()?.trim()
                    ?: return Result.failure(Exception("服务器返回空地址"))
                Result.success(cloudUrl)
            }else{
                //失败：解析错误信息
                val errorBody = response.errorBody()?.string() ?: "上传失败"
                Result.failure(Exception("上传失败：$errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}