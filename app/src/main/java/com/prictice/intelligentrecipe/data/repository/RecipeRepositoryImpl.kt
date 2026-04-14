package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : RecipeRepository {

    override fun getRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.getRecipes(page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getRecipeDetailById(id: Long): Flow<Result<Recipe>> = flow {
        try {
            val response = apiService.getRecipeDetail(id)
            emit(Result.success(response.toDomain()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getAllCategories(): Flow<Result<List<String>>> = flow {
        try {
            val categories = apiService.getAllCategories()
            emit(Result.success(categories))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getRecipesByCategories(
        categories: List<String>,
        page: Int,
        size: Int
    ): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.getRecipesByCategories(categories, page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun searchRecipes(keyword: String, page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.searchRecipes(keyword, page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getPopularRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.getPopularRecipes(page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getRandomRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.getRandomRecipes(page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}