package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PostRepository @Inject constructor(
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

//    override suspend fun toggleLikePost(postId: Long): Result<Unit> {
//        return try {
//            apiService.toggleLike
//        }
//    }
//    override fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>> {
//        TODO("Not yet implemented")
//    }
}