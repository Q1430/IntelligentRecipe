package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter
import com.prictice.intelligentrecipe.domain.model.RecipeUpsertParam
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getRecipes(page, size)
    }
}

class GetMyRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getMyRecipes(page, size)
    }
}

class CreateRecipeUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(param: RecipeUpsertParam): Result<Long> {
        return recipeRepository.createRecipe(param)
    }
}

class UpdateRecipeUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(id: Long, param: RecipeUpsertParam): Result<Unit> {
        return recipeRepository.updateRecipe(id, param)
    }
}

class DeleteRecipeUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> {
        return recipeRepository.deleteRecipe(id)
    }
}

class GetRecipesByCategoriesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        categories: List<String>,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getRecipesByCategories(categories, page, size)
    }
}

class GetRandomRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getRandomRecipes(page, size)
    }
}

class GetAllCategoriesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(): Flow<Result<List<String>>> {
        return recipeRepository.getAllCategories()
    }
}

class SearchRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        keyword: String,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.searchRecipes(keyword, page, size)
    }
}

class AdvancedSearchRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        filter: RecipeAdvancedFilter,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.advancedSearch(filter, page, size)
    }
}

class GetRecipePostsUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(recipeId: Long, page: Int = 1, size: Int = 10): Flow<Result<PagedData<Post>>> {
        return recipeRepository.getRecipePosts(recipeId, page, size)
    }
}

class GetRecipesByIngredientsUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        ingredientIds: List<Long>,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getRecipesByIngredients(ingredientIds, page, size)
    }
}

class GetPopularRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Recipe>>> {
        return recipeRepository.getPopularRecipes(page, size)
    }
}

class ToggleRecipeLikeUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(recipeId: Long): Result<Boolean> {
        return recipeRepository.toggleRecipeLike(recipeId)
    }
}
