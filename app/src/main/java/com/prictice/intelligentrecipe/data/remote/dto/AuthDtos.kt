package com.prictice.intelligentrecipe.data.remote.dto


//用于登陆注册验证
data class LoginRequest(
    val username:String,
    val password:String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val message: String?
)