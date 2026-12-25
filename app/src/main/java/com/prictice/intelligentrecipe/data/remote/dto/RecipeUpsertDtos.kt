package com.prictice.intelligentrecipe.data.remote.dto

data class RecipeIngredientInputDto(
    val ingredientId: Long,
    val amount: String? = null,
    val note: String? = null
)

data class RecipeStepInputDto(
    val stepOrder: Int? = null,
    val content: String,
    val imageUrl: String? = null
)

data class RecipeUpsertRequest(
    val title: String,
    val description: String? = null,
    val instructions: String? = null,
    val coverImageUrl: String? = null,
    val videoUrl: String? = null,
    val difficulty: String? = "Medium",
    val cookingTime: Int? = 30,
    val servings: Int? = 2,
    val category: String? = null,
    val area: String? = null,
    val status: String? = "PUBLISHED",
    val ingredients: List<RecipeIngredientInputDto>? = null,
    val steps: List<RecipeStepInputDto>? = null
)

data class CreatedIdDto(
    val id: Long
)
