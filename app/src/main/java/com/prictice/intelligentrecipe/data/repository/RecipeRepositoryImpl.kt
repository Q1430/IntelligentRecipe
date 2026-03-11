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
) :RecipeRepository {
    override fun getRecipeDetailById(id: Long): Flow<Result<Recipe>> = flow {
        try {
            val response = apiService.getRecipeDetail(id)
            emit(Result.success(response.toDomain()))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

    override  fun getRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>> = flow {
        try {
            val response = apiService.getRecipes(page, size)
            val recipes = response.items.map { it.toDomain() }
            emit(Result.success(recipes))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

//    override fun getRecommendedRecipes(): Flow<Result<List<Recipe>>> {
//        TODO("Not yet implemented")
//    }
}