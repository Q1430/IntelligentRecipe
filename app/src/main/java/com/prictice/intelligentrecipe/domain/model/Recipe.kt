package com.prictice.intelligentrecipe.domain.model

import java.util.Date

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
    val instructions: List<String>, // 纯净的步骤文本列表
    val ingredients: List<RecipeIngredient> // 纯净的配料列表
)
