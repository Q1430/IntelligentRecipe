package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.api.PostApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.CreatePostRequest
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePostRequest
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val postApi: PostApi,
    private val interactionApi: InteractionApi
) : PostRepository {

    override suspend fun createPost(
        title: String,
        content: String,
        relatedRecipeId: Long?,
        imageUrls: List<String>
    ): Result<Unit> {
        return safeUnitApiCall {
            postApi.createPost(
                CreatePostRequest(
                    title = title,
                    content = content,
                    relatedRecipeId = relatedRecipeId,
                    imageUrls = imageUrls.ifEmpty { null }
                )
            )
        }
    }

    override suspend fun getPosts(
        page: Int,
        size: Int,
        sortBy: String
    ): Flow<Result<PagedData<Post>>> = flow {
        emit(safeApiCall { postApi.getPosts(page, size, sortBy) }.map { it.toPagedDomain() })
    }

    override suspend fun getFollowingPosts(
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Post>>> = flow {
        emit(safeApiCall { postApi.getFollowingPosts(page, size) }.map { it.toPagedDomain() })
    }

    override suspend fun updatePost(
        postId: Long,
        title: String,
        content: String,
        relatedRecipeId: Long?,
        imageUrls: List<String>
    ): Result<Unit> {
        return safeUnitApiCall {
            postApi.updatePost(
                id = postId,
                request = UpdatePostRequest(
                    title = title,
                    content = content,
                    relatedRecipeId = relatedRecipeId,
                    imageUrls = imageUrls.ifEmpty { null }
                )
            )
        }
    }

    override suspend fun deletePost(postId: Long): Result<Unit> {
        return safeUnitApiCall { postApi.deletePost(postId) }
    }

    override suspend fun searchPost(
        keyword: String,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Post>>> = flow {
        emit(
            safeApiCall { postApi.searchPost(keyword = keyword, page = page, size = size) }
                .map { it.toPagedDomain() }
        )
    }

    override suspend fun myPost(page: Int, size: Int): Flow<Result<PagedData<Post>>> = flow {
        emit(safeApiCall { postApi.myPosts(page, size) }.map { it.toPagedDomain() })
    }

    override suspend fun toggleLikePost(postId: Long): Flow<Result<Boolean>> = flow {
        emit(safeApiCall { interactionApi.togglePostLike(postId) }.map { it.isLiked })
    }

    override suspend fun checkPostIsLiked(postId: Long): Flow<Result<Boolean>> = flow {
        emit(safeApiCall { interactionApi.checkPostIsLiked(postId) }.map { it.isLiked })
    }

    override suspend fun getPostById(postId: Long): Flow<Result<Post>> = flow {
        emit(safeApiCall { postApi.getPostById(postId) }.map { it.toDomain() })
    }

    private fun PageResponse<PostDto>.toPagedDomain(): PagedData<Post> {
        return PagedData(
            items = items.map { it.toDomain() },
            total = total,
            pageNum = pageNum,
            pageSize = pageSize,
            pages = pages
        )
    }
}
