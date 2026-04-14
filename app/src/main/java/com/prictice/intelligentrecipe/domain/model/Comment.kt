package com.prictice.intelligentrecipe.domain.model

data class Comment(
    val id: Long,
    val userId: Long,         // 评论者的 ID
    // 预留给 UI 显示名字 (后端目前没返回，可默认为"用户" + ID)
    val authorName:String,
    val authorAvatar: String,   // 预留给 UI 显示头像 (默认为空)
    val content: String,
    val createdAt: String,
    //用户在“我的评论”里点击评论需要知道来源
    val target: CommentTarget
)
