package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.CommentDto
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget

fun CommentDto.toDomain(fallbackTarget: CommentTarget? = null): Comment {
    val formattedDate = this.createdAt?.substringBefore("T") ?: "刚刚"

    val target = when {
        this.recipeId != null -> CommentTarget.RecipeTarget(this.recipeId)
        this.postId != null -> CommentTarget.PostTarget(this.postId)
        fallbackTarget != null -> fallbackTarget
        else -> CommentTarget.PostTarget(0L)
    }

    return Comment(
        id = this.id,
        userId = this.userId ?: this.authorDto?.id ?: 0L,
        authorAvatar = this.authorDto?.avatarUrl ?: "",
        content = this.content ?: "",
        createdAt = formattedDate,
        target = target,
        authorName = this.authorDto?.nickname ?: this.authorDto?.username ?: "匿名",
        parentId = this.parentId,
        rootId = this.rootId,
        likeCount = this.likeCount ?: 0,
        isLiked = this.isLiked ?: false,
        replyToUserName = this.replyToUser?.nickname ?: this.replyToUser?.username,
        replies = this.replies?.map { it.toDomain(target) } ?: emptyList()
    )
}
