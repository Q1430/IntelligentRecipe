package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.UpdatePasswordRequest
import com.prictice.intelligentrecipe.data.remote.dto.UpdateProfileRequest
import com.prictice.intelligentrecipe.domain.model.UserProfile
import com.prictice.intelligentrecipe.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONObject
import javax.inject.Inject

class UserProfileRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserProfileRepository {

    override suspend fun getMyUserProfile(): Flow<Result<UserProfile>> = flow {
        try {
            val dto = apiService.getMyProfile()
            emit(Result.success(dto.toDomain()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun getUserById(id: Long): Flow<Result<UserProfile>> = flow {
        try {
            val dto = apiService.getUserById(id)
            emit(Result.success(dto.toDomain()))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun updateUserProfile(
        nickname: String,
        avatarUrl: String,
        bio: String?
    ): Result<String> {
        return try {
            val message = apiService.updateProfile(UpdateProfileRequest(nickname = nickname, avatarUrl = avatarUrl, bio = bio))
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePassword(oldPassword: String, newPassword: String): Result<Unit> {
        return try {
            val message = apiService.updatePassword(UpdatePasswordRequest(oldPassword = oldPassword, newPassword = newPassword))
            if (message.trimStart().startsWith("{")) {
                val json = JSONObject(message)
                val errorMsg = json.optString("message", "修改失败")
                Result.failure(Exception(errorMsg))
            } else {
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
