package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    suspend fun getMyUserProfile():Flow<Result<UserProfile>>

    suspend fun updateUserProfile(nickname:String, avatarUrl:String):Result<Unit>
}