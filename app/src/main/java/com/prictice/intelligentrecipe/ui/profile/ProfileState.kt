package com.prictice.intelligentrecipe.ui.profile

import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserProfile

data class ProfileState(
    val isLoading: Boolean = false,
    val profile: UserProfile? = null,
    // 模拟一下统计数据（实际开发中后端可以在 getUserProfile 接口里一起返回）
    val likesCount: String = "1.2w",
    val followingCount: String = "320",
    val postsCount: String = "45",

    val tabs: List<String> = listOf("我的动态", "我的收藏"),
    val selectedTab: String = "我的动态",

    val myPosts: List<Post> = emptyList(),
    val myFavorites: List<Recipe> = emptyList(),
    val myLikes:List<Post> = emptyList(),
    val error: String? = null
)