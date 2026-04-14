package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.repository.CommentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : CommentRepository {

    override suspend fun getComments(
        type: CommentTarget,
        id: Long,
        page: Int,
        size: Int
    ): Flow<Result<List<Comment>>> = flow {
        try {
            // 将密封类映射为后端期望的字符串类型
            val typeString = type.toRemoteType()
            val response = apiService.getComments(
                type = typeString,
                id = id,
                page = page,
                size = size
            )
            emit(Result.success(response.items.map { it.toDomain() }))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun createComment(
        type: CommentTarget,
        id: Long,
        content: String
    ): Result<Unit> {
        return try {
            apiService.createComment(
                AddCommentRequest(
                    content = content,
                    postId = if (type is CommentTarget.PostTarget) type.postId else null,
                    recipeId = if (type is CommentTarget.RecipeTarget) type.recipeId else null
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteComment(commentId: Long): Result<Unit> {
        return try {
            apiService.deleteComment(commentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 将密封类转为后端约定的字符串（集中在此处避免分散）
    private fun CommentTarget.toRemoteType(): String = when (this) {
        is CommentTarget.PostTarget -> "POST"
        is CommentTarget.RecipeTarget -> "RECIPE"
    }
}
