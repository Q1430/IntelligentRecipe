package com.prictice.intelligentrecipe.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.UsernameChanged ->
                _state.update { it.copy(username = event.username, error = null) }
            is RegisterEvent.EmailChanged ->
                _state.update { it.copy(email = event.email, error = null) }
            is RegisterEvent.PasswordChanged ->
                _state.update { it.copy(password = event.password, error = null) }
            is RegisterEvent.TogglePasswordVisibility ->
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            is RegisterEvent.RegisterClicked ->
                register()
            is RegisterEvent.ErrorDismissed ->
                _state.update { it.copy(error = null) }
        }
    }

    private fun register() {
        val s = _state.value
        if (s.username.isBlank()) {
            _state.update { it.copy(error = "用户名不能为空") }
            return
        }
        if (s.email.isBlank()) {
            _state.update { it.copy(error = "邮箱不能为空") }
            return
        }
        if (s.password.isBlank()) {
            _state.update { it.copy(error = "密码不能为空") }
            return
        }
        if (s.password.length < 6) {
            _state.update { it.copy(error = "密码长度不能少于6位") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = registerUseCase(username = s.username, password = s.password, email = s.email)
            result.onSuccess {
                _state.update { it.copy(isLoading = false, isRegisterSuccessful = true) }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "注册失败，请重试"
                    )
                }
            }
        }
    }
}