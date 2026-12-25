package com.prictice.intelligentrecipe.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.use_case.AddCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.AiAnalysisUseCase
import com.prictice.intelligentrecipe.domain.use_case.ConsumeByRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.DeleteCommentUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetCommentsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipeDetailUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetRecipePostsUseCase
import com.prictice.intelligentrecipe.domain.use_case.GetUserProfileUseCase
import com.prictice.intelligentrecipe.domain.use_case.ImportMissingFromRecipeUseCase
import com.prictice.intelligentrecipe.domain.use_case.SubmitReportUseCase
import com.prictice.intelligentrecipe.domain.use_case.SubstituteIngredientUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleCommentLikeUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleFavoriteUseCase
import com.prictice.intelligentrecipe.domain.use_case.ToggleRecipeLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val getRecipeAiAnalysisUseCase: AiAnalysisUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val toggleRecipeLikeUseCase: ToggleRecipeLikeUseCase,
    private val importMissingFromRecipeUseCase: ImportMissingFromRecipeUseCase,
    private val consumeByRecipeUseCase: ConsumeByRecipeUseCase,
    private val getRecipePostsUseCase: GetRecipePostsUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val addCommentUseCase: AddCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val toggleCommentLikeUseCase: ToggleCommentLikeUseCase,
    private val substituteIngredientUseCase: SubstituteIngredientUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val submitReportUseCase: SubmitReportUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state.asStateFlow()

    private var recipeId: Long? = null

    init {
        loadCurrentUser()
        val id = savedStateHandle.get<String>("recipeId")?.toLongOrNull()
        if (id != null) {
            recipeId = id
            loadRecipeDetail(id)
            loadHomeworkPosts(id)
            loadComments(id)
        }
    }

    fun onEvent(event: RecipeDetailEvent) {
        when (event) {
            is RecipeDetailEvent.ToggleFavorite -> toggleFavorite()
            is RecipeDetailEvent.ToggleLike -> toggleLike()
            is RecipeDetailEvent.TriggerAiAnalysis -> triggerAiAnalysis()
            is RecipeDetailEvent.ImportMissingToShoppingList -> importMissing()
            is RecipeDetailEvent.ConsumePantryByRecipe -> consumePantry()
            is RecipeDetailEvent.CommentInputChanged -> _state.update { it.copy(commentInput = event.text) }
            is RecipeDetailEvent.StartReply -> _state.update { it.copy(replyingToComment = event.comment) }
            is RecipeDetailEvent.CancelReply -> _state.update { it.copy(replyingToComment = null) }
            is RecipeDetailEvent.SubmitComment -> submitComment()
            is RecipeDetailEvent.ToggleCommentLike -> toggleCommentLike(event.commentId)
            is RecipeDetailEvent.DeleteComment -> deleteComment(event.commentId)
            is RecipeDetailEvent.RequestIngredientSubstitute -> requestSubstitute(event.ingredientName)
            is RecipeDetailEvent.DismissSubstituteDialog -> _state.update {
                it.copy(substituteTargetIngredient = null, substituteResult = null, isSubstituting = false)
            }
            is RecipeDetailEvent.OpenReport -> _state.update { it.copy(reportTarget = event.target) }
            is RecipeDetailEvent.DismissReport -> _state.update { it.copy(reportTarget = null) }
            is RecipeDetailEvent.SubmitReport -> submitReport(event.reason, event.description)
            is RecipeDetailEvent.DismissMessage -> _state.update { it.copy(actionMessage = null, error = null) }
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getUserProfileUseCase().collect { res ->
                res.onSuccess { profile -> _state.update { it.copy(currentUserId = profile.id) } }
            }
        }
    }

    private fun loadRecipeDetail(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getRecipeDetailUseCase(id).collect { recipeRes ->
                recipeRes.onSuccess { recipe ->
                    _state.update {
                        it.copy(
                            recipe = recipe,
                            isFavorite = recipe.isFavorited,
                            isLiked = recipe.isLiked,
                            likeCount = recipe.likeCount,
                            isLoading = false
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "加载菜谱详情失败")
                    }
                }
            }
        }
    }

    private fun loadHomeworkPosts(id: Long) {
        viewModelScope.launch {
            getRecipePostsUseCase(id, page = 1, size = 6).collect { res ->
                res.onSuccess { paged ->
                    _state.update { it.copy(homeworkPosts = paged.items) }
                }
            }
        }
    }

    private fun loadComments(id: Long) {
        viewModelScope.launch {
            getCommentsUseCase(targetId = id, type = CommentTarget.RecipeTarget(id), page = 1, size = 30)
                .collect { res ->
                    res.onSuccess { list ->
                        _state.update { it.copy(comments = list) }
                    }
                }
        }
    }

    private fun triggerAiAnalysis() {
        val id = recipeId ?: return
        if (_state.value.isAiLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isAiLoading = true, aiError = null) }
            getRecipeAiAnalysisUseCase(id).collect { res ->
                res.onSuccess { analysis ->
                    _state.update { it.copy(aiAnalysis = analysis, isAiLoading = false, aiError = null) }
                }.onFailure { e ->
                    _state.update {
                        it.copy(isAiLoading = false, aiError = e.message ?: "AI 营养分析暂时不可用，请稍后重试")
                    }
                }
            }
        }
    }

    private fun requestSubstitute(ingredientName: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(substituteTargetIngredient = ingredientName, isSubstituting = true, substituteResult = null)
            }
            substituteIngredientUseCase(
                ingredientName = ingredientName,
                recipeTitle = _state.value.recipe?.title,
                reason = "家里没有"
            ).onSuccess { res ->
                _state.update { it.copy(isSubstituting = false, substituteResult = res) }
            }.onFailure { e ->
                _state.update {
                    it.copy(isSubstituting = false, substituteTargetIngredient = null, error = e.message ?: "获取替代方案失败")
                }
            }
        }
    }

    private fun toggleFavorite() {
        val id = recipeId ?: return
        val current = _state.value.isFavorite
        _state.update { it.copy(isFavorite = !current) }
        viewModelScope.launch {
            toggleFavoriteUseCase(id).collect { res ->
                res.onSuccess { nowFav -> _state.update { it.copy(isFavorite = nowFav) } }
                    .onFailure { e ->
                        _state.update { it.copy(isFavorite = current, error = e.message ?: "收藏失败") }
                    }
            }
        }
    }

    private fun toggleLike() {
        val id = recipeId ?: return
        val prevLiked = _state.value.isLiked
        val prevCount = _state.value.likeCount
        val nextLiked = !prevLiked
        _state.update {
            it.copy(
                isLiked = nextLiked,
                likeCount = (if (nextLiked) prevCount + 1 else prevCount - 1).coerceAtLeast(0)
            )
        }
        viewModelScope.launch {
            toggleRecipeLikeUseCase(id).onSuccess { serverLiked ->
                _state.update { it.copy(isLiked = serverLiked) }
            }.onFailure { e ->
                _state.update {
                    it.copy(isLiked = prevLiked, likeCount = prevCount, error = e.message ?: "点赞失败")
                }
            }
        }
    }

    private fun importMissing() {
        val id = recipeId ?: return
        if (_state.value.isImportingShopping) return
        viewModelScope.launch {
            _state.update { it.copy(isImportingShopping = true) }
            importMissingFromRecipeUseCase(id).onSuccess { res ->
                val msg = if (res.addedCount > 0) "已导入 ${res.addedCount} 项缺失食材到购物清单" else "所需食材已在冰箱或购物清单中"
                _state.update { it.copy(isImportingShopping = false, actionMessage = msg) }
            }.onFailure { e ->
                _state.update { it.copy(isImportingShopping = false, error = e.message ?: "导入购物清单失败") }
            }
        }
    }

    private fun consumePantry() {
        val id = recipeId ?: return
        if (_state.value.isConsumingPantry) return
        viewModelScope.launch {
            _state.update { it.copy(isConsumingPantry = true) }
            consumeByRecipeUseCase(id).onSuccess { res ->
                val msg = if (res.consumedCount > 0) {
                    "烹饪打卡成功！已扣减冰箱库存：${res.consumedIngredients.joinToString("、")}"
                } else {
                    "烹饪打卡完成（冰箱中未匹配到对应库存食材）"
                }
                _state.update { it.copy(isConsumingPantry = false, actionMessage = msg) }
            }.onFailure { e ->
                _state.update { it.copy(isConsumingPantry = false, error = e.message ?: "库存扣减失败") }
            }
        }
    }

    private fun submitComment() {
        val id = recipeId ?: return
        val content = _state.value.commentInput.trim()
        if (content.isEmpty() || _state.value.isSubmittingComment) return
        val parentId = _state.value.replyingToComment?.id

        viewModelScope.launch {
            _state.update { it.copy(isSubmittingComment = true) }
            addCommentUseCase(
                targetId = id,
                type = CommentTarget.RecipeTarget(id),
                content = content,
                parentId = parentId
            ).onSuccess {
                _state.update {
                    it.copy(
                        commentInput = "",
                        replyingToComment = null,
                        isSubmittingComment = false,
                        actionMessage = if (parentId != null) "回复成功" else "评论发布成功"
                    )
                }
                loadComments(id)
            }.onFailure { e ->
                _state.update { it.copy(isSubmittingComment = false, error = e.message ?: "评论发布失败") }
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
        val id = recipeId ?: return
        viewModelScope.launch {
            deleteCommentUseCase(commentId).onSuccess {
                _state.update { it.copy(actionMessage = "评论已删除") }
                loadComments(id)
            }.onFailure { e ->
                _state.update { it.copy(error = e.message ?: "删除评论失败") }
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
                    it.copy(isReporting = false, reportTarget = null, actionMessage = "举报已提交，我们会尽快核实处理")
                }
            }.onFailure { e ->
                _state.update { it.copy(isReporting = false, error = e.message ?: "举报提交失败") }
            }
        }
    }
}
