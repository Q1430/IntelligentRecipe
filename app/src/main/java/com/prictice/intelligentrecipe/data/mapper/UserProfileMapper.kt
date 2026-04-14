package com.prictice.intelligentrecipe.data.mapper

import com.prictice.intelligentrecipe.data.remote.dto.UserProfileDto
import com.prictice.intelligentrecipe.domain.model.User
import com.prictice.intelligentrecipe.domain.model.UserProfile

fun UserProfileDto.toDomain():UserProfile{
    return UserProfile(
        username = this.username,
        nickname = this.nickname?:this.username,
        avatarUrl = this.avatarUrl?:"",
        id = this.id,
        bio = this.bio?:""
    )
}