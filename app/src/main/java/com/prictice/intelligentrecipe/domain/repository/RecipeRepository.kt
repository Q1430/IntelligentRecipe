package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter
import com.prictice.intelligentrecipe.domain.model.RecipeUpsertParam
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {

    fun getRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>>

    fun getMyRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>>

    suspend fun createRecipe(param: RecipeUpsertParam): Result<Long>

    suspend fun updateRecipe(id: Long, param: RecipeUpsertParam): Result<Unit>

    suspend fun deleteRecipe(id: Long): Result<Unit>

    fun getRecipeDetailById(id: Long): Flow<Result<Recipe>>

    fun getAllCategories(): Flow<Result<List<String>>>

    fun getRecipesByCategories(
        categories: List<String>,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>>

    fun searchRecipes(keyword: String, page: Int, size: Int): Flow<Result<PagedData<Recipe>>>

    fun advancedSearch(
        filter: RecipeAdvancedFilter,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>>

    fun getRecipePosts(recipeId: Long, page: Int, size: Int): Flow<Result<PagedData<Post>>>

    fun getRecipesByIngredients(
        ingredientIds: List<Long>,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>>

    fun getPopularRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>>

    fun getRandomRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>>

    suspend fun toggleRecipeLike(recipeId: Long): Result<Boolean>

    suspend fun checkRecipeIsLiked(recipeId: Long): Result<Boolean>
}
