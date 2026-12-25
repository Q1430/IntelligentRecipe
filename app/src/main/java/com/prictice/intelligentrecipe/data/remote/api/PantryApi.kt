package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.DeletedCountResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryBatchRequest
import com.prictice.intelligentrecipe.data.remote.dto.PantryBatchResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryConsumeResponse
import com.prictice.intelligentrecipe.data.remote.dto.PantryDto
import com.prictice.intelligentrecipe.data.remote.dto.PantryUpdateRequest
import com.prictice.intelligentrecipe.data.remote.dto.PantryUpsertRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PantryApi {
    @GET("api/pantry")
    suspend fun getMyPantry(
        @Query("storageLocation") storageLocation: String? = null
    ): ApiResponse<List<PantryDto>>

    @GET("api/pantry/expiring")
    suspend fun getExpiringPantry(
        @Query("days") days: Int = 3
    ): ApiResponse<List<PantryDto>>

    @POST("api/pantry")
    suspend fun insertPantry(
        @Body request: PantryUpsertRequest
    ): ApiResponse<Boolean>

    @POST("api/pantry/batch")
    suspend fun batchInsertPantry(
        @Body request: PantryBatchRequest
    ): ApiResponse<PantryBatchResponse>

    @PUT("api/pantry/{id}")
    suspend fun updatePantry(
        @Path("id") id: Long,
        @Body request: PantryUpdateRequest
    ): ApiResponse<Unit?>

    @POST("api/pantry/consume-by-recipe/{recipeId}")
    suspend fun consumeByRecipe(
        @Path("recipeId") recipeId: Long
    ): ApiResponse<PantryConsumeResponse>

    @DELETE("api/pantry/expired")
    suspend fun clearExpired(): ApiResponse<DeletedCountResponse>

    @DELETE("api/pantry/{id}")
    suspend fun removeFromPantry(@Path("id") id: Long): ApiResponse<Boolean>

    @DELETE("api/pantry/ingredient/{ingredientId}")
    suspend fun removeByIngredientId(@Path("ingredientId") ingredientId: Long): ApiResponse<Boolean>
}
