package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.remote.api.CommentApi
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.api.NotificationApi
import com.prictice.intelligentrecipe.data.remote.api.ReportApi
import com.prictice.intelligentrecipe.data.remote.api.UserApi
import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.data.remote.dto.CreateReportRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.FollowToggleResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.LikeResponse
import com.prictice.intelligentrecipe.data.remote.dto.NotificationDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.ReadAllResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.ReportDto
import com.prictice.intelligentrecipe.data.remote.dto.UnreadCountResponseDto
import com.prictice.intelligentrecipe.data.remote.dto.UserSimpleDto
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3SocialNotificationRepositoryTest {

    @Test
    fun `social repository handles follow toggle and follower lists accurately`() = runTest {
        val interactionApi = mockk<InteractionApi>()
        val userApi = mockk<UserApi>()
        val notificationApi = mockk<NotificationApi>()
        val reportApi = mockk<ReportApi>()

        coEvery { interactionApi.toggleFollow(42L) } returns ApiResponse(
            code = 200,
            data = FollowToggleResponseDto(isFollowing = true)
        )
        coEvery { interactionApi.getFollowers(42L, 1, 20) } returns ApiResponse(
            code = 200,
            data = PageResponse(
                items = listOf(UserSimpleDto(id = 7L, username = "chef_li", nickname = "李大厨", avatarUrl = "https://img/7.jpg")),
                total = 1L,
                pageNum = 1,
                pageSize = 20,
                pages = 1
            )
        )

        val repo = SocialRepositoryImpl(interactionApi, userApi, notificationApi, reportApi)

        val followRes = repo.toggleFollow(42L)
        assertTrue(followRes.isSuccess)
        assertTrue(followRes.getOrThrow())

        val followersRes = repo.getFollowers(42L, 1, 20)
        assertTrue(followersRes.isSuccess)
        val paged = followersRes.getOrThrow()
        assertEquals(1, paged.items.size)
        assertEquals("李大厨", paged.items.first().displayName)
        assertFalse(paged.hasMore)
    }

    @Test
    fun `social repository handles notifications, unread count, mark all read, and report`() = runTest {
        val interactionApi = mockk<InteractionApi>()
        val userApi = mockk<UserApi>()
        val notificationApi = mockk<NotificationApi>()
        val reportApi = mockk<ReportApi>()

        coEvery { notificationApi.getUnreadCount() } returns ApiResponse(
            code = 200,
            data = UnreadCountResponseDto(unreadCount = 5)
        )
        coEvery { notificationApi.getNotifications(true, 1, 20) } returns ApiResponse(
            code = 200,
            data = PageResponse(
                items = listOf(
                    NotificationDto(
                        id = 101L,
                        type = "PANTRY_EXPIRING",
                        targetType = "PANTRY",
                        targetId = 9L,
                        content = "您的「鲜牛奶」将在 1 天后过期",
                        isRead = false,
                        createdAt = "2026-12-25T08:00:00",
                        actor = null
                    )
                ),
                total = 1L,
                pageNum = 1,
                pageSize = 20,
                pages = 1
            )
        )
        coEvery { notificationApi.markAllRead() } returns ApiResponse(
            code = 200,
            data = ReadAllResponseDto(updatedCount = 5)
        )
        val reportSlot = slot<CreateReportRequestDto>()
        coEvery { reportApi.submitReport(capture(reportSlot)) } returns ApiResponse(
            code = 200,
            data = ReportDto(id = 88L, targetType = "POST", targetId = 12L, reason = "垃圾广告", status = "PENDING")
        )

        val repo = SocialRepositoryImpl(interactionApi, userApi, notificationApi, reportApi)

        assertEquals(5, repo.getUnreadNotificationCount().getOrThrow())
        val notifs = repo.getNotifications(onlyUnread = true, page = 1, size = 20).getOrThrow()
        assertEquals(1, notifs.items.size)
        assertEquals("PANTRY_EXPIRING", notifs.items.first().type)
        assertEquals("2026-12-25", notifs.items.first().createdAt)

        assertEquals(5, repo.markAllNotificationsRead().getOrThrow())

        val reportRes = repo.submitReport("POST", 12L, " 垃圾广告 ", "  ")
        assertTrue(reportRes.isSuccess)
        assertEquals("垃圾广告", reportSlot.captured.reason)
        assertEquals(null, reportSlot.captured.description)
    }

    @Test
    fun `comment repository sends parentId for nested replies and toggles comment likes`() = runTest {
        val commentApi = mockk<CommentApi>()
        val interactionApi = mockk<InteractionApi>()

        val requestSlot = slot<AddCommentRequest>()
        coEvery { commentApi.createComment(capture(requestSlot)) } returns ApiResponse(code = 200, data = Unit)
        coEvery { interactionApi.toggleCommentLike(55L) } returns ApiResponse(
            code = 200,
            data = LikeResponse(isLiked = true)
        )

        val repo = CommentRepositoryImpl(commentApi, interactionApi)

        val replyRes = repo.createComment(
            type = CommentTarget.RecipeTarget(recipeId = 99L),
            id = 99L,
            content = "火候掌握得真好",
            parentId = 10L
        )
        assertTrue(replyRes.isSuccess)
        assertEquals(99L, requestSlot.captured.recipeId)
        assertEquals(null, requestSlot.captured.postId)
        assertEquals(10L, requestSlot.captured.parentId)

        val likeRes = repo.toggleCommentLike(55L)
        assertTrue(likeRes.isSuccess)
        assertTrue(likeRes.getOrThrow())
        coVerify(exactly = 1) { interactionApi.toggleCommentLike(55L) }
    }
}
