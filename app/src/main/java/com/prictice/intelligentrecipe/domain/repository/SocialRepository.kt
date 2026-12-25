package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.AppNotification
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserSimple

interface SocialRepository {
    // 关注关系与用户公开内容
    suspend fun toggleFollow(userId: Long): Result<Boolean>
    suspend fun getFollowers(userId: Long, page: Int = 1, size: Int = 20): Result<PagedData<UserSimple>>
    suspend fun getFollowing(userId: Long, page: Int = 1, size: Int = 20): Result<PagedData<UserSimple>>
    suspend fun getUserPosts(userId: Long, page: Int = 1, size: Int = 10): Result<PagedData<Post>>
    suspend fun getUserRecipes(userId: Long, page: Int = 1, size: Int = 10): Result<PagedData<Recipe>>

    // 站内通知中心
    suspend fun getNotifications(onlyUnread: Boolean = false, page: Int = 1, size: Int = 20): Result<PagedData<AppNotification>>
    suspend fun getUnreadNotificationCount(): Result<Int>
    suspend fun markNotificationRead(id: Long): Result<Unit>
    suspend fun markAllNotificationsRead(): Result<Int>

    // 内容举报
    suspend fun submitReport(
        targetType: String,
        targetId: Long,
        reason: String,
        description: String? = null
    ): Result<Unit>
}
