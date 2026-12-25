package com.prictice.intelligentrecipe.ui.social.follow

import com.prictice.intelligentrecipe.domain.model.UserSimple

enum class FollowTab(val key: String, val label: String) {
    FOLLOWERS("followers", "粉丝"),
    FOLLOWING("following", "关注")
}

data class FollowListState(
    val userId: Long = 0L,
    val selectedTab: FollowTab = FollowTab.FOLLOWERS,
    val followers: List<UserSimple> = emptyList(),
    val following: List<UserSimple> = emptyList(),
    val followersPage: Int = 1,
    val followingPage: Int = 1,
    val hasMoreFollowers: Boolean = true,
    val hasMoreFollowing: Boolean = true,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)
