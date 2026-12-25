package com.prictice.intelligentrecipe.ui.social.userspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetUserByIdUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserPostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserRecipesUseCase
import com.prictice.intelligentrecipe.domain.use_case.SubmitReportUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFollowUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleLikeUseCase
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserSpaceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getUserPostsUseCase: GetUserPostsUseCase,
    private val getUserRecipesUseCase: GetUserRecipesUseCase,
    private val toggleFollowUseCase: ToggleFollowUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val submitReportUseCase: SubmitReportUseCase
) : ViewModel() {

    private val userId: Long = savedStateHandle.get<String>("userId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(UserSpaceState(userId = userId))
    val state: StateFlow<UserSpaceState> = _state.asStateFlow()

    init {
        if (userId > 0L) {
            loadProfile()
            checkSelf()
            loadTabContent(UserSpaceTab.POSTS, page = 1)
        }
    }

    fun onEvent(event: UserSpaceEvent) {
        when (event) {
            is UserSpaceEvent.SelectTab -> {
                if (_state.value.selectedTab != event.tab) {
                    _state.update { it.copy(selectedTab = event.tab) }
                    val needLoad = when (event.tab) {
                        UserSpaceTab.POSTS -> _state.value.posts.isEmpty()
                        UserSpaceTab.RECIPES -> _state.value.recipes.isEmpty()
                    }
                    if (needLoad) loadTabContent(event.tab, page = 1)
                }
            }
            is UserSpaceEvent.ToggleFollow -> toggleFollow()
            is UserSpaceEvent.TogglePostLike -> togglePostLike(event.postId)
            is UserSpaceEvent.LoadMore -> loadMore()
            is UserSpaceEvent.OpenReportUser -> {
                val p = _state.value.profile ?: return
                _state.update {
                    it.copy(
                        reportTarget = ReportTargetInfo(
                            targetType = "USER",
                            targetId = p.id,
                            displayTitle = "用户「${p.nickname.ifBlank { p.username }}」"
                        )
                    )
                }
            }
            is UserSpaceEvent.DismissReport -> _state.update { it.copy(reportTarget = null) }
            is UserSpaceEvent.SubmitReport -> submitReport(event.reason, event.description)
            is UserSpaceEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun checkSelf() {
        viewModelScope.launch {
            getUserProfileUseCase().collect { res ->
                res.onSuccess { me ->
                    _state.update { it.copy(isSelf = me.id == userId) }
                }
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingProfile = true) }
            getUserByIdUseCase(userId).collect { res ->
                res.onSuccess { profile ->
                    _state.update { it.copy(profile = profile, isLoadingProfile = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoadingProfile = false, error = e.message ?: "加载用户信息失败") }
                }
            }
        }
    }

    private fun loadTabContent(tab: UserSpaceTab, page: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingContent = page == 1, isLoadingMore = page > 1) }
            when (tab) {
                UserSpaceTab.POSTS -> {
                    getUserPostsUseCase(userId, page = page, size = 10).onSuccess { paged ->
                        _state.update { cur ->
                            val merged = if (page == 1) paged.items else (cur.posts + paged.items).distinctBy { it.id }
                            cur.copy(
                                posts = merged,
                                likedPostIds = merged.filter { it.isLiked }.map { it.id }.toSet(),
                                postsPage = paged.pageNum,
                                hasMorePosts = paged.hasMore,
                                isLoadingContent = false,
                                isLoadingMore = false
                            )
                        }
                    }.onFailure { e ->
                        _state.update { it.copy(isLoadingContent = false, isLoadingMore = false, error = e.message) }
                    }
                }
                UserSpaceTab.RECIPES -> {
                    getUserRecipesUseCase(userId, page = page, size = 10).onSuccess { paged ->
                        _state.update { cur ->
                            val merged = if (page == 1) paged.items else (cur.recipes + paged.items).distinctBy { it.id }
                            cur.copy(
                                recipes = merged,
                                recipesPage = paged.pageNum,
                                hasMoreRecipes = paged.hasMore,
                                isLoadingContent = false,
                                isLoadingMore = false
                            )
                        }
                    }.onFailure { e ->
                        _state.update { it.copy(isLoadingContent = false, isLoadingMore = false, error = e.message) }
                    }
                }
            }
        }
    }

    private fun loadMore() {
        val cur = _state.value
        if (cur.isLoadingContent || cur.isLoadingMore) return
        when (cur.selectedTab) {
            UserSpaceTab.POSTS -> if (cur.hasMorePosts) loadTabContent(UserSpaceTab.POSTS, cur.postsPage + 1)
            UserSpaceTab.RECIPES -> if (cur.hasMoreRecipes) loadTabContent(UserSpaceTab.RECIPES, cur.recipesPage + 1)
        }
    }

    private fun toggleFollow() {
        val profile = _state.value.profile ?: return
        if (_state.value.isSelf || _state.value.isFollowSubmitting) return
        viewModelScope.launch {
            _state.update { it.copy(isFollowSubmitting = true) }
            toggleFollowUseCase(profile.id).onSuccess { isNowFollowing ->
                val delta = if (isNowFollowing && !profile.isFollowing) 1
                else if (!isNowFollowing && profile.isFollowing) -1
                else 0
                _state.update { cur ->
                    cur.copy(
                        profile = cur.profile?.copy(
                            isFollowing = isNowFollowing,
                            followerCount = (cur.profile.followerCount + delta).coerceAtLeast(0)
                        ),
                        isFollowSubmitting = false,
                        message = if (isNowFollowing) "关注成功" else "已取消关注"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isFollowSubmitting = false, error = e.message ?: "操作失败") }
            }
        }
    }

    private fun togglePostLike(postId: Long) {
        viewModelScope.launch {
            toggleLikeUseCase(postId).collect { res ->
                res.onSuccess { isNowLiked ->
                    _state.update { cur ->
                        val updatedPosts = cur.posts.map { p ->
                            if (p.id == postId) {
                                val delta = if (isNowLiked && !p.isLiked) 1 else if (!isNowLiked && p.isLiked) -1 else 0
                                p.copy(isLiked = isNowLiked, likeCount = (p.likeCount + delta).coerceAtLeast(0))
                            } else p
                        }
                        val updatedIds = if (isNowLiked) cur.likedPostIds + postId else cur.likedPostIds - postId
                        cur.copy(posts = updatedPosts, likedPostIds = updatedIds)
                    }
                }.onFailure { e ->
                    _state.update { it.copy(error = e.message ?: "点赞失败") }
                }
            }
        }
    }

    private fun submitReport(reason: String, description: String) {
        val target = _state.value.reportTarget ?: return
        viewModelScope.launch {
            _state.update { it.copy(isReporting = true) }
            submitReportUseCase(
                targetType = target.targetType,
                targetId = target.targetId,
                reason = reason,
                description = description.takeIf { it.isNotBlank() }
            ).onSuccess {
                _state.update { it.copy(isReporting = false, reportTarget = null, message = "举报已提交，感谢您的反馈") }
            }.onFailure { e ->
                _state.update { it.copy(isReporting = false, error = e.message ?: "举报提交失败") }
            }
        }
    }
}
