package com.prictice.intelligentrecipe.ui.post

sealed class CommunityEvent {
    data class TabSelected(val tab: String) : CommunityEvent()
    data class ToggleLike(val postId: Long) : CommunityEvent()
    object RefreshPosts : CommunityEvent()
    object ToggleSearchMode : CommunityEvent()
    data class SearchQueryChanged(val query: String) : CommunityEvent()
    data class SortSelected(val sort: String) : CommunityEvent()
    object LoadMorePosts : CommunityEvent() // 加载更多事件
}