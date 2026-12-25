package com.prictice.intelligentrecipe.ui.post.postdetail

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo

data class PostDetailState(
    val post: Post? = null,
    val currentUserId: Long? = null,
    val isFollowingAuthor: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val inputText: String = "",
    val replyingToComment: Comment? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val selectedCommentSort: String = "正序",
    val showDeletePostDialog: Boolean = false,
    val isPostDeleted: Boolean = false,
    val reportTarget: ReportTargetInfo? = null,
    val isReporting: Boolean = false,
    val message: String? = null,
    val error: String? = null
) {
    val isAuthor: Boolean
        get() = currentUserId != null && post?.authorId != null && currentUserId == post.authorId
}
