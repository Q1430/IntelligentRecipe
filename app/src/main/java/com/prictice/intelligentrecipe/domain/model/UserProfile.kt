package com.prictice.intelligentrecipe.domain.model

data class UserProfile(
    val id: Long,
    val username: String,
    val nickname: String,
    val avatarUrl: String,
    val bio: String,
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowing: Boolean = false,
    val role: String? = null
)
