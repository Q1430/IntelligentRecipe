package com.prictice.intelligentrecipe.ui.detail

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.ui.common.ReportTargetInfo

sealed class RecipeDetailEvent {
    object ToggleFavorite : RecipeDetailEvent()
    object ToggleLike : RecipeDetailEvent()
    object TriggerAiAnalysis : RecipeDetailEvent()
    object ImportMissingToShoppingList : RecipeDetailEvent()
    object ConsumePantryByRecipe : RecipeDetailEvent()
    data class CommentInputChanged(val text: String) : RecipeDetailEvent()
    data class StartReply(val comment: Comment) : RecipeDetailEvent()
    object CancelReply : RecipeDetailEvent()
    object SubmitComment : RecipeDetailEvent()
    data class ToggleCommentLike(val commentId: Long) : RecipeDetailEvent()
    data class DeleteComment(val commentId: Long) : RecipeDetailEvent()
    data class RequestIngredientSubstitute(val ingredientName: String) : RecipeDetailEvent()
    object DismissSubstituteDialog : RecipeDetailEvent()
    data class OpenReport(val target: ReportTargetInfo) : RecipeDetailEvent()
    object DismissReport : RecipeDetailEvent()
    data class SubmitReport(val reason: String, val description: String) : RecipeDetailEvent()
    object DismissMessage : RecipeDetailEvent()
}
