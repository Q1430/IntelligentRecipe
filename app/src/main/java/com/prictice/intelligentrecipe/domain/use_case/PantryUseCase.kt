package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.Recipe
import com.prictice.intelligentrecipe.domain.model.UserPantry
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMyPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    operator fun invoke(): Flow<Result<List<UserPantry>>> {
        return repository.getMyPantry()
    }
}

class AddToPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(ingredientId:Long, quantity:String, expiration:String): Result<Unit> {
        return repository.addToPantry(
            ingredientId = ingredientId,
            quantity = quantity,
            expiration = expiration
        )
    }
}

class RemoveFromPantryUseCase @Inject constructor(private val repository: UserPantryRepository) {
    suspend operator fun invoke(ingredientId: Long): Result<Unit> {
        return repository.removeFromPantry(ingredientId)
    }
}

//
class GetSmartRecommendationsUseCase @Inject constructor(private val repository: UserPantryRepository) {
    operator fun invoke(): Flow<Result<List<Recipe>>> {
        return repository.getSmartRecommendations()
    }
}