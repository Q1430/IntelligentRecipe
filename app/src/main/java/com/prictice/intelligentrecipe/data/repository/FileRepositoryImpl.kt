package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.repository.FileRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class FileRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) :FileRepository{
    override suspend fun uploadImage(file: File): Result<String> {
        return try{
            //将File包装成MultipartBody
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())

            val body = MultipartBody.Part.createFormData("file",file.name,requestFile)

            //发起请求，拿到原始响应体
            val responseBody = apiService.uploadImage(body)
            //将响应体转换为字符串,http://107.172.155.123:9000/recipe-avatar/02b08a91-9058-4d1c-9119-36dcc51b6a20.jpg
            val cloudUrl = responseBody.string()

            Result.success(cloudUrl)
        }catch (e:Exception){
            Result.failure(e)
        }
    }
}