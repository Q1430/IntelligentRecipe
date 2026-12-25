package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.HealthProfileDto
import com.prictice.intelligentrecipe.data.remote.dto.HealthProfileUpsertRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface HealthProfileApi {
    @GET("api/users/me/health-profile")
    suspend fun getMyHealthProfile(): ApiResponse<HealthProfileDto>

    @PUT("api/users/me/health-profile")
    suspend fun upsertHealthProfile(
        @Body request: HealthProfileUpsertRequestDto
    ): ApiResponse<HealthProfileDto>
}
