package com.prictice.intelligentrecipe.data.remote.dto

data class RecipeDto(
    val id: Long,
    val title: String,
    val description: String? = null,
    val coverImageUrl: String? = null,
    val videoUrl: String? = null,
    val difficulty: String? = null,
    val instructions: String? = null,
    val cookingTime: Int? = null,
    val servings: Int? = null,
    val category: String? = null,
    val area: String? = null,
    val status: String? = null,
    val sourceOrigin: String? = null,
    val viewCount: Int? = null,
    val likeCount: Int? = null,
    val favoriteCount: Int? = null,
    val commentCount: Int? = null,
    val author: AuthorDto? = null,
    val isLiked: Boolean? = null,
    val isFavorited: Boolean? = null,
    val steps: List<RecipeStepDto>? = null,
    val ingredients: List<RecipeIngredientDto>? = null
)
