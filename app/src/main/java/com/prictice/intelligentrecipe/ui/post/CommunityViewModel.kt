package com.prictice.intelligentrecipe.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.GetFollowingPostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUnreadNotificationCountUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class CommunityCriteria(
    val tab: String,
    val isSearchMode: Boolean,
    val query: String,
    val sort: String
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val getFollowingPostsUseCase: GetFollowingPostsUseCase,
    private val searchPostUseCase: SearchPostUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CommunityState())
    val state: StateFlow<CommunityState> = _state.asStateFlow()

    private val refreshTrigger = MutableStateFlow(0)

    init {
        setupSearchPipeline()
        refreshUnreadCount()
    }

    fun refreshUnreadCount() {
        viewModelScope.launch {
            getUnreadNotificationCountUseCase().onSuccess { count ->
                _state.update { it.copy(unreadNotificationCount = count) }
            }
        }
    }

    fun onEvent(event: CommunityEvent) {
        when (event) {
            is CommunityEvent.TabSelected -> {
                _state.update {
                    it.copy(
                        selectedTab = event.tab,
                        isSearchMode = false,
                        searchQuery = "",
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is CommunityEvent.RefreshPosts -> {
                _state.update { it.copy(currentPage = 1, hasMoreData = true) }
                refreshTrigger.update { it + 1 }
                refreshUnreadCount()
            }
            is CommunityEvent.ToggleLike -> toggleLike(event.postId)
            is CommunityEvent.ToggleSearchMode -> {
                val isSearch = !_state.value.isSearchMode
                _state.update {
                    it.copy(
                        isSearchMode = isSearch,
                        searchQuery = if (isSearch) it.searchQuery else "",
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
            }
            is CommunityEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query, currentPage = 1, hasMoreData = true) }
            }
            is CommunityEvent.SortSelected -> {
                _state.update { it.copy(selectedSort = event.sort, currentPage = 1, hasMoreData = true) }
            }
            is CommunityEvent.LoadMorePosts -> loadMorePosts()
        }
    }

    private fun String.toApiSortBy() = when (this) {
        "最新" -> "newest"
        "热度" -> "most_liked"
        "最后评论" -> "last_comment"
        else -> "most_viewed"
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun setupSearchPipeline() {
        combine(
            _state.map {
                CommunityCriteria(
                    tab = it.selectedTab,
                    isSearchMode = it.isSearchMode,
                    query = it.searchQuery,
                    sort = it.selectedSort
                )
            }.distinctUntilChanged(),
            refreshTrigger
        ) { criteria, _ -> criteria }
            .debounce { criteria ->
                if (criteria.isSearchMode && criteria.query.isNotEmpty()) 300L else 0L
            }
            .flatMapLatest { criteria ->
                _state.update {
                    it.copy(
                        isLoading = true,
                        error = null,
                        posts = emptyList(),
                        currentPage = 1,
                        hasMoreData = true
                    )
                }
                when {
                    criteria.isSearchMode && criteria.query.isNotEmpty() ->
                        searchPostUseCase(criteria.query, page = 1, size = 10)
                    criteria.tab == "关注" ->
                        getFollowingPostsUseCase(page = 1, size = 10)
                    else ->
                        getPostsUseCase(page = 1, size = 10, sortBy = criteria.sort.toApiSortBy())
                }
            }
            .onEach { result ->
                result.onSuccess { paged ->
                    val likedIds = paged.items.filter { it.isLiked }.map { it.id }.toSet()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            posts = paged.items,
                            likePostIds = likedIds,
                            currentPage = paged.pageNum,
                            hasMoreData = paged.hasMore
                        )
                    }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "网络繁忙") }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadMorePosts() {
        if (_state.value.isLoadingMore || !_state.value.hasMoreData || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            val s = _state.value
            val nextPage = s.currentPage + 1
            val result = when {
                s.isSearchMode && s.searchQuery.isNotEmpty() ->
                    searchPostUseCase(s.searchQuery, page = nextPage, size = 10)
                s.selectedTab == "关注" ->
                    getFollowingPostsUseCase(page = nextPage, size = 10)
                else ->
                    getPostsUseCase(page = nextPage, size = 10, sortBy = s.selectedSort.toApiSortBy())
            }

            result.collect { res ->
                res.onSuccess { paged ->
                    val mergedPosts = _state.value.posts + paged.items
                    val likedIds = mergedPosts.filter { it.isLiked }.map { it.id }.toSet()
                    _state.update {
                        it.copy(
                            posts = mergedPosts,
                            likePostIds = likedIds,
                            currentPage = paged.pageNum,
                            isLoadingMore = false,
                            hasMoreData = paged.hasMore
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoadingMore = false, error = e.message ?: "加载更多失败")
                    }
                }
            }
        }
    }

    private fun toggleLike(postId: Long) {
        val targetPost = _state.value.posts.find { it.id == postId } ?: return
        val isAdding = !targetPost.isLiked

        val updatedPosts = _state.value.posts.map { post ->
            if (post.id == postId) {
                post.copy(
                    likeCount = (if (isAdding) post.likeCount + 1 else post.likeCount - 1).coerceAtLeast(0),
                    isLiked = isAdding
                )
            } else {
                post
            }
        }
        val updatedLikes = updatedPosts.filter { it.isLiked }.map { it.id }.toSet()
        _state.update { it.copy(likePostIds = updatedLikes, posts = updatedPosts) }

        viewModelScope.launch {
            toggleLikeUseCase(postId).collect { res ->
                res.onFailure { exception ->
                    _state.update { currentState ->
                        val rolledBackPosts = currentState.posts.map { post ->
                            if (post.id == postId) {
                                post.copy(
                                    likeCount = (if (isAdding) post.likeCount - 1 else post.likeCount + 1).coerceAtLeast(0),
                                    isLiked = !isAdding
                                )
                            } else {
                                post
                            }
                        }
                        val rolledBackLikes = rolledBackPosts.filter { it.isLiked }.map { it.id }.toSet()
                        currentState.copy(
                            likePostIds = rolledBackLikes,
                            error = exception.message ?: "点赞失败，请检查网络",
                            posts = rolledBackPosts
                        )
                    }
                }
            }
        }
    }
}
