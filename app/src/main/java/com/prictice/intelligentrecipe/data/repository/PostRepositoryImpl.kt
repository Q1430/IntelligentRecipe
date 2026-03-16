package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) :PostRepository {
    override suspend fun createPost(content: String, imageUrls: List<String>): Result<Unit>{
        return try {
            apiService.createPost(CreatePostRequest(content, imageUrls))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPosts(page: Int, size: Int): Flow<Result<List<Post>>>  = flow{
        try {
            val response = apiService.getPosts(page, size)
            emit(Result.success(response.items.map { it.toDomain() }))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

    override suspend fun toggleLikePost(postId: Long): Result<Unit> {
        return try {
            apiService.toggleLike(postId)
            Result.success(Unit)
        }catch (e:Exception){
            Result.failure(e)
        }
    }

    override suspend fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>>  = flow{
        try {
            val response = apiService.checkIsLiked(postId)
            Result.success(response)
        }catch (e:Exception){
            Result.failure(e)
        }
    }

    override suspend fun searchPost(keyword: String): Flow<Result<List<Post>>>  = flow{
        try {
            val dtos = apiService.searchPost(keyword)
            emit(Result.success(dtos.items.map { it.toDomain()}))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

    override suspend fun myPost(): Flow<Result<List<Post>>>  = flow{
        try {
            val dtos = apiService.myPosts()
            emit(Result.success(dtos.items.map { it.toDomain()}))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }

    override suspend fun deletePost(postId: Long): Result<Unit> {
       return try {
           apiService.deletePost(postId)
           Result.success(Unit)
       }catch (e:Exception){
           Result.failure(e)
       }
    }
}