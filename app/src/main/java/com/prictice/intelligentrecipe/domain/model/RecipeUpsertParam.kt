package com.prictice.intelligentrecipe.domain.model

data class RecipeIngredientParam(
    val ingredientId: Long,
    val amount: String = "",
    val note: String = ""
)

data class RecipeStepParam(
    val stepOrder: Int,
    val content: String,
    val imageUrl: String? = null
)

data class RecipeUpsertParam(
    val title: String,
    val description: String? = null,
    val instructions: String? = null,
    val coverImageUrl: String? = null,
    val videoUrl: String? = null,
    val difficulty: String = "Medium",
    val cookingTime: Int = 30,
    val servings: Int = 2,
    val category: String? = null,
    val area: String? = null,
    val status: String = "PUBLISHED",
    val ingredients: List<RecipeIngredientParam> = emptyList(),
    val steps: List<RecipeStepParam> = emptyList()
)

data class RecipeAdvancedFilter(
    val keyword: String? = null,
    val category: String? = null,
    val area: String? = null,
    val difficulty: String? = null,
    val maxCookingTime: Int? = null,
    val minCalories: Int? = null,
    val maxCalories: Int? = null,
    val sortBy: String = "popular"
) {
    val isActive: Boolean
        get() = !category.isNullOrBlank() ||
            !area.isNullOrBlank() ||
            !difficulty.isNullOrBlank() ||
            maxCookingTime != null ||
            minCalories != null ||
            maxCalories != null ||
            sortBy != "popular"
}
