package com.prictice.intelligentrecipe.ui.auth

// 用户在页面上能做的所有操作
sealed class LoginEvent {
    data class UsernameChanged(val username: String) : LoginEvent()
    data class PasswordChanged(val password: String) : LoginEvent()
    object TogglePasswordVisibility : LoginEvent()
    object LoginClicked : LoginEvent()
    object ErrorDismissed : LoginEvent()
}