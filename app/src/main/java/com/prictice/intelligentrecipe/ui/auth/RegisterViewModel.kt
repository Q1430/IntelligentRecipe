package com.prictice.intelligentrecipe.ui.auth

import android.util.Patterns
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

    companion object {
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_\\u4e00-\\u9fa5]+$")
    }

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
            is RegisterEvent.RegisterClicked -> register()
            is RegisterEvent.ErrorDismissed ->
                _state.update { it.copy(error = null) }
        }
    }

    private fun register() {
        val s = _state.value
        val username = s.username.trim()
        val email = s.email.trim()
        val password = s.password

        if (username.length !in 3..50) {
            _state.update { it.copy(error = "用户名长度需为 3~50 个字符") }
            return
        }
        if (!USERNAME_REGEX.matches(username)) {
            _state.update { it.copy(error = "用户名仅支持字母、数字、下划线和中文") }
            return
        }
        if (email.isBlank() || email.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _state.update { it.copy(error = "请输入合法的邮箱地址") }
            return
        }
        if (password.length !in 8..64) {
            _state.update { it.copy(error = "密码长度需为 8~64 位") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = registerUseCase(username = username, password = password, email = email)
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
