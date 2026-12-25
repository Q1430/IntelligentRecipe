package com.prictice.intelligentrecipe.ui.navigation

import androidx.lifecycle.ViewModel
import com.prictice.intelligentrecipe.data.local.SessionEvent
import com.prictice.intelligentrecipe.data.local.SessionManager
import com.prictice.intelligentrecipe.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

/**
 * 全局会话 ViewModel：负责决定启动目标页并向导航层透传会话过期/登出事件
 */
@HiltViewModel
class AppSessionViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    sessionManager: SessionManager
) : ViewModel() {

    val sessionEvents: SharedFlow<SessionEvent> = sessionManager.events

    fun hasSavedSession(): Boolean = tokenManager.hasSessionSync()
}
