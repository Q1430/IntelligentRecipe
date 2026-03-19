package com.prictice.intelligentrecipe.ui.post

sealed class CommunityEvent {
    data class TabSelected(val tab: String) : CommunityEvent()
    data class ToggleLike(val postId: String) : CommunityEvent()
    object RefreshPosts : CommunityEvent()
}