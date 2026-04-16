package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {

    // 发帖（title 为必填项）
    suspend fun createPost(
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit>

    // 获取帖子分页列表
    suspend fun getPosts(page: Int = 1, size: Int = 10, sortBy: String = "most_viewed"): Flow<Result<List<Post>>>

    // 更新帖子（只能编辑自己的帖子）
    suspend fun updatePost(
        postId: Long,
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit>

    // 删除帖子
    suspend fun deletePost(postId: Long): Result<Unit>

    // 搜索帖子
    suspend fun searchPost(keyword: String, page: Int = 1, size: Int = 10): Flow<Result<List<Post>>>

    // 查看我发布的所有帖子
    suspend fun myPost(page: Int = 1, size: Int = 10): Flow<Result<List<Post>>>

    // 切换帖子点赞状态
    suspend fun toggleLikePost(postId: Long): Flow<Result<Boolean>>

    // 查询帖子是否已点赞
    suspend fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>>

    //点击帖子卡片后无法获取完整帖子数据
    suspend fun getPostById(postId: Long):Flow<Result<Post>>
}
