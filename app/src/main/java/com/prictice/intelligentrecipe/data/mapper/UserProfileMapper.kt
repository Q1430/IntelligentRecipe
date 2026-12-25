package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.UserProfileDto
import com.prictice.intelligentrecipe.domain.model.UserProfile

fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        id = this.id,
        username = this.username,
        nickname = this.nickname ?: this.username,
        avatarUrl = this.avatarUrl ?: "",
        bio = this.bio ?: "",
        followerCount = this.followerCount ?: 0,
        followingCount = this.followingCount ?: 0,
        isFollowing = this.isFollowing ?: false,
        role = this.role
    )
}
