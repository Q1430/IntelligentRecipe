package com.prictice.intelligentrecipe.data.remote.dto

data class UserProfileDto(
    val id: Long,
    val username: String,
    val nickname: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val followerCount: Int? = null,
    val followingCount: Int? = null,
    val isFollowing: Boolean? = null,
    val role: String? = null
)
