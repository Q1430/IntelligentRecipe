package com.prictice.intelligentrecipe.domain.model
import java.util.Date

data class Post(
    val id: String,
    val title: String,
    val content: String,
    val authorName: String,     // UI 直接显示这个名字 (优先昵称，没有就用用户名)
    val authorAvatar: String,   // UI 显示的头像
    val imageUrls: List<String>,// 帖子附带的图片列表
    val likeCount: Int,
    val viewCount: Int,
    val createdAt: String,      // 格式化后的时间
    val relatedRecipeId: String?, // 关联的菜谱ID（如果有的话，UI 可以多画一个跳转按钮）
    val isLiked: Boolean        // 当前登录用户是否点赞了这个帖子 (UI 画红心/白心)
)