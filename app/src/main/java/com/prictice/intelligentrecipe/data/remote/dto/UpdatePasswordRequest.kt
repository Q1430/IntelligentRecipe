package com.prictice.intelligentrecipe.data.remote.dto

data class UpdatePasswordRequest(
    val oldPassword: String,  // 旧密码（后端用于验证身份）
    val newPassword: String   // 新密码
)