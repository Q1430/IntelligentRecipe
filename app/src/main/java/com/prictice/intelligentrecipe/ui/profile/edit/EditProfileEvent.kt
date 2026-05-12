package com.prictice.intelligentrecipe.ui.profile.edit

import android.net.Uri

/**
 * 编辑资料页面的用户意图事件
 *
 * 表单字段统统通过 XxxChanged 事件回流到 ViewModel，避免在 Composable 里
 * 用 mutableStateOf 自己维护状态，保持"单一数据源"原则。
 */
sealed class EditProfileEvent {
    //昵称输入变化
    data class NicknameChanged(val nickname: String) : EditProfileEvent()
    //个性签名输入变化
    data class BioChanged(val bio: String) : EditProfileEvent()
    //用户从相册选择了新头像（仅持有本地 Uri，提交时再上传到服务器）
    data class AvatarSelected(val uri: Uri) : EditProfileEvent()
    //点击右上角"保存"按钮：先上传头像、再调更新接口
    object Submit : EditProfileEvent()
    //错误提示已被用户感知，清掉 state.error
    object DismissError : EditProfileEvent()
}