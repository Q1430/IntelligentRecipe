package com.prictice.intelligentrecipe.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.CheckIsAdminUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetFavoritesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUnreadNotificationCountUseCase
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
    private val getMyRecipesUseCase: GetMyRecipesUseCase,
    private val deleteRecipeUseCase: DeleteRecipeUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val getMyPostUseCase: GetMyPostUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val loginOutUseCase: LoginOutUseCase,
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase,
    private val checkIsAdminUseCase: CheckIsAdminUseCase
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
                        currentRecipesPage = 1,
                        currentPostsPage = 1,
                        currentFavoritesPage = 1,
                        hasMoreRecipes = true,
                        hasMorePosts = true,
                        hasMoreFavorites = true
                    )
                }
                loadProfileData()
                loadTabContent(state.value.selectedTab)
            }
            is ProfileEvent.ToggleFavorite -> toggleFavorite(event.recipeId)
            is ProfileEvent.RequestDeleteRecipe -> _state.update { it.copy(deletingRecipe = event.recipe) }
            is ProfileEvent.DismissDeleteRecipeDialog -> _state.update { it.copy(deletingRecipe = null) }
            is ProfileEvent.ConfirmDeleteRecipe -> confirmDeleteRecipe()
            is ProfileEvent.ShowLogoutDialog -> _state.update { it.copy(showLogoutDialog = true) }
            is ProfileEvent.DismissLogoutDialog -> _state.update { it.copy(showLogoutDialog = false) }
            is ProfileEvent.ConfirmLogout -> logout()
            is ProfileEvent.DismissError -> _state.update { it.copy(error = null, message = null) }
            is ProfileEvent.LoadMoreRecipes -> loadMoreRecipes()
            is ProfileEvent.LoadMorePosts -> loadMorePosts()
            is ProfileEvent.LoadMoreFavorites -> loadMoreFavorites()
        }
    }

    private fun confirmDeleteRecipe() {
        val target = _state.value.deletingRecipe ?: return
        _state.update { it.copy(deletingRecipe = null) }
        viewModelScope.launch {
            val res = deleteRecipeUseCase(target.id)
            res.onSuccess {
                _state.update {
                    it.copy(
                        myRecipes = it.myRecipes.filterNot { r -> r.id == target.id },
                        message = "菜谱「${target.title}」已删除"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除菜谱失败") }
            }
        }
    }

    private fun toggleFavorite(recipeId: Long) {
        val recipeToRemove = _state.value.myFavorites.find { it.id == recipeId } ?: return
        _state.update { currentState ->
            currentState.copy(myFavorites = currentState.myFavorites.filter { it.id != recipeId })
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
                "我的菜谱" -> {
                    _state.update { it.copy(currentRecipesPage = 1, hasMoreRecipes = true) }
                    getMyRecipesUseCase(page = 1, size = 10).collect { result ->
                        result.onSuccess { paged ->
                            _state.update {
                                it.copy(
                                    myRecipes = paged.items,
                                    isLoading = false,
                                    currentRecipesPage = paged.pageNum,
                                    hasMoreRecipes = paged.hasMore
                                )
                            }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
                "我的动态" -> {
                    _state.update { it.copy(currentPostsPage = 1, hasMorePosts = true) }
                    getMyPostUseCase(page = 1, size = 10).collect { result ->
                        result.onSuccess { paged ->
                            _state.update {
                                it.copy(
                                    myPosts = paged.items,
                                    postsCount = paged.total.toString(),
                                    isLoading = false,
                                    currentPostsPage = paged.pageNum,
                                    hasMorePosts = paged.hasMore
                                )
                            }
                        }.onFailure { e ->
                            _state.update { it.copy(isLoading = false, error = e.message) }
                        }
                    }
                }
                "我的收藏" -> {
                    _state.update { it.copy(currentFavoritesPage = 1, hasMoreFavorites = true) }
                    getFavoritesUseCase(page = 1, size = 10).collect { result ->
                        result.onSuccess { paged ->
                            _state.update {
                                it.copy(
                                    myFavorites = paged.items,
                                    isLoading = false,
                                    currentFavoritesPage = paged.pageNum,
                                    hasMoreFavorites = paged.hasMore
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

    private fun loadMoreRecipes() {
        if (_state.value.isLoadingMore || !_state.value.hasMoreRecipes || _state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            val nextPage = _state.value.currentRecipesPage + 1
            getMyRecipesUseCase(page = nextPage, size = 10).collect { result ->
                result.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            myRecipes = it.myRecipes + paged.items,
                            currentRecipesPage = paged.pageNum,
                            isLoadingMore = false,
                            hasMoreRecipes = paged.hasMore
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingMore = false, error = e.message ?: "加载更多菜谱失败") }
                }
            }
        }
    }

    private fun loadMorePosts() {
        if (_state.value.isLoadingMore || !_state.value.hasMorePosts || _state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            val nextPage = _state.value.currentPostsPage + 1
            getMyPostUseCase(page = nextPage, size = 10).collect { result ->
                result.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            myPosts = it.myPosts + paged.items,
                            currentPostsPage = paged.pageNum,
                            isLoadingMore = false,
                            hasMorePosts = paged.hasMore,
                            postsCount = paged.total.toString()
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingMore = false, error = e.message ?: "加载更多动态失败") }
                }
            }
        }
    }

    private fun loadMoreFavorites() {
        if (_state.value.isLoadingMore || !_state.value.hasMoreFavorites || _state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            val nextPage = _state.value.currentFavoritesPage + 1
            getFavoritesUseCase(page = nextPage, size = 10).collect { result ->
                result.onSuccess { paged ->
                    _state.update {
                        it.copy(
                            myFavorites = it.myFavorites + paged.items,
                            currentFavoritesPage = paged.pageNum,
                            isLoadingMore = false,
                            hasMoreFavorites = paged.hasMore
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingMore = false, error = e.message ?: "加载更多收藏失败") }
                }
            }
        }
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getUserProfileUseCase().collect { result ->
                result.onSuccess { profile ->
                    val isAdmin = checkIsAdminUseCase(profile.role)
                    _state.update {
                        it.copy(
                            profile = profile,
                            followingCount = profile.followingCount.toString(),
                            followersCount = profile.followerCount.toString(),
                            isAdmin = isAdmin,
                            isLoading = false
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, isAdmin = false, error = e.message) }
                }
            }
        }
        viewModelScope.launch {
            getUnreadNotificationCountUseCase().onSuccess { count ->
                _state.update { it.copy(unreadNotificationCount = count) }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            loginOutUseCase()
            _state.update { it.copy(showLogoutDialog = false, isAdmin = false, isLoggedOut = true) }
        }
    }
}
