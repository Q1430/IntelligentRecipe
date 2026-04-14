package com.prictice.intelligentrecipe.domain.model

data class UserProfile(
    val id:Long,
    val username:String,
    val nickname:String,
    val avatarUrl:String,
    val bio:String
)
