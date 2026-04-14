package com.prictice.intelligentrecipe.ui.post

import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.query
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.use_case.CreatePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeletePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val createPostUseCase: CreatePostUseCase,
    private val searchPostUseCase: SearchPostUseCase,
    private val getMyPantryUseCase: GetMyPantryUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase
):ViewModel() {
    private val _state = MutableStateFlow(CommunityState())
    val state: StateFlow<CommunityState> = _state.asStateFlow()

    init {
        setupSearchPipeline()
    }



    fun onEvent(event: CommunityEvent){
        when(event){
            is CommunityEvent.TabSelected ->{
                _state.update { it.copy(selectedTab = event.tab) }
                // 实际开发中，切换 Tab 后通常会重新请求对应分类的数据
                // loadPosts(tab = event.tab)
            }
            is CommunityEvent.RefreshPosts ->{
                loadPosts()
            }
            is CommunityEvent.ToggleLike ->{
                toggleLike(event.postId)
            }
            is CommunityEvent.ToggleSearchMode ->{
                val isSearch = !_state.value.isSearchMode
                _state.update {
                    it.copy(
                        isSearchMode = isSearch,
                        //如果关闭搜索模式，清空搜索词并重新加载默认列表
                        searchQuery = if (isSearch) it.searchQuery else ""
                    )
                }
                if (!isSearch) loadPosts()
            }
            is CommunityEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
        }
    }
    //搜索防抖
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun setupSearchPipeline() {
        _state.map { it.isSearchMode to it.searchQuery }
            .distinctUntilChanged()
            .debounce { (isSearchMode, query) ->
                // 只有搜索模式下有输入内容时才防抖，其余情况立即响应
                if (isSearchMode && query.isNotEmpty()) 300L else 0L
            }
            .flatMapLatest { (isSearchMode,query) ->
                _state.update { it.copy(isLoading = true, error = null) }
                if (isSearchMode && query.isNotEmpty()){
                    searchPostUseCase(query)
                }else{
                    getPostsUseCase(page = 1,size = 10)
                }
            }
            .onEach { result ->
                result.onSuccess { posts ->
                    _state.update { it.copy(isLoading = false, posts = posts) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "网络繁忙") }
                }
            }
            .launchIn(viewModelScope)

    }

    private fun toggleLike(postId: Long) {
        val currentLikes = _state.value.likePostIds.toMutableSet()
        val isAdding = !currentLikes.contains(postId)

        //乐观更新：瞬间修改本地状态
        if (isAdding){
            currentLikes.add(postId)
        }else{
            currentLikes.remove(postId)
        }
        // 同时更新 posts 列表：
        val updatedPosts = state. value.posts.map { post ->
            if (post.id == postId) {
                post.copy(
                    likeCount = if (isAdding) post.likeCount + 1 else post.likeCount - 1,
                    isLiked = isAdding
                )
            } else post
        }

        _state.update { it.copy(likePostIds = currentLikes, posts = updatedPosts) }
        viewModelScope.launch {
            val result = toggleLikeUseCase(postId)

            result.collect{res ->
                res.onFailure { exception ->
                    //失败回滚
                    _state.update { currentState ->
                        val rolledBackLikes = currentState.likePostIds.toMutableSet()
                        if(isAdding){
                            rolledBackLikes.remove(postId)
                        }else{
                            rolledBackLikes.add(postId)
                        }
                        //只回滚当前被点击的这一条 Post
                        val rolledBackPosts = currentState.posts.map { post ->
                            if (post.id == postId) {
                                post.copy(
                                    likeCount = if (isAdding) post.likeCount - 1 else post.likeCount + 1,
                                    isLiked = !isAdding
                                )
                            } else {
                                post
                            }
                        }
                        currentState.copy(
                            likePostIds = rolledBackLikes,
                            error = exception.message?:"收藏失败，请检查网路",
                            posts = rolledBackPosts
                        )
                    }
                }
            }
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            // 默认拉取第一页数据
            getPostsUseCase(page = 1, size = 10).collect { result ->
                result.onSuccess { posts ->
                    _state.update { it.copy(posts = posts, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }
}