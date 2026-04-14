package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {

    // 获取菜谱分页列表
    fun getRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>>

    // 获取菜谱详情
    fun getRecipeDetailById(id: Long): Flow<Result<Recipe>>

    // 获取所有分类标签
    fun getAllCategories(): Flow<Result<List<String>>>

    // 按分类筛选菜谱
    fun getRecipesByCategories(
        categories: List<String>,
        page: Int,
        size: Int
    ): Flow<Result<List<Recipe>>>

    // 关键词搜索菜谱
    fun searchRecipes(keyword: String, page: Int, size: Int): Flow<Result<List<Recipe>>>

    // 获取热门菜谱
    fun getPopularRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>>

    // 获取随机菜谱
    fun getRandomRecipes(page: Int, size: Int): Flow<Result<List<Recipe>>>
}