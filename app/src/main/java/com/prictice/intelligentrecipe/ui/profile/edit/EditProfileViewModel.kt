package com.prictice.intelligentrecipe.ui.profile.edit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.UploadCategory
import com.prictice.intelligentrecipe.domain.use_case.FileUploadUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.UpdateUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 编辑资料页面的 ViewModel
 *
 * 完整提交流程：
 *  1. 进入页面 -> 拉取一次"我的资料"，预填到表单（仅做一次，由 isInitialized 守卫）
 *  2. 用户改昵称/简介 -> 通过事件实时回写 state
 *  3. 用户挑了新头像 -> 仅缓存本地 Uri，不立刻上传
 *  4. 点击"保存" -> 若有本地头像先上传换 URL，再调用更新接口
 *  5. 成功 -> isSuccess = true，UI 监听后回退上一页
 */
@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val fileUploadUseCase: FileUploadUseCase
) : ViewModel() {



    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state.asStateFlow()

    init {
        loadCurrentProfile()
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.NicknameChanged ->
                _state.update { it.copy(nickname = event.nickname, error = null) }
            is EditProfileEvent.BioChanged ->
                _state.update { it.copy(bio = event.bio, error = null) }
            is EditProfileEvent.AvatarSelected ->
                _state.update { it.copy(localAvatarUri = event.uri, error = null) }
            is EditProfileEvent.Submit -> submit()
            is EditProfileEvent.DismissError ->
                _state.update { it.copy(error = null) }
        }
    }

    /**
     * 拉服务器现存资料并预填表单。
     * 通过 isInitialized 守卫只填一次，避免覆盖用户正在编辑中的内容。
     */
    private fun loadCurrentProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getUserProfileUseCase().collect { result ->
                result.onSuccess { profile ->
                    _state.update {
                        if (it.isInitialized) {
                            //已经预填过，只把 loading 关掉，不再覆盖用户输入
                            it.copy(isLoading = false)
                        } else {
                            it.copy(
                                nickname = profile.nickname,
                                bio = profile.bio,
                                avatarUrl = profile.avatarUrl,
                                isInitialized = true,
                                isLoading = false
                            )
                        }
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "加载资料失败") }
                }
            }
        }
    }

    /**
     * 提交保存：
     *  - 昵称为空直接拦截，不发请求
     *  - 有本地新头像时先上传换 URL，失败则中断
     *  - 最终调用 UpdateUserProfileUseCase 同步到服务器
     */
    private fun submit() {
        val nickname = _state.value.nickname.trim()
        if (nickname.isEmpty()) {
            _state.update { it.copy(error = "昵称不能为空") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            //步骤 1：如果用户选了新头像，先上传拿到 URL；否则沿用旧 URL
            val finalAvatarUrl: String = run {
                val localUri = _state.value.localAvatarUri
                if (localUri == null) {
                    _state.value.avatarUrl
                } else {
                    val uploadResult = fileUploadUseCase(localUri, UploadCategory.AVATAR)
                    val uploaded = uploadResult.getOrNull()
                    if (uploaded == null) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = uploadResult.exceptionOrNull()?.message ?: "头像上传失败"
                            )
                        }
                        return@launch
                    }
                    uploaded
                }
            }

            //步骤 2：调用更新接口
            val result = updateUserProfileUseCase(
                nickname = nickname,
                avatarUrl = finalAvatarUrl,
                bio = _state.value.bio.trim().ifEmpty { null }
            )

            Log.d("Edit Profile Result:","$result")
            result.onSuccess {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        avatarUrl = finalAvatarUrl,
                        localAvatarUri = null
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "保存失败，请检查网络") }
            }
        }
    }
}