package com.prictice.intelligentrecipe.domain.model

data class RecipeStepDetail(
    val stepOrder: Int,
    val content: String,
    val imageUrl: String? = null
)

data class Recipe(
    val id: Long,
    val title: String,
    val description: String,
    val coverImageUrl: String,
    val difficulty: String,
    val cookingTime: Int,
    val category: String,
    val viewCount: Int,
    val likeCount: Int,
    val videoUrl: String?,
    val area: String,
    val rawInstructions: String,
    val instructions: List<String>,
    val ingredients: List<RecipeIngredient>,
    val stepDetails: List<RecipeStepDetail> = emptyList(),
    val servings: Int = 2,
    val status: String = "PUBLISHED",
    val sourceOrigin: String = "system",
    val favoriteCount: Int = 0,
    val commentCount: Int = 0,
    val authorId: Long? = null,
    val authorName: String = "",
    val authorAvatar: String = "",
    val isLiked: Boolean = false,
    val isFavorited: Boolean = false,
    val matchRate: Double? = null,
    val matchedCount: Int? = null,
    val missingCount: Int? = null,
    val expiringMatchedCount: Int? = null
)
