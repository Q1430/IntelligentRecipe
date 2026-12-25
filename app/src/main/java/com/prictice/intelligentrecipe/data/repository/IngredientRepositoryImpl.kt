package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.dao.IngredientDao
import com.prictice.intelligentrecipe.data.local.entity.toDomain
import com.prictice.intelligentrecipe.data.local.entity.toEntity
import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.IngredientApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.repository.IngredientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class IngredientRepositoryImpl @Inject constructor(
    private val ingredientApi: IngredientApi,
    private val ingredientDao: IngredientDao
) : IngredientRepository {

    companion object {
        // 食材字典本地缓存有效期：24 小时
        const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L
    }

    override suspend fun searchIngredients(keyword: String?): Flow<Result<List<Ingredient>>> = flow {
        val trimmed = keyword?.trim()
        if (trimmed.isNullOrEmpty()) {
            // 空关键词复用带 24h Room 缓存的全量字典
            emit(loadAllWithCache())
            return@flow
        }

        // 先尝试远程模糊搜索，若网络不可用则回退本地 Room 模糊查询
        val remote = safeApiCall { ingredientApi.searchIngredients(keyword = trimmed) }
            .map { dtos -> dtos.map { it.toDomain() } }

        if (remote.isSuccess) {
            emit(remote)
        } else {
            val localMatches = runCatching {
                ingredientDao.searchByKeyword(trimmed).map { it.toDomain() }
            }.getOrDefault(emptyList())
            if (localMatches.isNotEmpty()) {
                emit(Result.success(localMatches))
            } else {
                emit(remote)
            }
        }
    }

    override suspend fun getAllIngredients(): Flow<Result<List<Ingredient>>> = flow {
        emit(loadAllWithCache())
    }

    private suspend fun loadAllWithCache(): Result<List<Ingredient>> {
        val now = System.currentTimeMillis()
        val lastCachedAt = runCatching { ingredientDao.getLastCachedAt() }.getOrNull()
        val cached = if (lastCachedAt != null && (now - lastCachedAt) < CACHE_TTL_MS) {
            runCatching { ingredientDao.getAll().map { it.toDomain() } }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        if (cached.isNotEmpty()) {
            return Result.success(cached)
        }

        val remote = safeApiCall { ingredientApi.getAllIngredients() }
            .map { dtos -> dtos.map { it.toDomain() } }

        return remote.fold(
            onSuccess = { list ->
                runCatching {
                    ingredientDao.clearAll()
                    ingredientDao.insertAll(list.map { it.toEntity(now) })
                }
                Result.success(list)
            },
            onFailure = { error ->
                // 弱网或离线时兜底读取过期缓存
                val stale = runCatching { ingredientDao.getAll().map { it.toDomain() } }
                    .getOrDefault(emptyList())
                if (stale.isNotEmpty()) {
                    Result.success(stale)
                } else {
                    Result.failure(error)
                }
            }
        )
    }
}
