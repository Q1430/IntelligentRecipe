package com.prictice.intelligentrecipe.ui.post.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.use_case.AddCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetCommentsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostByIdUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getPostByIdUseCase: GetPostByIdUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val addCommentUseCase: AddCommentUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PostDetailState())
    val state: StateFlow<PostDetailState> = _state.asStateFlow()

    init {
        val postId = savedStateHandle.get<String>("postId")?.toLongOrNull() ?: 0L
        loadPost(postId)
        loadComments(postId)
    }

    fun onEvent(event: PostDetailEvent) {
        when (event) {
            is PostDetailEvent.ToggleLike -> toggleLike()
            is PostDetailEvent.InputChanged -> _state.update { it.copy(inputText = event.text) }
            is PostDetailEvent.SubmitComment -> submitComment()
            is PostDetailEvent.CommentSortSelected -> _state.update {
                it.copy(
                    selectedCommentSort = event.sort,
                    comments = it.comments.applyCommentSort(event.sort)
                )
            }
        }
    }

    private fun loadPost(postId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getPostByIdUseCase(postId).collect { result ->
                result.onSuccess { post ->
                    _state.update { it.copy(post = post, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    private fun loadComments(postId: Long) {
        viewModelScope.launch {
            getCommentsUseCase(
                targetId = postId,
                type = CommentTarget.PostTarget(postId)
            ).collect { result ->
                result.onSuccess { comments ->
                    _state.update { it.copy(comments = comments.applyCommentSort(it.selectedCommentSort)) }
                }
            }
        }
    }

    private fun List<com.prictice.intelligentrecipe.domain.model.Comment>.applyCommentSort(sort: String) =
        if (sort == "倒序") sortedByDescending { it.createdAt } else sortedBy { it.createdAt }

    private fun toggleLike() {
        val post = _state.value.post ?: return
        val isAdding = !post.isLiked

        // 乐观更新
        _state.update { state ->
            state.copy(
                post = state.post?.copy(
                    isLiked = isAdding,
                    likeCount = if (isAdding) (state.post?.likeCount ?: 0) + 1
                               else (state.post?.likeCount ?: 0) - 1
                )
            )
        }

        viewModelScope.launch {
            toggleLikeUseCase(post.id).collect { result ->
                result.onFailure { e ->
                    // 失败回滚
                    _state.update { state ->
                        state.copy(
                            post = state.post?.copy(
                                isLiked = !isAdding,
                                likeCount = if (isAdding) (state.post?.likeCount ?: 0) - 1
                                           else (state.post?.likeCount ?: 0) + 1
                            ),
                            error = e.message ?: "操作失败，请检查网络"
                        )
                    }
                }
            }
        }
    }

    private fun submitComment() {
        val postId = _state.value.post?.id ?: return
        val content = _state.value.inputText.trim()
        if (content.isEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            val result = addCommentUseCase(
                targetId = postId,
                type = CommentTarget.PostTarget(postId),
                content = content
            )
            result.onSuccess {
                _state.update { it.copy(inputText = "", isSubmitting = false) }
                loadComments(postId)
            }.onFailure { e ->
                _state.update { it.copy(isSubmitting = false, error = e.message) }
            }
        }
    }
}
