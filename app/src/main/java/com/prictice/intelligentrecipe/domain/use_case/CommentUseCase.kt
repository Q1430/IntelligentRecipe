package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.repository.CommentRepository
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(private val repository: CommentRepository) {
    // 强制要求传入 CommentType
    suspend operator fun invoke(targetId: Long, type: CommentTarget, page: Int = 1, size: Int = 20): Flow<Result<List<Comment>>> {
        return repository.getComments(type,targetId, page, size)
    }
}

class AddCommentUseCase @Inject constructor(private val repository: CommentRepository) {
    // 强制要求传入 CommentType
    suspend operator fun invoke(targetId: Long, type: CommentTarget, content: String): Result<Unit> {
        return repository.createComment(
            type = type,
            id = targetId,
            content = content
        )
    }
}

// 删除评论（只能删除自己发布的）
class DeleteCommentUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(commentId: Long): Result<Unit> {
        return repository.deleteComment(commentId)
    }
}