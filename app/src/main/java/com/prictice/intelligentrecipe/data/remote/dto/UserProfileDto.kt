package com.prictice.intelligentrecipe.data.remote.dto

data class UserProfileDto(
    val id:Long,
    val username:String,
    val nickname:String?,
    val avatarUrl:String?,
    val bio:String?
)
