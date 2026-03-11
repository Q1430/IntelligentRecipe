package com.prictice.intelligentrecipe.data.remote.dto

data class AuthorDto(
    val id: Long,
    val username: String?,
    val nickname: String?,
    val avatarUrl: String?
)