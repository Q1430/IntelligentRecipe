package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.UserProfile
import com.prictice.intelligentrecipe.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(private val userProfileRepository: UserProfileRepository){
    suspend operator fun invoke():Flow<Result<UserProfile>> = userProfileRepository.getMyUserProfile()
}

class UpdateUserProfileUseCase @Inject constructor(private val userProfileRepository: UserProfileRepository){
    suspend operator fun invoke(nickname:String,avatarUrl:String):Result<Unit> =userProfileRepository.updateUserProfile(nickname,avatarUrl)
}