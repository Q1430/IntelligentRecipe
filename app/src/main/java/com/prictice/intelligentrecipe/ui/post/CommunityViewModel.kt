package com.prictice.intelligentrecipe.ui.post

import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.use_case.CreatePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeletePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetMyPantryUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.SearchPostUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val createPostUseCase: CreatePostUseCase,
    private val searchPostUseCase: SearchPostUseCase,
    private val getMyPantryUseCase: GetMyPantryUseCase,
    private val deletePostUseCase: DeletePostUseCase,
):ViewModel() {
    private val _state = MutableStateFlow(CommunityState())
    val state: StateFlow<CommunityState> = _state.asStateFlow()

    init {
        loadPosts()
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
        }
    }

    private fun toggleLike(postId: String) {
        viewModelScope.launch {
            val idLong = postId.toLongOrNull() ?: return@launch
            _state.update { it.copy(isLoading = true) }

            val result = toggleLikeUseCase(idLong)  // ✅ 使用Long类型
            result.onSuccess { isLiked ->
                _state.update { currentState ->
                    val updatedPosts = currentState.posts.map { post ->
                        if (post.id == idLong) {
                            post.copy(isLiked = post.isLiked, likeCount = if (post.isLiked) post.likeCount + 1 else post.likeCount - 1)
                        } else {
                            post
                        }
                    }
                    currentState.copy(posts = updatedPosts, isLoading = false)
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