package com.prictice.intelligentrecipe.ui.profile.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.UpdatePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 修改密码页面的 ViewModel
 *
 * 走纯表单校验 + 单接口提交流程：
 *  1. 监听三个输入框的实时变更
 *  2. 提交前做前端必填、长度、一致性校验
 *  3. 调用 UpdatePasswordUseCase；后端返回成功后置 isSuccess = true
 */
@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val updatePasswordUseCase: UpdatePasswordUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordState())
    val state: StateFlow<ChangePasswordState> = _state.asStateFlow()

    fun onEvent(event: ChangePasswordEvent) {
        when (event) {
            is ChangePasswordEvent.OldPasswordChanged ->
                _state.update { it.copy(oldPassword = event.value, error = null) }
            is ChangePasswordEvent.NewPasswordChanged ->
                _state.update { it.copy(newPassword = event.value, error = null) }
            is ChangePasswordEvent.ConfirmPasswordChanged ->
                _state.update { it.copy(confirmPassword = event.value, error = null) }

            is ChangePasswordEvent.ToggleOldVisible ->
                _state.update { it.copy(isOldVisible = !it.isOldVisible) }
            is ChangePasswordEvent.ToggleNewVisible ->
                _state.update { it.copy(isNewVisible = !it.isNewVisible) }
            is ChangePasswordEvent.ToggleConfirmVisible ->
                _state.update { it.copy(isConfirmVisible = !it.isConfirmVisible) }

            is ChangePasswordEvent.Submit -> submit()
            is ChangePasswordEvent.DismissError ->
                _state.update { it.copy(error = null) }
        }
    }

    /**
     * 表单校验 + 提交
     * 任何一条规则不通过都直接 return，不发请求；通过校验后才进 viewModelScope。
     */
    private fun submit() {
        val s = _state.value
        val old = s.oldPassword
        val new = s.newPassword
        val confirm = s.confirmPassword

        //前端基础校验
        if (old.isBlank() || new.isBlank() || confirm.isBlank()) {
            _state.update { it.copy(error = "三个密码框都需要填写") }
            return
        }
        if (new.length < 6) {
            _state.update { it.copy(error = "新密码长度不能少于 6 位") }
            return
        }
        if (new == old) {
            _state.update { it.copy(error = "新密码不能与旧密码相同") }
            return
        }
        if (new != confirm) {
            _state.update { it.copy(error = "两次输入的新密码不一致") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = updatePasswordUseCase(oldPassword = old, newPassword = new)
            result.onSuccess {
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "修改失败，请检查旧密码是否正确"
                    )
                }
            }
        }
    }
}