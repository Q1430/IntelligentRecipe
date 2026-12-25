package com.prictice.intelligentrecipe.ui.social.notification

sealed class NotificationEvent {
    data class SetFilter(val onlyUnread: Boolean) : NotificationEvent()
    data class MarkRead(val notificationId: Long) : NotificationEvent()
    object MarkAllRead : NotificationEvent()
    object Refresh : NotificationEvent()
    object LoadMore : NotificationEvent()
    object DismissMessage : NotificationEvent()
}
