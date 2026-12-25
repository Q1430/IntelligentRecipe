package com.prictice.intelligentrecipe.domain.model

data class Post(
    val id: Long,
    val title: String,
    val content: String,
    val authorName: String,
    val authorAvatar: String,
    val imageUrls: List<String>,
    val likeCount: Int,
    val viewCount: Int,
    val createdAt: String,
    val relatedRecipeId: Long?,
    val isLiked: Boolean,
    val authorId: Long? = null,
    val commentCount: Int = 0,
    val relatedRecipeTitle: String? = null,
    val relatedRecipeCover: String? = null
)
