package com.prictice.intelligentrecipe.data.remote.dto

data class PostDto(
    val id: Long,
    val title: String? = null,
    val content: String? = null,
    val likeCount: Int? = null,
    val viewCount: Int? = null,
    val commentCount: Int? = null,
    val createdAt: String? = null,
    val relatedRecipeId: Long? = null,
    val relatedRecipeTitle: String? = null,
    val relatedRecipeCover: String? = null,
    val author: AuthorDto? = null,
    val imageUrls: List<String>? = null,
    val isLiked: Boolean? = null
)

data class CreatePostRequest(
    val title: String,
    val content: String,
    val relatedRecipeId: Long? = null,
    val imageUrls: List<String>? = null
)

data class UpdatePostRequest(
    val title: String? = null,
    val content: String? = null,
    val relatedRecipeId: Long? = null,
    val imageUrls: List<String>? = null
)
