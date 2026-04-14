package com.prictice.intelligentrecipe.data.remote.dto

data class RecipeDto(
    val id: Long,
    val title: String,
    val description: String?,
    val coverImageUrl: String?,
    val videoUrl: String?,
    val difficulty: String?,
    val instructions: String?,//烹饪说明文本，目前暂时没用
    val cookingTime: Int?,
    val category: String?,
    val area: String?,
    val viewCount: Int?,
    val likeCount: Int?,
    val steps: List<RecipeStepDto>?,
    val ingredients: List<RecipeIngredientDto>?
)
