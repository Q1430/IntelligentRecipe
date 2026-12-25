package com.prictice.intelligentrecipe.ui.social.userspace

import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserProfile
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo

enum class UserSpaceTab(val label: String) {
    POSTS("Ta 的动态"),
    RECIPES("Ta 的菜谱")
}

data class UserSpaceState(
    val userId: Long = 0L,
    val isSelf: Boolean = false,
    val profile: UserProfile? = null,
    val selectedTab: UserSpaceTab = UserSpaceTab.POSTS,
    val posts: List<Post> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    val postsPage: Int = 1,
    val recipesPage: Int = 1,
    val hasMorePosts: Boolean = true,
    val hasMoreRecipes: Boolean = true,
    val likedPostIds: Set<Long> = emptySet(),
    val isLoadingProfile: Boolean = false,
    val isLoadingContent: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isFollowSubmitting: Boolean = false,
    val reportTarget: ReportTargetInfo? = null,
    val isReporting: Boolean = false,
    val message: String? = null,
    val error: String? = null
)
