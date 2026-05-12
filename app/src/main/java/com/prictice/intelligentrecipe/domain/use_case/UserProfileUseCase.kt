package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.UserProfile
import com.prictice.intelligentrecipe.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(): Flow<Result<UserProfile>> =
        userProfileRepository.getMyUserProfile()
}

// 获取指定用户信息（访问他人主页时使用）
class GetUserByIdUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(id: Long): Flow<Result<UserProfile>> =
        userProfileRepository.getUserById(id)
}

class UpdateUserProfileUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(
        nickname: String,
        avatarUrl: String,
        bio: String? = null
    ): Result<String> = userProfileRepository.updateUserProfile(nickname, avatarUrl, bio)
}

// 修改密码
class UpdatePasswordUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(
        oldPassword: String,
        newPassword: String
    ): Result<Unit> = userProfileRepository.updatePassword(oldPassword, newPassword)
}
