package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(page:Int = 1,size:Int = 10): Flow<Result<List<Recipe>>> {
        return recipeRepository.getRecipes(page,size)
    }
}
class GetRecipesByCategoriesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        categories: List<String>,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<List<Recipe>>> {
        return recipeRepository.getRecipesByCategories(categories, page, size)
    }
}
class GetRandomRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<List<Recipe>>> {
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
    ): Flow<Result<List<Recipe>>> {
        return recipeRepository.searchRecipes(keyword, page, size)
    }
}

class GetPopularRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    operator fun invoke(
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<List<Recipe>>> {
        return recipeRepository.getPopularRecipes(page, size)
    }
}