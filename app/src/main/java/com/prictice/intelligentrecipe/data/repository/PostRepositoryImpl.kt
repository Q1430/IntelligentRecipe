package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePostRequest
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PostRepository {

    override suspend fun createPost(
        title: String,
        content: String,
        relatedRecipeId: Long?,
        imageUrls: List<String>
    ): Result<Unit> {
        return try {
            apiService.createPost(
                CreatePostRequest(
                    title = title,
                    content = content,
                    relatedRecipeId = relatedRecipeId,
                    imageUrls = imageUrls.ifEmpty { null }
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPosts(page: Int, size: Int, sortBy: String): Flow<Result<List<Post>>> = flow {
        try {
            val response = apiService.getPosts(page, size, sortBy)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun updatePost(
        postId: Long,
        title: String,
        content: String,
        relatedRecipeId: Long?,
        imageUrls: List<String>
    ): Result<Unit> {
        return try {
            apiService.updatePost(
                id = postId,
                request = UpdatePostRequest(
                    title = title,
                    content = content,
                    relatedRecipeId = relatedRecipeId,
                    imageUrls = imageUrls.ifEmpty { null }
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePost(postId: Long): Result<Unit> {
        return try {
            apiService.deletePost(postId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchPost(keyword: String, page: Int, size: Int): Flow<Result<List<Post>>> = flow {
        try {
            val response = apiService.searchPost(keyword = keyword, page = page, size = size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun myPost(page: Int, size: Int): Flow<Result<List<Post>>> = flow {
        try {
            val response = apiService.myPosts(page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun toggleLikePost(postId: Long): Flow<Result<Boolean>> = flow{
        try {
            val response =  apiService.toggleLike(postId)
            emit(Result.success(response.isLiked))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>> = flow {
        try {
            val response = apiService.checkIsLiked(postId)
            emit(Result.success(response.isLiked))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun getPostById(postId: Long): Flow<Result<Post>>  = flow{
        try {
            val dto = apiService.getPostById(postId)
            emit(Result.success(dto.toDomain()))
        }catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
