package com.prictice.intelligentrecipe.ui.social.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetNotificationsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUnreadNotificationCountUseCase
import com.prictice.intelligentrecipe.domain.use_case.MarkAllNotificationsReadUseCase
import com.prictice.intelligentrecipe.domain.use_case.MarkNotificationReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
    private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationState())
    val state: StateFlow<NotificationState> = _state.asStateFlow()

    init {
        loadUnreadCount()
        loadNotifications(page = 1)
    }

    fun onEvent(event: NotificationEvent) {
        when (event) {
            is NotificationEvent.SetFilter -> {
                if (_state.value.onlyUnread != event.onlyUnread) {
                    _state.update { it.copy(onlyUnread = event.onlyUnread) }
                    loadNotifications(page = 1)
                }
            }
            is NotificationEvent.MarkRead -> markRead(event.notificationId)
            is NotificationEvent.MarkAllRead -> markAllRead()
            is NotificationEvent.Refresh -> {
                loadUnreadCount()
                loadNotifications(page = 1)
            }
            is NotificationEvent.LoadMore -> {
                val cur = _state.value
                if (!cur.isLoading && !cur.isLoadingMore && cur.hasMore) {
                    loadNotifications(page = cur.currentPage + 1)
                }
            }
            is NotificationEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadUnreadCount() {
        viewModelScope.launch {
            getUnreadNotificationCountUseCase().onSuccess { count ->
                _state.update { it.copy(unreadCount = count) }
            }
        }
    }

    private fun loadNotifications(page: Int) {
        val onlyUnread = _state.value.onlyUnread
        viewModelScope.launch {
            _state.update { it.copy(isLoading = page == 1, isLoadingMore = page > 1, error = null) }
            getNotificationsUseCase(onlyUnread = onlyUnread, page = page, size = 20)
                .onSuccess { paged ->
                    _state.update { cur ->
                        val merged = if (page == 1) paged.items
                        else (cur.notifications + paged.items).distinctBy { it.id }
                        cur.copy(
                            notifications = merged,
                            currentPage = paged.pageNum,
                            hasMore = paged.hasMore,
                            isLoading = false,
                            isLoadingMore = false
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = e.message ?: "加载通知失败"
                        )
                    }
                }
        }
    }

    private fun markRead(notificationId: Long) {
        val target = _state.value.notifications.find { it.id == notificationId } ?: return
        if (target.isRead) return

        // 乐观更新为已读
        _state.update { cur ->
            val updatedList = if (cur.onlyUnread) {
                cur.notifications.filterNot { it.id == notificationId }
            } else {
                cur.notifications.map { if (it.id == notificationId) it.copy(isRead = true) else it }
            }
            cur.copy(
                notifications = updatedList,
                unreadCount = (cur.unreadCount - 1).coerceAtLeast(0)
            )
        }

        viewModelScope.launch {
            markNotificationReadUseCase(notificationId).onFailure {
                // 失败时不强行打断跳转，仅刷新未读数
                loadUnreadCount()
            }
        }
    }

    private fun markAllRead() {
        if (_state.value.isMarkingAllRead) return
        viewModelScope.launch {
            _state.update { it.copy(isMarkingAllRead = true) }
            markAllNotificationsReadUseCase().onSuccess { updatedCount ->
                _state.update { cur ->
                    val updatedList = if (cur.onlyUnread) emptyList()
                    else cur.notifications.map { it.copy(isRead = true) }
                    cur.copy(
                        notifications = updatedList,
                        unreadCount = 0,
                        isMarkingAllRead = false,
                        message = if (updatedCount > 0) "已将 $updatedCount 条通知标为已读" else "暂无未读通知"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isMarkingAllRead = false, error = e.message ?: "操作失败") }
            }
        }
    }
}
