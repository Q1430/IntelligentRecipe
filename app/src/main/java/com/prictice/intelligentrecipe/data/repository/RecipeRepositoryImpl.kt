package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.dao.RecipeDao
import com.prictice.intelligentrecipe.data.local.entity.RecipeEntity
import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.api.RecipeApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.data.remote.common.safeUnitApiCall
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeIngredientInputDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeStepInputDto
import com.prictice.intelligentrecipe.data.remote.dto.RecipeUpsertRequest
import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.RecipeAdvancedFilter
import com.prictice.intelligentrecipe.domain.model.RecipeUpsertParam
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val recipeApi: RecipeApi,
    private val interactionApi: InteractionApi,
    private val recipeDao: RecipeDao
) : RecipeRepository {

    override fun getRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>> = flow {
        val remote = safeApiCall { recipeApi.getRecipes(page, size) }.map { it.toPagedDomain() }
        if (remote.isSuccess) {
            val paged = remote.getOrThrow()
            if (page == 1 && paged.items.isNotEmpty()) {
                runCatching {
                    recipeDao.upsertAll(paged.items.map { it.toCacheEntity() })
                }
            }
            emit(Result.success(paged))
        } else if (page == 1) {
            val cached = runCatching { recipeDao.getCachedRecipes(size).map { it.toDomainStub() } }
                .getOrDefault(emptyList())
            if (cached.isNotEmpty()) {
                emit(
                    Result.success(
                        PagedData(
                            items = cached,
                            total = cached.size.toLong(),
                            pageNum = 1,
                            pageSize = size,
                            pages = 1
                        )
                    )
                )
            } else {
                emit(remote)
            }
        } else {
            emit(remote)
        }
    }

    private fun Recipe.toCacheEntity(): RecipeEntity = RecipeEntity(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        videoUrl = videoUrl,
        difficulty = difficulty,
        cookingTime = cookingTime,
        category = category,
        sourceOrigin = sourceOrigin,
        sourceId = null,
        authorId = authorId,
        viewCount = viewCount,
        likeCount = likeCount,
        favoriteCount = favoriteCount,
        createdAt = null,
        updatedAt = null
    )

    private fun RecipeEntity.toDomainStub(): Recipe = Recipe(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        difficulty = difficulty,
        cookingTime = cookingTime,
        category = category,
        viewCount = viewCount,
        likeCount = likeCount,
        videoUrl = videoUrl,
        area = "",
        rawInstructions = "",
        instructions = emptyList(),
        ingredients = emptyList(),
        sourceOrigin = sourceOrigin,
        favoriteCount = favoriteCount,
        authorId = authorId
    )

    override fun getMyRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>> = flow {
        emit(safeApiCall { recipeApi.getMyRecipes(page, size) }.map { it.toPagedDomain() })
    }

    override suspend fun createRecipe(param: RecipeUpsertParam): Result<Long> {
        return safeApiCall { recipeApi.createRecipe(param.toRequest()) }.map { it.id }
    }

    override suspend fun updateRecipe(id: Long, param: RecipeUpsertParam): Result<Unit> {
        return safeUnitApiCall { recipeApi.updateRecipe(id, param.toRequest()) }
    }

    override suspend fun deleteRecipe(id: Long): Result<Unit> {
        return safeUnitApiCall { recipeApi.deleteRecipe(id) }
    }

    override fun getRecipeDetailById(id: Long): Flow<Result<Recipe>> = flow {
        emit(safeApiCall { recipeApi.getRecipeDetail(id) }.map { it.toDomain() })
    }

    override fun getAllCategories(): Flow<Result<List<String>>> = flow {
        emit(safeApiCall { recipeApi.getAllCategories() })
    }

    override fun getRecipesByCategories(
        categories: List<String>,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>> = flow {
        emit(
            safeApiCall { recipeApi.getRecipesByCategories(categories, page, size) }
                .map { it.toPagedDomain() }
        )
    }

    override fun searchRecipes(
        keyword: String,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>> = flow {
        emit(
            safeApiCall { recipeApi.searchRecipes(keyword, page, size) }
                .map { it.toPagedDomain() }
        )
    }

    override fun advancedSearch(
        filter: RecipeAdvancedFilter,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>> = flow {
        emit(
            safeApiCall {
                recipeApi.advancedSearch(
                    keyword = filter.keyword?.ifBlank { null },
                    category = filter.category?.ifBlank { null },
                    area = filter.area?.ifBlank { null },
                    difficulty = filter.difficulty?.ifBlank { null },
                    maxCookingTime = filter.maxCookingTime,
                    minCalories = filter.minCalories,
                    maxCalories = filter.maxCalories,
                    sortBy = filter.sortBy,
                    page = page,
                    size = size
                )
            }.map { it.toPagedDomain() }
        )
    }

    override fun getRecipePosts(
        recipeId: Long,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Post>>> = flow {
        emit(
            safeApiCall { recipeApi.getRecipePosts(recipeId, page, size) }
                .map { it.toPagedPosts() }
        )
    }

    override fun getRecipesByIngredients(
        ingredientIds: List<Long>,
        page: Int,
        size: Int
    ): Flow<Result<PagedData<Recipe>>> = flow {
        val idsParam = ingredientIds.joinToString(",")
        emit(
            safeApiCall { recipeApi.getRecipesByIngredients(idsParam, page, size) }
                .map { it.toPagedDomain() }
        )
    }

    override fun getPopularRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>> = flow {
        emit(
            safeApiCall { recipeApi.getPopularRecipes(page, size) }
                .map { it.toPagedDomain() }
        )
    }

    override fun getRandomRecipes(page: Int, size: Int): Flow<Result<PagedData<Recipe>>> = flow {
        emit(
            safeApiCall { recipeApi.getRandomRecipes(page, size) }
                .map { it.toPagedDomain() }
        )
    }

    override suspend fun toggleRecipeLike(recipeId: Long): Result<Boolean> {
        return safeApiCall { interactionApi.toggleRecipeLike(recipeId) }.map { it.isLiked }
    }

    override suspend fun checkRecipeIsLiked(recipeId: Long): Result<Boolean> {
        return safeApiCall { interactionApi.checkRecipeIsLiked(recipeId) }.map { it.isLiked }
    }

    private fun RecipeUpsertParam.toRequest(): RecipeUpsertRequest {
        return RecipeUpsertRequest(
            title = title.trim(),
            description = description?.trim()?.ifBlank { null },
            instructions = instructions?.trim()?.ifBlank { null },
            coverImageUrl = coverImageUrl?.trim()?.ifBlank { null },
            videoUrl = videoUrl?.trim()?.ifBlank { null },
            difficulty = difficulty,
            cookingTime = cookingTime,
            servings = servings,
            category = category?.trim()?.ifBlank { null },
            area = area?.trim()?.ifBlank { null },
            status = status,
            ingredients = ingredients.map {
                RecipeIngredientInputDto(
                    ingredientId = it.ingredientId,
                    amount = it.amount.trim().ifBlank { null },
                    note = it.note.trim().ifBlank { null }
                )
            },
            steps = steps.mapIndexed { idx, step ->
                RecipeStepInputDto(
                    stepOrder = idx + 1,
                    content = step.content.trim(),
                    imageUrl = step.imageUrl?.trim()?.ifBlank { null }
                )
            }
        )
    }

    private fun PageResponse<RecipeDto>.toPagedDomain(): PagedData<Recipe> {
        return PagedData(
            items = items.map { it.toDomain() },
            total = total,
            pageNum = pageNum,
            pageSize = pageSize,
            pages = pages
        )
    }

    private fun PageResponse<PostDto>.toPagedPosts(): PagedData<Post> {
        return PagedData(
            items = items.map { it.toDomain() },
            total = total,
            pageNum = pageNum,
            pageSize = pageSize,
            pages = pages
        )
    }
}
