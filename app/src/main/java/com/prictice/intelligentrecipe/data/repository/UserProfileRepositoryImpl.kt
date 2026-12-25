package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.UserApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeMessageApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePasswordRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateProfileRequest
import com.prictice.intelligentrecipe.domain.model.UserProfile
import com.prictice.intelligentrecipe.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserProfileRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val tokenManager: TokenManager
) : UserProfileRepository {

    override suspend fun getMyUserProfile(): Flow<Result<UserProfile>> = flow {
        val result = safeApiCall { userApi.getMyProfile() }.map { it.toDomain() }
        emit(result)
    }

    override suspend fun getUserById(id: Long): Flow<Result<UserProfile>> = flow {
        val result = safeApiCall { userApi.getUserById(id) }.map { it.toDomain() }
        emit(result)
    }

    override suspend fun updateUserProfile(
        nickname: String,
        avatarUrl: String,
        bio: String?
    ): Result<String> {
        return safeMessageApiCall {
            userApi.updateProfile(
                UpdateProfileRequest(
                    nickname = nickname.ifBlank { null },
                    avatarUrl = avatarUrl.ifBlank { null },
                    bio = bio?.ifBlank { null }
                )
            )
        }
    }

    override suspend fun updatePassword(oldPassword: String, newPassword: String): Result<Unit> {
        return safeUnitApiCall {
            userApi.updatePassword(
                UpdatePasswordRequest(oldPassword = oldPassword, newPassword = newPassword)
            )
        }.onSuccess {
            // 后端改密成功后立即吊销所有历史双令牌，本地必须同步清空
            tokenManager.clearToken()
        }
    }
}
