package com.prictice.intelligentrecipe.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.LoginOutUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 个人中心页面的 ViewModel
 *
 * 职责：
 *  1. 进入页面时拉取"当前登录用户资料 + 默认Tab的内容"
 *  2. 切换 Tab 时按需加载对应数据（动态 / 收藏）
 *  3. 处理"取消收藏"的乐观更新与回滚
 *  4. 处理"退出登录"——清 token 后通过 isLoggedOut 通知 UI 跳转登录页
 *
 * 不在这里做的事：
 *  - 编辑资料、修改密码：拆到独立 ViewModel（EditProfileViewModel / ChangePasswordViewModel），
 *    各自管自己的表单状态，单一职责更清晰。
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val getMyPostUseCase: GetMyPostUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val loginOutUseCase: LoginOutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        //首次进入页面：先拉取个人资料，再加载默认 Tab 的内容
        loadProfileData()
        loadTabContent(state.value.selectedTab)
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.TabSelected -> {
                _state.update { it.copy(selectedTab = event.tab) }
                loadTabContent(event.tab)
            }
            is ProfileEvent.RefreshProfile -> {
                //下拉刷新：资料 + 当前 Tab 都重新拉一遍
                loadProfileData()
                loadTabContent(state.value.selectedTab)
            }
            is ProfileEvent.ToggleFavorite -> toggleFavorite(event.recipeId)

            is ProfileEvent.ShowLogoutDialog ->
                _state.update { it.copy(showLogoutDialog = true) }
            is ProfileEvent.DismissLogoutDialog ->
                _state.update { it.copy(showLogoutDialog = false) }
            is ProfileEvent.ConfirmLogout -> logout()

            is ProfileEvent.DismissError ->
                _state.update { it.copy(error = null) }
        }
    }

    /**
     * 取消收藏（乐观更新策略）：
     *  1. UI 上立刻把卡片移除，给用户"秒响应"的体验
     *  2. 后台异步发请求；若失败则把卡片塞回原位 + 提示错误
     */
    private fun toggleFavorite(recipeId: Long) {
        //先备份要被移除的菜谱，万一网络失败需要回滚
        val recipeToRemove = _state.value.myFavorites.find { it.id == recipeId } ?: return

        //[乐观更新] 立刻从列表里过滤掉
        _state.update { currentState ->
            currentState.copy(
                myFavorites = currentState.myFavorites.filter { it.id != recipeId }
            )
        }

        //发起真实的网络请求同步给后端
        viewModelScope.launch {
            toggleFavoriteUseCase(recipeId).collect { res ->
                res.onFailure { exception ->
                    //[失败回滚] 把刚才移除的卡片再塞回去，并提示错误
                    _state.update { currentState ->
                        currentState.copy(
                            myFavorites = currentState.myFavorites + recipeToRemove,
                            error = exception.message ?: "取消收藏失败，请检查网络"
                        )
                    }
                }
            }
        }
    }

    /**
     * 根据 Tab 名称按需加载对应内容；同时把 postsCount 用真实列表大小回填到顶部统计区。
     */
    private fun loadTabContent(selectedTab: String) {
        viewModelScope.launch {
            when (selectedTab) {
                "我的动态" -> {
                    getMyPostUseCase().collect { result ->
                        result.onSuccess { posts ->
                            _state.update {
                                it.copy(
                                    myPosts = posts,
                                    //顶部统计区"动态"数实时反映真实数量
                                    postsCount = posts.size.toString(),
                                    isLoading = false
                                )
                            }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
                "我的收藏" -> {
                    getFavoritesUseCase().collect { result ->
                        result.onSuccess { favorites ->
                            _state.update { it.copy(myFavorites = favorites, isLoading = false) }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
            }
        }
    }

    /**
     * 拉取当前登录用户的个人资料（昵称、头像、简介等）
     */
    private fun loadProfileData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getUserProfileUseCase().collect { result ->
                result.onSuccess { profile ->
                    _state.update { it.copy(profile = profile, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    /**
     * 退出登录：
     *  - 调用 LoginOutUseCase 清除本地 Token（DataStore）
     *  - 把 isLoggedOut 置为 true；UI 层通过 LaunchedEffect 监听并执行跳转
     */
    private fun logout() {
        viewModelScope.launch {
            loginOutUseCase()
            _state.update {
                it.copy(
                    showLogoutDialog = false,
                    isLoggedOut = true
                )
            }
        }
    }
}