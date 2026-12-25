package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.AppNotification
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserSimple
import com.prictice.intelligentrecipe.domain.repository.SocialRepository
import javax.inject.Inject

class ToggleFollowUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(userId: Long): Result<Boolean> = repository.toggleFollow(userId)
}

class GetFollowersUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(userId: Long, page: Int = 1, size: Int = 20): Result<PagedData<UserSimple>> =
        repository.getFollowers(userId, page, size)
}

class GetFollowingUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(userId: Long, page: Int = 1, size: Int = 20): Result<PagedData<UserSimple>> =
        repository.getFollowing(userId, page, size)
}

class GetUserPostsUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(userId: Long, page: Int = 1, size: Int = 10): Result<PagedData<Post>> =
        repository.getUserPosts(userId, page, size)
}

class GetUserRecipesUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(userId: Long, page: Int = 1, size: Int = 10): Result<PagedData<Recipe>> =
        repository.getUserRecipes(userId, page, size)
}

class GetNotificationsUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(
        onlyUnread: Boolean = false,
        page: Int = 1,
        size: Int = 20
    ): Result<PagedData<AppNotification>> = repository.getNotifications(onlyUnread, page, size)
}

class GetUnreadNotificationCountUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(): Result<Int> = repository.getUnreadNotificationCount()
}

class MarkNotificationReadUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.markNotificationRead(id)
}

class MarkAllNotificationsReadUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(): Result<Int> = repository.markAllNotificationsRead()
}

class SubmitReportUseCase @Inject constructor(private val repository: SocialRepository) {
    suspend operator fun invoke(
        targetType: String,
        targetId: Long,
        reason: String,
        description: String? = null
    ): Result<Unit> = repository.submitReport(targetType, targetId, reason, description)
}
