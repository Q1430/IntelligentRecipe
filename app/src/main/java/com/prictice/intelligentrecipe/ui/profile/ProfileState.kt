package com.prictice.intelligentrecipe.ui.profile

import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserProfile

/**
 * 个人中心页面的 UI 状态
 *
 * 遵循 MVI 思路：UI 只读，所有状态变更只能通过 ViewModel 内部 _state.update 完成。
 * 把"页面上看得见的所有东西"全部聚合到一个 data class 里，UI 层无需关心数据来源。
 */
data class ProfileState(
    //通用加载/错误状态
    val isLoading: Boolean = false,
    val error: String? = null,

    //当前登录用户的资料（昵称、头像、简介等）
    val profile: UserProfile? = null,

    //顶部统计区——获赞数 / 关注数 / 动态数
    //其中 postsCount 由 myPosts.size 实时计算（loadTabContent 时回填）
    //likes/following 暂未提供后端聚合接口，先用占位文案，后续后端补接口再替换
    val likesCount: String = "—",
    val followingCount: String = "—",
    val postsCount: String = "0",

    //Tab 切换：我的动态 / 我的收藏
    val tabs: List<String> = listOf("我的动态", "我的收藏"),
    val selectedTab: String = "我的动态",

    //两个 Tab 各自的内容列表
    val myPosts: List<Post> = emptyList(),
    val myFavorites: List<Recipe> = emptyList(),
    //当前用户已点赞的帖子列表，用于 PostCard 高亮"已点赞"心形（暂留扩展）
    val myLikes: List<Post> = emptyList(),

    //退出登录确认弹窗
    val showLogoutDialog: Boolean = false,
    //登出完成标志：UI 层观察到此值变 true 后，一次性跳转到登录页
    val isLoggedOut: Boolean = false,

    // 分页相关状态
    val currentPostsPage: Int = 1,
    val currentFavoritesPage: Int = 1,
    val isLoadingMore: Boolean = false,
    val hasMorePosts: Boolean = true,
    val hasMoreFavorites: Boolean = true
)
