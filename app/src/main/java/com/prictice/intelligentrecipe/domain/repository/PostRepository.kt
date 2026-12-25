package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {

    suspend fun createPost(
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit>

    suspend fun getPosts(
        page: Int = 1,
        size: Int = 10,
        sortBy: String = "most_viewed"
    ): Flow<Result<PagedData<Post>>>

    suspend fun getFollowingPosts(
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Post>>>

    suspend fun updatePost(
        postId: Long,
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit>

    suspend fun deletePost(postId: Long): Result<Unit>

    suspend fun searchPost(
        keyword: String,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Post>>>

    suspend fun myPost(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Post>>>

    suspend fun toggleLikePost(postId: Long): Flow<Result<Boolean>>

    suspend fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>>

    suspend fun getPostById(postId: Long): Flow<Result<Post>>
}
