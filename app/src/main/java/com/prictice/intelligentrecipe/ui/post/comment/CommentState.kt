package com.prictice.intelligentrecipe.ui.post.comment

import com.prictice.intelligentrecipe.domain.model.Comment

data class CommentState(
    val postId: Long = 0,
    val comments: List<Comment> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null
)
