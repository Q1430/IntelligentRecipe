package com.prictice.intelligentrecipe.ui.profile.password

/**
 * 修改密码页面的用户意图事件
 */
sealed class ChangePasswordEvent {
    //旧密码输入变化
    data class OldPasswordChanged(val value: String) : ChangePasswordEvent()
    //新密码输入变化
    data class NewPasswordChanged(val value: String) : ChangePasswordEvent()
    //确认新密码输入变化
    data class ConfirmPasswordChanged(val value: String) : ChangePasswordEvent()

    //三个密码框各自的"显示/隐藏密码"切换
    object ToggleOldVisible : ChangePasswordEvent()
    object ToggleNewVisible : ChangePasswordEvent()
    object ToggleConfirmVisible : ChangePasswordEvent()

    //点击右上角"提交"
    object Submit : ChangePasswordEvent()
    //错误已被用户感知，清掉 state.error
    object DismissError : ChangePasswordEvent()
}