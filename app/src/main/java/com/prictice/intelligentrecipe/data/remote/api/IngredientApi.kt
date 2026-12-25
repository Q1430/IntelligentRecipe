package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import retrofit2.http.GET
import retrofit2.http.Query

interface IngredientApi {
    @GET("api/ingredients")
    suspend fun getAllIngredients(): ApiResponse<List<IngredientDto>>

    @GET("api/ingredients/search")
    suspend fun searchIngredients(
        @Query("keyword") keyword: String
    ): ApiResponse<List<IngredientDto>>
}
