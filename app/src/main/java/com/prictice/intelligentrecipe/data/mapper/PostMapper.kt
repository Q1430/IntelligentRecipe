package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.domain.model.Post

fun PostDto.toDomain(): Post {
    val formattedTime = this.createdAt?.substringBefore("T") ?: "刚刚"
    val authorName = this.author?.nickname ?: this.author?.username ?: "匿名用户"
    return Post(
        id = this.id,
        title = this.title ?: "无标题",
        content = this.content ?: "无内容",
        authorName = authorName,
        authorAvatar = this.author?.avatarUrl ?: "",
        imageUrls = this.imageUrls ?: emptyList(),
        likeCount = this.likeCount ?: 0,
        viewCount = this.viewCount ?: 0,
        createdAt = formattedTime,
        relatedRecipeId = this.relatedRecipeId,
        isLiked = this.isLiked ?: false,
        authorId = this.author?.id,
        commentCount = this.commentCount ?: 0,
        relatedRecipeTitle = this.relatedRecipeTitle,
        relatedRecipeCover = this.relatedRecipeCover
    )
}
