package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.CreatedIdDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeUpsertRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApi {
    @GET("api/recipes")
    suspend fun getRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/me")
    suspend fun getMyRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @POST("api/recipes")
    suspend fun createRecipe(
        @Body request: RecipeUpsertRequest
    ): ApiResponse<CreatedIdDto>

    @PUT("api/recipes/{id}")
    suspend fun updateRecipe(
        @Path("id") id: Long,
        @Body request: RecipeUpsertRequest
    ): ApiResponse<Unit?>

    @DELETE("api/recipes/{id}")
    suspend fun deleteRecipe(@Path("id") id: Long): ApiResponse<Unit?>

    @GET("api/recipes/{id}")
    suspend fun getRecipeDetail(@Path("id") id: Long): ApiResponse<RecipeDto>

    @GET("api/recipes/categories")
    suspend fun getAllCategories(): ApiResponse<List<String>>

    @GET("api/recipes/by-categories")
    suspend fun getRecipesByCategories(
        @Query("categories") categories: List<String>,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/random")
    suspend fun getRandomRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/search")
    suspend fun searchRecipes(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/advanced-search")
    suspend fun advancedSearch(
        @Query("keyword") keyword: String? = null,
        @Query("category") category: String? = null,
        @Query("area") area: String? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("maxCookingTime") maxCookingTime: Int? = null,
        @Query("minCalories") minCalories: Int? = null,
        @Query("maxCalories") maxCalories: Int? = null,
        @Query("sortBy") sortBy: String = "popular",
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/{id}/posts")
    suspend fun getRecipePosts(
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<PostDto>>

    @GET("api/recipes/by-ingredients")
    suspend fun getRecipesByIngredients(
        @Query("ingredientIds") ingredientIds: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>

    @GET("api/recipes/popular")
    suspend fun getPopularRecipes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): ApiResponse<PageResponse<RecipeDto>>
}
