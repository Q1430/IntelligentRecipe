package com.prictice.intelligentrecipe.data.local

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class SessionEvent {
    data class SessionExpired(val message: String = "登录状态已失效，请重新登录") : SessionEvent()
    data object LoggedOut : SessionEvent()
}

@Singleton
class SessionManager @Inject constructor() {
    private val _events = MutableSharedFlow<SessionEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SessionEvent> = _events.asSharedFlow()

    fun notifySessionExpired(message: String = "登录状态已失效，请重新登录") {
        _events.tryEmit(SessionEvent.SessionExpired(message))
    }

    fun notifyLoggedOut() {
        _events.tryEmit(SessionEvent.LoggedOut)
    }
}
