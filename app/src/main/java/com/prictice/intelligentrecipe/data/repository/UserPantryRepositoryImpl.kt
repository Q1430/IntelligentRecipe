package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserPantry
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserPantryRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) :UserPantryRepository {
    override fun getMyPantry(): Flow<Result<List<UserPantry>>>  = flow{
        try {
            val dtos = apiService.getMyPantry()
            val items = dtos.map { dto ->
                dto.toDomain()
            }
            emit(Result.success(items))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }
    override suspend fun addToPantry(ingredientId:Long, quantity:String, expiration:String): Result<Unit> {
        return try {
            val expirationParam = expiration.ifBlank { null }
            apiService.insertPantry(
                ingredientId = ingredientId,
                quantity = quantity,
                expiration = expirationParam
            )
            Result.success(Unit)
        }catch (e:Exception){
            Result.failure(e)
        }
    }

    override suspend fun removeFromPantry(ingredientId: Long): Result<Unit> {
        return try {
            apiService.removeFromPantry(ingredientId)
            Result.success(Unit)
        }catch (e:Exception){
            Result.failure(e)
        }
    }

//    override fun getSmartRecommendations(): Flow<Result<List<Recipe>>>  = flow{
//        try {
//            // 调用后端的智能匹配算法接口，返回的是普通的 RecipeDto 列表
//            val dtos = apiService.recommendByPantry()
//            // 复用之前写好的 toDomain() 扩展函数
//            val recipes = dtos.map { it.toDomain() }
//            emit(Result.success(recipes))
//        } catch (e: Exception) {
//            emit(Result.failure(e))
//        }
//    }
}