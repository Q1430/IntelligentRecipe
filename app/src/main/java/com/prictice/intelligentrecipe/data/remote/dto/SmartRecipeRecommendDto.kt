package com.prictice.intelligentrecipe.data.remote.dto

data class SmartRecommendRequest(
    val usePantry: Boolean = true,
    val ingredientIds: List<Long>? = null,
    val category: String? = null,
    val difficulty: String? = null,
    val maxCookingTime: Int? = null,
    val excludeAllergies: Boolean = true,
    val page: Int = 1,
    val size: Int = 20
)

data class SmartRecipeRecommendDto(
    val id: Long,
    val title: String,
    val description: String? = null,
    val coverImageUrl: String? = null,
    val difficulty: String? = null,
    val cookingTime: Int? = null,
    val servings: Int? = null,
    val category: String? = null,
    val viewCount: Int? = null,
    val likeCount: Int? = null,
    val totalIngredientsCount: Int? = null,
    val matchedCount: Int? = null,
    val missingCount: Int? = null,
    val matchRate: Double? = null,
    val expiringMatchedCount: Int? = null,
    val score: Double? = null,
    val matchedIngredients: List<RecipeIngredientDto>? = null,
    val missingIngredients: List<RecipeIngredientDto>? = null
)
