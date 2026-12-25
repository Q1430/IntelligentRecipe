package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(
        targetId: Long,
        type: CommentTarget,
        page: Int = 1,
        size: Int = 20
    ): Flow<Result<List<Comment>>> = repository.getComments(type, targetId, page, size)
}

class AddCommentUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(
        targetId: Long,
        type: CommentTarget,
        content: String,
        parentId: Long? = null
    ): Result<Unit> = repository.createComment(
        type = type,
        id = targetId,
        content = content,
        parentId = parentId
    )
}

class DeleteCommentUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(commentId: Long): Result<Unit> = repository.deleteComment(commentId)
}

class ToggleCommentLikeUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(commentId: Long): Result<Boolean> =
        repository.toggleCommentLike(commentId)
}
