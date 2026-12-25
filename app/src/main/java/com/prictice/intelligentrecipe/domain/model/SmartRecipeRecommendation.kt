package com.prictice.intelligentrecipe.domain.model

data class SmartRecommendFilter(
    val usePantry: Boolean = true,
    val ingredientIds: List<Long>? = null,
    val category: String? = null,
    val difficulty: String? = null,
    val maxCookingTime: Int? = null,
    val excludeAllergies: Boolean = true,
    val page: Int = 1,
    val size: Int = 20
)

data class SmartRecipeRecommendation(
    val id: Long,
    val title: String,
    val description: String,
    val coverImageUrl: String,
    val difficulty: String,
    val cookingTime: Int,
    val servings: Int,
    val category: String,
    val totalIngredientsCount: Int,
    val matchedCount: Int,
    val missingCount: Int,
    val matchRate: Double,
    val expiringMatchedCount: Int,
    val score: Double,
    val matchedIngredients: List<RecipeIngredient>,
    val missingIngredients: List<RecipeIngredient>
)
