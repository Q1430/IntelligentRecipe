package com.prictice.intelligentrecipe.ui.post.postdetail

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo

sealed class PostDetailEvent {
    object ToggleLike : PostDetailEvent()
    object ToggleFollowAuthor : PostDetailEvent()
    data class InputChanged(val text: String) : PostDetailEvent()
    data class StartReply(val comment: Comment) : PostDetailEvent()
    object CancelReply : PostDetailEvent()
    object SubmitComment : PostDetailEvent()
    data class ToggleCommentLike(val commentId: Long) : PostDetailEvent()
    data class DeleteComment(val commentId: Long) : PostDetailEvent()
    data class CommentSortSelected(val sort: String) : PostDetailEvent()
    object RequestDeletePost : PostDetailEvent()
    object DismissDeletePostDialog : PostDetailEvent()
    object ConfirmDeletePost : PostDetailEvent()
    data class OpenReport(val target: ReportTargetInfo) : PostDetailEvent()
    object DismissReport : PostDetailEvent()
    data class SubmitReport(val reason: String, val description: String) : PostDetailEvent()
    object DismissMessage : PostDetailEvent()
}
