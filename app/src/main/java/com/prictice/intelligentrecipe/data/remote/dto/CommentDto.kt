package com.prictice.intelligentrecipe.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CommentDto(
    val id: Long,
    val userId: Long? = null,
    val content: String? = null,
    val recipeId: Long? = null,
    val postId: Long? = null,
    val parentId: Long? = null,
    val rootId: Long? = null,
    val likeCount: Int? = null,
    val isLiked: Boolean? = null,
    val createdAt: String? = null,
    @SerializedName("author")
    val authorDto: AuthorDto? = null,
    val replyToUser: AuthorDto? = null,
    val replies: List<CommentDto>? = null
)

data class AddCommentRequest(
    val content: String,
    val postId: Long? = null,
    val recipeId: Long? = null,
    val parentId: Long? = null
)
