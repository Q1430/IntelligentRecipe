package com.prictice.intelligentrecipe.ui.post.postdetail

sealed class PostDetailEvent {
    object ToggleLike : PostDetailEvent()
    data class InputChanged(val text: String) : PostDetailEvent()
    object SubmitComment : PostDetailEvent()
    data class CommentSortSelected(val sort: String) : PostDetailEvent()
}
