package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Ingredient
import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserPantry
import kotlinx.coroutines.flow.Flow

interface UserPantryRepository {

    //获取当前用户冰箱里所有食材
    fun getMyPantry():Flow<Result<List<UserPantry>>>

    //添加食材到冰箱
    suspend fun addToPantry(ingredientId:Long, quantity:String, expiration:String):Result<Unit>

    //从冰箱益处食材
    suspend fun removeFromPantry(ingredientId: Long):Result<Unit>

//    //根据食材匹配食谱
//    fun getSmartRecommendations():Flow<Result<List<Recipe>>>
}