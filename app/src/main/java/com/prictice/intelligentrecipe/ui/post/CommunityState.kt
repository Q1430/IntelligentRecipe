package com.prictice.intelligentrecipe.ui.post

import com.prictice.intelligentrecipe.domain.model.Post

data class CommunityState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val tabs: List<String> = listOf("广场", "关注", "最新"),
    val selectedTab: String = tabs.first(),
    val likePostIds:Set<Long> = emptySet(),
    val searchQuery:String = "",
    val isSearchMode:Boolean = false
)