package com.prictice.intelligentrecipe.ui.social.notification

import com.prictice.intelligentrecipe.domain.model.AppNotification

data class NotificationState(
    val onlyUnread: Boolean = false,
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val currentPage: Int = 1,
    val hasMore: Boolean = true,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isMarkingAllRead: Boolean = false,
    val message: String? = null,
    val error: String? = null
)
