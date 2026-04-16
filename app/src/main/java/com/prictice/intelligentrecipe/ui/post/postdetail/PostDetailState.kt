package com.prictice.intelligentrecipe.ui.post.postdetail

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.Post

data class PostDetailState(
    val post: Post? = null,
    val comments: List<Comment> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val selectedCommentSort: String = "正序",
    val error: String? = null
)
