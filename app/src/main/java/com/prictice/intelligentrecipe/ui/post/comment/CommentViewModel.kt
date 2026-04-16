package com.prictice.intelligentrecipe.ui.post.comment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.use_case.AddCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetCommentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val addCommentUseCase: AddCommentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CommentState())
    val state: StateFlow<CommentState> = _state.asStateFlow()

    init {
        val postId = savedStateHandle.get<String>("postId")?.toLongOrNull() ?: 0L
        _state.update { it.copy(postId = postId) }
        loadComments(postId)
    }

    fun onEvent(event: CommentEvent) {
        when (event) {
            is CommentEvent.InputChanged -> {
                _state.update { it.copy(inputText = event.text) }
            }
            is CommentEvent.Submit -> {
                submitComment()
            }
            is CommentEvent.Refresh -> {
                loadComments(_state.value.postId)
            }
        }
    }

    private fun loadComments(postId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getCommentsUseCase(
                targetId = postId,
                type = CommentTarget.PostTarget(postId)
            ).collect { result ->
                result.onSuccess { comments ->
                    _state.update { it.copy(comments = comments, isLoading = false) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    private fun submitComment() {
        val postId = _state.value.postId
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
                // 发送成功后清空输入框，并重新加载评论列表
                _state.update { it.copy(inputText = "", isSubmitting = false) }
                loadComments(postId)
            }.onFailure { e ->
                _state.update { it.copy(isSubmitting = false, error = e.message) }
            }
        }
    }
}
