package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
//    fun getRandomRecipe():Flow<Result<Recipe>>

    fun getRecipeDetailById(id:Long):Flow<Result<Recipe>>

    // 获取菜谱列表（Flow 用于响应式数据流）
    fun getRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>>

    // 获取推荐菜谱
//    fun getRecommendedRecipes(): Flow<Result<List<Recipe>>>




}