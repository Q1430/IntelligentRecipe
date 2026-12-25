package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AiUsageSummaryDto
import com.prictice.intelligentrecipe.data.remote.dto.GenerateRecipeRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.GeneratedRecipeResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.MealEstimateResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeAiAnalysisDto
import com.prictice.intelligentrecipe.data.remote.dto.ScanIngredientsResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.SubstituteIngredientRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.SubstituteIngredientResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AiApi {
    @POST("api/ai/recipes/{recipeId}/analyze")
    suspend fun aiAnalyze(@Path("recipeId") recipeId: Long): ApiResponse<RecipeAiAnalysisDto>

    @Multipart
    @POST("api/ai/vision/scan-ingredients")
    suspend fun scanIngredients(@Part file: MultipartBody.Part): ApiResponse<ScanIngredientsResponseDto>

    @Multipart
    @POST("api/ai/vision/estimate-meal")
    suspend fun estimateMeal(@Part file: MultipartBody.Part): ApiResponse<MealEstimateResponseDto>

    @POST("api/ai/generate-recipe")
    suspend fun generateRecipe(
        @Body request: GenerateRecipeRequestDto = GenerateRecipeRequestDto()
    ): ApiResponse<GeneratedRecipeResponseDto>

    @POST("api/ai/substitute-ingredient")
    suspend fun substituteIngredient(
        @Body request: SubstituteIngredientRequestDto
    ): ApiResponse<SubstituteIngredientResponseDto>

    @GET("api/ai/usage/me")
    suspend fun getMyAiUsage(
        @Query("limit") limit: Int = 20
    ): ApiResponse<AiUsageSummaryDto>
}
