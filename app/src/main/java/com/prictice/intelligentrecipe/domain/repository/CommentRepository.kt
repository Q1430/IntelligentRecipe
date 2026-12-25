package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    suspend fun getComments(type: CommentTarget, id: Long, page: Int, size: Int): Flow<Result<List<Comment>>>

    suspend fun createComment(
        type: CommentTarget,
        id: Long,
        content: String,
        parentId: Long? = null
    ): Result<Unit>

    suspend fun deleteComment(commentId: Long): Result<Unit>

    suspend fun toggleCommentLike(commentId: Long): Result<Boolean>
}
