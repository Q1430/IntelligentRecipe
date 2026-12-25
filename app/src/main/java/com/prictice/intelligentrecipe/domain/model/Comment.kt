package com.prictice.intelligentrecipe.domain.model

data class Comment(
    val id: Long,
    val userId: Long,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val createdAt: String,
    val target: CommentTarget,
    val parentId: Long? = null,
    val rootId: Long? = null,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val replyToUserName: String? = null,
    val replies: List<Comment> = emptyList()
)
