package com.prictice.intelligentrecipe.data.remote.dto

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

data class CommentDto (
    val id: Long,
    val userId: Long?,
    val content: String?,
    val recipeId: Long?,
    val postId: Long?,
    val createdAt: String?,
    @SerializedName("author")
    val authorDto: AuthorDto?
)
data class AddCommentRequest(
    val content: String,
    val postId: Long? = null,
    val recipeId: Long? = null
)