package com.prictice.intelligentrecipe.data.remote.dto

data class CommentDto (
    val id: Long,
    val userId: Long?,
    val content: String?,
    val recipeId: Long?,
    val postId: Long?,
    val createdAt: String?
)
data class AddCommentRequest(
    val content: String,
    val postId: Long? = null,
    val recipeId: Long? = null
)