package com.prictice.intelligentrecipe.ui.social.follow

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetFollowersUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetFollowingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFollowersUseCase: GetFollowersUseCase,
    private val getFollowingUseCase: GetFollowingUseCase
) : ViewModel() {

    private val userId: Long = savedStateHandle.get<String>("userId")?.toLongOrNull() ?: 0L
    private val initialTab: FollowTab = when (savedStateHandle.get<String>("tab")) {
        FollowTab.FOLLOWING.key -> FollowTab.FOLLOWING
        else -> FollowTab.FOLLOWERS
    }

    private val _state = MutableStateFlow(
        FollowListState(userId = userId, selectedTab = initialTab)
    )
    val state: StateFlow<FollowListState> = _state.asStateFlow()

    init {
        loadPage(initialTab, page = 1)
    }

    fun onEvent(event: FollowListEvent) {
        when (event) {
            is FollowListEvent.SelectTab -> {
                if (_state.value.selectedTab != event.tab) {
                    _state.update { it.copy(selectedTab = event.tab) }
                    val isEmpty = when (event.tab) {
                        FollowTab.FOLLOWERS -> _state.value.followers.isEmpty()
                        FollowTab.FOLLOWING -> _state.value.following.isEmpty()
                    }
                    if (isEmpty) loadPage(event.tab, page = 1)
                }
            }
            is FollowListEvent.Refresh -> loadPage(_state.value.selectedTab, page = 1)
            is FollowListEvent.LoadMore -> loadMore()
            is FollowListEvent.DismissError -> _state.update { it.copy(error = null) }
        }
    }

    private fun loadPage(tab: FollowTab, page: Int) {
        if (userId <= 0L) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = page == 1, isLoadingMore = page > 1, error = null) }
            val result = when (tab) {
                FollowTab.FOLLOWERS -> getFollowersUseCase(userId, page = page, size = 20)
                FollowTab.FOLLOWING -> getFollowingUseCase(userId, page = page, size = 20)
            }
            result.onSuccess { paged ->
                _state.update { cur ->
                    when (tab) {
                        FollowTab.FOLLOWERS -> cur.copy(
                            followers = if (page == 1) paged.items else (cur.followers + paged.items).distinctBy { it.id },
                            followersPage = paged.pageNum,
                            hasMoreFollowers = paged.hasMore,
                            isLoading = false,
                            isLoadingMore = false
                        )
                        FollowTab.FOLLOWING -> cur.copy(
                            following = if (page == 1) paged.items else (cur.following + paged.items).distinctBy { it.id },
                            followingPage = paged.pageNum,
                            hasMoreFollowing = paged.hasMore,
                            isLoading = false,
                            isLoadingMore = false
                        )
                    }
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(isLoading = false, isLoadingMore = false, error = e.message ?: "加载失败")
                }
            }
        }
    }

    private fun loadMore() {
        val cur = _state.value
        if (cur.isLoading || cur.isLoadingMore) return
        when (cur.selectedTab) {
            FollowTab.FOLLOWERS -> if (cur.hasMoreFollowers) loadPage(FollowTab.FOLLOWERS, cur.followersPage + 1)
            FollowTab.FOLLOWING -> if (cur.hasMoreFollowing) loadPage(FollowTab.FOLLOWING, cur.followingPage + 1)
        }
    }
}
