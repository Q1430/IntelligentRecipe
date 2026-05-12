package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {

    // 获取当前登录用户的个人信息
    suspend fun getMyUserProfile(): Flow<Result<UserProfile>>

    // 获取指定用户的个人信息（访问他人主页时使用）
    suspend fun getUserById(id: Long): Flow<Result<UserProfile>>

    // 更新个人资料（昵称、头像、简介）
    suspend fun updateUserProfile(nickname: String, avatarUrl: String, bio: String?): Result<String>

    // 修改密码（需要提供旧密码验证）
    suspend fun updatePassword(oldPassword: String, newPassword: String): Result<Unit>
}