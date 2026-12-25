package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.CommentApi
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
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
    private val commentApi: CommentApi,
    private val interactionApi: InteractionApi
) : CommentRepository {

    override suspend fun getComments(
        type: CommentTarget,
        id: Long,
        page: Int,
        size: Int
    ): Flow<Result<List<Comment>>> = flow {
        val result = safeApiCall {
            commentApi.getComments(
                type = type.toRemoteType(),
                id = id,
                page = page,
                size = size
            )
        }.map { pageResp -> pageResp.items.map { it.toDomain(fallbackTarget = type) } }
        emit(result)
    }.flowOn(Dispatchers.IO)

    override suspend fun createComment(
        type: CommentTarget,
        id: Long,
        content: String,
        parentId: Long?
    ): Result<Unit> {
        return safeUnitApiCall {
            commentApi.createComment(
                AddCommentRequest(
                    content = content,
                    postId = if (type is CommentTarget.PostTarget) type.postId else null,
                    recipeId = if (type is CommentTarget.RecipeTarget) type.recipeId else null,
                    parentId = parentId
                )
            )
        }
    }

    override suspend fun deleteComment(commentId: Long): Result<Unit> {
        return safeUnitApiCall { commentApi.deleteComment(commentId) }
    }

    override suspend fun toggleCommentLike(commentId: Long): Result<Boolean> {
        return safeApiCall { interactionApi.toggleCommentLike(commentId) }.map { it.isLiked }
    }

    private fun CommentTarget.toRemoteType(): String = when (this) {
        is CommentTarget.PostTarget -> "POST"
        is CommentTarget.RecipeTarget -> "RECIPE"
    }
}
