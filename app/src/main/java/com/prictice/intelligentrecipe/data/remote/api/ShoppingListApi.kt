package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AddShoppingItemRequest
import com.prictice.intelligentrecipe.data.remote.dto.CheckoutToPantryRequest
import com.prictice.intelligentrecipe.data.remote.dto.CheckoutToPantryResponse
import com.prictice.intelligentrecipe.data.remote.dto.DeletedCountResponse
import com.prictice.intelligentrecipe.data.remote.dto.ImportFromRecipeResponse
import com.prictice.intelligentrecipe.data.remote.dto.ShoppingListItemDto
import com.prictice.intelligentrecipe.data.remote.dto.UpdateShoppingItemRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ShoppingListApi {
    @GET("api/shopping-list")
    suspend fun getShoppingList(): ApiResponse<List<ShoppingListItemDto>>

    @POST("api/shopping-list")
    suspend fun addItem(@Body request: AddShoppingItemRequest): ApiResponse<ShoppingListItemDto>

    @PATCH("api/shopping-list/{id}")
    suspend fun updateItem(
        @Path("id") id: Long,
        @Body request: UpdateShoppingItemRequest
    ): ApiResponse<Unit?>

    @DELETE("api/shopping-list/{id}")
    suspend fun deleteItem(@Path("id") id: Long): ApiResponse<Unit?>

    @DELETE("api/shopping-list/checked")
    suspend fun clearChecked(): ApiResponse<DeletedCountResponse>

    @POST("api/shopping-list/from-recipe/{recipeId}")
    suspend fun importFromRecipe(
        @Path("recipeId") recipeId: Long
    ): ApiResponse<ImportFromRecipeResponse>

    @POST("api/shopping-list/checkout-to-pantry")
    suspend fun checkoutToPantry(
        @Body request: CheckoutToPantryRequest = CheckoutToPantryRequest()
    ): ApiResponse<CheckoutToPantryResponse>
}
