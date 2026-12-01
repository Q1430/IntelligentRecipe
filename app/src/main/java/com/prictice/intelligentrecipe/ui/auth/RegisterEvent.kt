package com.prictice.intelligentrecipe.ui.auth

sealed class RegisterEvent {
    data class UsernameChanged(val username: String) : RegisterEvent()
    data class EmailChanged(val email: String) : RegisterEvent()
    data class PasswordChanged(val password: String) : RegisterEvent()
    object TogglePasswordVisibility : RegisterEvent()
    object RegisterClicked : RegisterEvent()
    object ErrorDismissed : RegisterEvent()
}