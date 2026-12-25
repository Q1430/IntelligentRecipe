package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.CreateMealPlanRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanItemDto
import com.prictice.intelligentrecipe.data.remote.dto.MealPlanShoppingListDto
import com.prictice.intelligentrecipe.data.remote.dto.NutritionSummaryDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MealPlanApi {
    @GET("api/meal-plans")
    suspend fun getMealPlans(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): ApiResponse<List<MealPlanItemDto>>

    @POST("api/meal-plans")
    suspend fun addMealPlan(
        @Body request: CreateMealPlanRequestDto
    ): ApiResponse<MealPlanItemDto>

    @DELETE("api/meal-plans/{id}")
    suspend fun deleteMealPlan(@Path("id") id: Long): ApiResponse<Unit?>

    @GET("api/meal-plans/nutrition-summary")
    suspend fun getNutritionSummary(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): ApiResponse<NutritionSummaryDto>

    @POST("api/meal-plans/generate-shopping-list")
    suspend fun generateShoppingList(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("saveToShoppingList") saveToShoppingList: Boolean = false
    ): ApiResponse<MealPlanShoppingListDto>
}
