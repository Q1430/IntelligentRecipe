package com.prictice.intelligentrecipe.ui.post.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.use_case.AddCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeletePostUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetCommentsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetPostByIdUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserByIdUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.SubmitReportUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleCommentLikeUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFollowUseCase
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
    savedStateHandle: SavedStateHandle,
    private val getPostByIdUseCase: GetPostByIdUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val addCommentUseCase: AddCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val toggleCommentLikeUseCase: ToggleCommentLikeUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val toggleFollowUseCase: ToggleFollowUseCase,
    private val submitReportUseCase: SubmitReportUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PostDetailState())
    val state: StateFlow<PostDetailState> = _state.asStateFlow()

    private val postId: Long = savedStateHandle.get<String>("postId")?.toLongOrNull() ?: 0L

    init {
        loadCurrentUser()
        refresh()
    }

    fun refresh() {
        if (postId > 0L) {
            loadPost(postId)
            loadComments(postId)
        }
    }

    fun onEvent(event: PostDetailEvent) {
        when (event) {
            is PostDetailEvent.ToggleLike -> toggleLike()
            is PostDetailEvent.ToggleFollowAuthor -> toggleFollowAuthor()
            is PostDetailEvent.InputChanged -> _state.update { it.copy(inputText = event.text) }
            is PostDetailEvent.StartReply -> _state.update { it.copy(replyingToComment = event.comment) }
            is PostDetailEvent.CancelReply -> _state.update { it.copy(replyingToComment = null) }
            is PostDetailEvent.SubmitComment -> submitComment()
            is PostDetailEvent.ToggleCommentLike -> toggleCommentLike(event.commentId)
            is PostDetailEvent.DeleteComment -> deleteComment(event.commentId)
            is PostDetailEvent.CommentSortSelected -> _state.update {
                it.copy(
                    selectedCommentSort = event.sort,
                    comments = it.comments.applyCommentSort(event.sort)
                )
            }
            is PostDetailEvent.RequestDeletePost -> _state.update { it.copy(showDeletePostDialog = true) }
            is PostDetailEvent.DismissDeletePostDialog -> _state.update { it.copy(showDeletePostDialog = false) }
            is PostDetailEvent.ConfirmDeletePost -> deletePost()
            is PostDetailEvent.OpenReport -> _state.update { it.copy(reportTarget = event.target) }
            is PostDetailEvent.DismissReport -> _state.update { it.copy(reportTarget = null) }
            is PostDetailEvent.SubmitReport -> submitReport(event.reason, event.description)
            is PostDetailEvent.DismissMessage -> _state.update { it.copy(message = null, error = null) }
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getUserProfileUseCase().collect { res ->
                res.onSuccess { profile ->
                    _state.update { it.copy(currentUserId = profile.id) }
                }
            }
        }
    }

    private fun loadPost(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getPostByIdUseCase(id).collect { result ->
                result.onSuccess { post ->
                    _state.update { it.copy(post = post, isLoading = false) }
                    post.authorId?.let { loadAuthorFollowState(it) }
                }.onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    private fun loadAuthorFollowState(authorId: Long) {
        viewModelScope.launch {
            getUserByIdUseCase(authorId).collect { res ->
                res.onSuccess { profile ->
                    _state.update { it.copy(isFollowingAuthor = profile.isFollowing) }
                }
            }
        }
    }

    private fun loadComments(id: Long) {
        viewModelScope.launch {
            getCommentsUseCase(
                targetId = id,
                type = CommentTarget.PostTarget(id),
                page = 1,
                size = 50
            ).collect { result ->
                result.onSuccess { comments ->
                    _state.update {
                        it.copy(comments = comments.applyCommentSort(it.selectedCommentSort))
                    }
                }
            }
        }
    }

    private fun List<Comment>.applyCommentSort(sort: String) =
        if (sort == "倒序") sortedByDescending { it.createdAt } else sortedBy { it.createdAt }

    private fun toggleLike() {
        val post = _state.value.post ?: return
        val isAdding = !post.isLiked
        _state.update { state ->
            state.copy(
                post = state.post?.copy(
                    isLiked = isAdding,
                    likeCount = (if (isAdding) (state.post.likeCount + 1) else (state.post.likeCount - 1)).coerceAtLeast(0)
                )
            )
        }
        viewModelScope.launch {
            toggleLikeUseCase(post.id).collect { result ->
                result.onFailure { e ->
                    _state.update { state ->
                        state.copy(
                            post = state.post?.copy(
                                isLiked = !isAdding,
                                likeCount = (if (isAdding) (state.post.likeCount - 1) else (state.post.likeCount + 1)).coerceAtLeast(0)
                            ),
                            error = e.message ?: "点赞失败"
                        )
                    }
                }
            }
        }
    }

    private fun toggleFollowAuthor() {
        val authorId = _state.value.post?.authorId ?: return
        val prev = _state.value.isFollowingAuthor
        _state.update { it.copy(isFollowingAuthor = !prev) }
        viewModelScope.launch {
            toggleFollowUseCase(authorId).onSuccess { nowFollowing ->
                _state.update {
                    it.copy(
                        isFollowingAuthor = nowFollowing,
                        message = if (nowFollowing) "已关注作者" else "已取消关注"
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isFollowingAuthor = prev, error = e.message ?: "关注操作失败") }
            }
        }
    }

    private fun submitComment() {
        val id = _state.value.post?.id ?: return
        val content = _state.value.inputText.trim()
        if (content.isEmpty()) return
        val parentId = _state.value.replyingToComment?.id

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            val result = addCommentUseCase(
                targetId = id,
                type = CommentTarget.PostTarget(id),
                content = content,
                parentId = parentId
            )
            result.onSuccess {
                _state.update {
                    it.copy(
                        inputText = "",
                        replyingToComment = null,
                        isSubmitting = false,
                        message = if (parentId != null) "回复成功" else "评论发布成功"
                    )
                }
                loadComments(id)
            }.onFailure { e ->
                _state.update { it.copy(isSubmitting = false, error = e.message ?: "发布失败") }
            }
        }
    }

    private fun toggleCommentLike(commentId: Long) {
        val backup = _state.value.comments
        _state.update { it.copy(comments = it.comments.toggleLikeRecursive(commentId)) }
        viewModelScope.launch {
            toggleCommentLikeUseCase(commentId).onFailure { e ->
                _state.update { it.copy(comments = backup, error = e.message ?: "点赞评论失败") }
            }
        }
    }

    private fun List<Comment>.toggleLikeRecursive(targetId: Long): List<Comment> = map { c ->
        val updatedReplies = c.replies.toggleLikeRecursive(targetId)
        if (c.id == targetId) {
            val next = !c.isLiked
            c.copy(
                isLiked = next,
                likeCount = (if (next) c.likeCount + 1 else c.likeCount - 1).coerceAtLeast(0),
                replies = updatedReplies
            )
        } else {
            c.copy(replies = updatedReplies)
        }
    }

    private fun deleteComment(commentId: Long) {
        val id = _state.value.post?.id ?: return
        viewModelScope.launch {
            deleteCommentUseCase(commentId).onSuccess {
                _state.update { it.copy(message = "评论已删除") }
                loadComments(id)
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除评论失败") }
            }
        }
    }

    private fun deletePost() {
        val id = _state.value.post?.id ?: return
        _state.update { it.copy(showDeletePostDialog = false) }
        viewModelScope.launch {
            deletePostUseCase(id).onSuccess {
                _state.update { it.copy(isPostDeleted = true, message = "动态已删除") }
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除动态失败") }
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
                description = description
            ).onSuccess {
                _state.update {
                    it.copy(
                        isReporting = false,
                        reportTarget = null,
                        message = "举报已提交，我们会尽快核实处理"
                    )
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(isReporting = false, error = e.message ?: "举报提交失败")
                }
            }
        }
    }
}
