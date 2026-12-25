package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.FileUploadDto
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface FileApi {
    @Multipart
    @POST("api/files/upload")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Query("category") category: String? = null
    ): ApiResponse<FileUploadDto>
}
