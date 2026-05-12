package com.prictice.intelligentrecipe.ui.profile.edit

import android.net.Uri

/**
 * 编辑资料页面的 UI 状态
 *
 * - nickname / bio：直接绑定到 OutlinedTextField
 * - avatarUrl：服务器返回的旧头像（用于在用户没换图时直接复用，免去重复上传）
 * - localAvatarUri：用户刚从本地相册选中的图片，提交时会被上传到服务器换成新 URL
 * - isInitialized：标记"是否已用服务器数据预填表单"，防止 Compose 在重组时
 *   反复用网络数据覆盖用户正在编辑的内容
 */
data class EditProfileState(
    val isLoading: Boolean = false,        //提交中（含图片上传 + 资料更新）
    val isInitialized: Boolean = false,    //表单是否已用服务器数据预填过
    val error: String? = null,
    val isSuccess: Boolean = false,        //提交成功标志，UI 收到后回退到上一页

    val nickname: String = "",
    val bio: String = "",
    val avatarUrl: String = "",            //服务器现存头像 URL
    val localAvatarUri: Uri? = null        //用户新选的本地图片，未上传
)