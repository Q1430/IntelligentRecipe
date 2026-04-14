package com.prictice.intelligentrecipe.data.remote.dto

data class PostDto(
    val id: Long,
    val title: String?,
    val content: String?,
    val likeCount: Int?,
    val viewCount: Int?,
    val createdAt: String?,
    val relatedRecipeId: Long?,
    val author: AuthorDto?,       // 嵌套的作者对象
    val imageUrls: List<String>?, // 后端返回的图片数组
    val isLiked: Boolean?         // 后端直接告诉我们有没有点赞
)
data class CreatePostRequest(
    val title: String,
    val content: String,
    val relatedRecipeId: Long? = null,
    val imageUrls: List<String>? = null
)

// 用于编辑帖子时，仅更新允许修改的字段
data class UpdatePostRequest(
    val title: String,
    val content: String,
    val relatedRecipeId: Long? = null,
    val imageUrls: List<String>? = null
)