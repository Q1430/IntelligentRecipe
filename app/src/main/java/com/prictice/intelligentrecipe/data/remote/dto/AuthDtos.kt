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
    val token: String?,    // 成功时才有这个字段
    val code: Int?,        // 后端报错时返回的自定义状态码
    val message: String?   // 后端报错时返回的提示信息
)