package com.prictice.intelligentrecipe.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) :ViewModel(){
    //只有 ViewModel 能修改 UI 状态，外部绝对不能直接改
    private val _state = MutableStateFlow(LoginState())
    val state:StateFlow<LoginState> = _state.asStateFlow()


    fun onEvent(event: LoginEvent){
        when(event){
            is LoginEvent.UsernameChanged ->{
                _state.update { it.copy(username = event.username, error = null) }
            }
            is LoginEvent.PasswordChanged ->{
                _state.update { it.copy(password = event.password, error = null) }
            }
            is LoginEvent.TogglePasswordVisibility ->{
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            is LoginEvent.LoginClicked ->{
                login()
            }
            is LoginEvent.ErrorDismissed -> {
                _state.update { it.copy(error = null) }
            }
        }
    }

    private fun login() {
        val currentUsername = state.value.username
        val currentPassword = state.value.password

        // 基础非空校验
        if (currentUsername.isBlank() || currentPassword.isBlank()) {
            _state.update { it.copy(error = "账号和密码不能为空") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            //调用领域层的 UseCase发起网络请求
            val result = loginUseCase(
                username = currentUsername,
                password = currentPassword
            )

            result.onSuccess {
                _state.update { it.copy(isLoading = false, isLoginSuccessful = true) }
            }.onFailure { exception ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message?:"登录失败，请检查网络或账号密码"
                    )
                }
            }

        }
    }
}