package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.CreateReportRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.ReportDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ReportApi {
    @POST("api/reports")
    suspend fun submitReport(@Body request: CreateReportRequestDto): ApiResponse<ReportDto>
}
