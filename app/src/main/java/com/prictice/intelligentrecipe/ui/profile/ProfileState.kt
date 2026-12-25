package com.prictice.intelligentrecipe.ui.profile

import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserProfile

data class ProfileState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val profile: UserProfile? = null,
    val followersCount: String = "0",
    val followingCount: String = "0",
    val postsCount: String = "0",
    val unreadNotificationCount: Int = 0,
    val isAdmin: Boolean = false,
    // Tab 切换：我的菜谱 / 我的动态 / 我的收藏
    val tabs: List<String> = listOf("我的菜谱", "我的动态", "我的收藏"),
    val selectedTab: String = "我的菜谱",
    val myRecipes: List<Recipe> = emptyList(),
    val myPosts: List<Post> = emptyList(),
    val myFavorites: List<Recipe> = emptyList(),
    val myLikes: List<Post> = emptyList(),
    val showLogoutDialog: Boolean = false,
    val isLoggedOut: Boolean = false,
    // 删除菜谱二次确认
    val deletingRecipe: Recipe? = null,
    // 分页状态
    val currentRecipesPage: Int = 1,
    val currentPostsPage: Int = 1,
    val currentFavoritesPage: Int = 1,
    val isLoadingMore: Boolean = false,
    val hasMoreRecipes: Boolean = true,
    val hasMorePosts: Boolean = true,
    val hasMoreFavorites: Boolean = true
)
