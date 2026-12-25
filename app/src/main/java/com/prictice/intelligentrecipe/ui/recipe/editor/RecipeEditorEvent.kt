package com.prictice.intelligentrecipe.ui.recipe.editor

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.Ingredient

sealed class RecipeEditorEvent {
    data class TitleChanged(val value: String) : RecipeEditorEvent()
    data class DescriptionChanged(val value: String) : RecipeEditorEvent()
    data class CoverSelected(val uri: Uri) : RecipeEditorEvent()
    data class DifficultyChanged(val value: String) : RecipeEditorEvent()
    data class CookingTimeChanged(val value: String) : RecipeEditorEvent()
    data class ServingsChanged(val value: String) : RecipeEditorEvent()
    data class CategoryChanged(val value: String) : RecipeEditorEvent()
    data class AreaChanged(val value: String) : RecipeEditorEvent()
    // 食材
    object OpenIngredientPicker : RecipeEditorEvent()
    object DismissIngredientPicker : RecipeEditorEvent()
    data class SearchIngredient(val keyword: String) : RecipeEditorEvent()
    data class AddIngredient(val ingredient: Ingredient, val amount: String, val note: String) : RecipeEditorEvent()
    data class RemoveIngredient(val index: Int) : RecipeEditorEvent()
    // 步骤
    object AddStep : RecipeEditorEvent()
    data class RemoveStep(val index: Int) : RecipeEditorEvent()
    data class StepContentChanged(val index: Int, val content: String) : RecipeEditorEvent()
    data class StepImageSelected(val index: Int, val uri: Uri) : RecipeEditorEvent()
    // 提交
    data class Submit(val status: String) : RecipeEditorEvent()
    object DismissError : RecipeEditorEvent()
}
