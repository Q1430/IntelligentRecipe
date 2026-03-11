package com.prictice.intelligentrecipe.domain.model

import java.util.Date

data class User(
    val id:String,
    val username:String,
    val password:String,
    val avatarUrl:String,
    val nickname:String,
    val bio:String,
    val role:String,
    val createdAt:Date,
    val updatedAt:Date
)
