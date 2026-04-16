package com.prictice.intelligentrecipe.ui.post.comment

sealed class CommentEvent {
    data class InputChanged(val text: String) : CommentEvent()
    object Submit : CommentEvent()
    object Refresh : CommentEvent()
}
