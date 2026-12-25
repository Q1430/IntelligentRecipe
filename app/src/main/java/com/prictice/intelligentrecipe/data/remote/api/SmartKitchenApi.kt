package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecipeRecommendDto
import com.prictice.intelligentrecipe.data.remote.dto.SmartRecommendRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SmartKitchenApi {
    @POST("api/smart-kitchen/recommend")
    suspend fun recommendAdvanced(
        @Body request: SmartRecommendRequest = SmartRecommendRequest()
    ): ApiResponse<PageResponse<SmartRecipeRecommendDto>>

    @GET("api/smart-kitchen/recommend-by-pantry")
    suspend fun recommendByPantry(): ApiResponse<List<SmartRecipeRecommendDto>>

    @POST("api/smart-kitchen/recommend-by-ids")
    suspend fun recommendByIngredients(
        @Body ingredientIds: List<Long>
    ): ApiResponse<List<SmartRecipeRecommendDto>>
}
