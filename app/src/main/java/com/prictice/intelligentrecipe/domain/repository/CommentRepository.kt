package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import kotlinx.coroutines.flow.Flow

interface CommentRepository {

    suspend fun getComments(type: CommentTarget, id: Long, page: Int, size: Int): Flow<Result<List<Comment>>>

    suspend fun createComment(type: CommentTarget, id: Long, content: String): Result<Unit>

    // 删除评论（只能删除自己发布的评论）
    suspend fun deleteComment(commentId: Long): Result<Unit>
}