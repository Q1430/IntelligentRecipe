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
                _state.update {
                    it.copy(
                        currentPostsPage = 1,
                        currentFavoritesPage = 1,
                        hasMorePosts = true,
                        hasMoreFavorites = true
                    )
                }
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

            is ProfileEvent.LoadMorePosts -> loadMorePosts()
            is ProfileEvent.LoadMoreFavorites -> loadMoreFavorites()
        }
    }

    private fun toggleFavorite(recipeId: Long) {
        val recipeToRemove = _state.value.myFavorites.find { it.id == recipeId } ?: return

        _state.update { currentState ->
            currentState.copy(
                myFavorites = currentState.myFavorites.filter { it.id != recipeId }
            )
        }

        viewModelScope.launch {
            toggleFavoriteUseCase(recipeId).collect { res ->
                res.onFailure { exception ->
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

    private fun loadTabContent(selectedTab: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (selectedTab) {
                "我的动态" -> {
                    _state.update {
                        it.copy(currentPostsPage = 1, hasMorePosts = true)
                    }
                    getMyPostUseCase(page = 1, size = 10).collect { result ->
                        result.onSuccess { posts ->
                            _state.update {
                                it.copy(
                                    myPosts = posts,
                                    postsCount = posts.size.toString(),
                                    isLoading = false,
                                    currentPostsPage = 1,
                                    hasMorePosts = posts.size >= 10
                                )
                            }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
                "我的收藏" -> {
                    _state.update {
                        it.copy(currentFavoritesPage = 1, hasMoreFavorites = true)
                    }
                    getFavoritesUseCase(page = 1, size = 10).collect { result ->
                        result.onSuccess { favorites ->
                            _state.update {
                                it.copy(
                                    myFavorites = favorites,
                                    isLoading = false,
                                    currentFavoritesPage = 1,
                                    hasMoreFavorites = favorites.size >= 10
                                )
                            }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
            }
        }
    }

    private fun loadMorePosts() {
        if (_state.value.isLoadingMore || !_state.value.hasMorePosts || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val nextPage = _state.value.currentPostsPage + 1

            getMyPostUseCase(page = nextPage, size = 10).collect { result ->
                result.onSuccess { newPosts ->
                    _state.update {
                        it.copy(
                            myPosts = it.myPosts + newPosts,
                            currentPostsPage = nextPage,
                            isLoadingMore = false,
                            hasMorePosts = newPosts.size >= 10,
                            postsCount = (it.myPosts.size + newPosts.size).toString()
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoadingMore = false, error = e.message ?: "加载更多动态失败")
                    }
                }
            }
        }
    }

    private fun loadMoreFavorites() {
        if (_state.value.isLoadingMore || !_state.value.hasMoreFavorites || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val nextPage = _state.value.currentFavoritesPage + 1

            getFavoritesUseCase(page = nextPage, size = 10).collect { result ->
                result.onSuccess { newFavorites ->
                    _state.update {
                        it.copy(
                            myFavorites = it.myFavorites + newFavorites,
                            currentFavoritesPage = nextPage,
                            isLoadingMore = false,
                            hasMoreFavorites = newFavorites.size >= 10
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoadingMore = false, error = e.message ?: "加载更多收藏失败")
                    }
                }
            }
        }
    }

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