package com.prictice.intelligentrecipe.ui.post

import com.prictice.intelligentrecipe.domain.model.Post

data class CommunityState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val tabs: List<String> = listOf("广场", "关注"),
    val selectedTab: String = "广场",
    val likePostIds: Set<Long> = emptySet(),
    val searchQuery: String = "",
    val isSearchMode: Boolean = false,
    val sortOptions: List<String> = listOf("默认", "最新", "热度", "最后评论"),
    val selectedSort: String = "默认",
    val unreadNotificationCount: Int = 0,
    val currentPage: Int = 1,
    val isLoadingMore: Boolean = false,
    val hasMoreData: Boolean = true
)
