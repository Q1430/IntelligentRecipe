package com.prictice.intelligentrecipe.ui.profile.password

/**
 * 修改密码页面的 UI 状态
 *
 * 业务规则（前端校验，后端最终为准）：
 *  - 三个字段都不能为空
 *  - 新密码长度 >= 6
 *  - 新密码不能等于旧密码
 *  - 新密码 == 确认密码
 */
data class ChangePasswordState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",

    //三个密码框分别控制"明文/密文"显示
    val isOldVisible: Boolean = false,
    val isNewVisible: Boolean = false,
    val isConfirmVisible: Boolean = false,

    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false  //提交成功标志，UI 监听后回退
)