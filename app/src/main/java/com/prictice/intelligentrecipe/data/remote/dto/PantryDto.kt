package com.prictice.intelligentrecipe.data.remote.dto

data class PantryDto(
    val id: Long,
    val quantity: String?,
    val unit: String? = null,
    val storageLocation: String? = null,
    val expireDate: String? = null,
    val daysToExpire: Int? = null,
    val expiryStatus: String? = null,
    val ingredientId: Long,
    val ingredientName: String? = null,
    val ingredientImage: String? = null,
    val ingredientCategory: String? = null
)

data class PantryUpsertRequest(
    val ingredientId: Long,
    val quantity: String,
    val unit: String? = null,
    val storageLocation: String? = "FRIDGE",
    val expiration: String? = null
)

data class PantryBatchRequest(
    val items: List<PantryUpsertRequest>
)

data class PantryBatchResponse(
    val savedCount: Int = 0
)

data class PantryUpdateRequest(
    val quantity: String? = null,
    val unit: String? = null,
    val storageLocation: String? = null,
    val expiration: String? = null
)

data class PantryConsumeResponse(
    val consumedCount: Int = 0,
    val consumedIngredients: List<String> = emptyList()
)

data class DeletedCountResponse(
    val deletedCount: Int = 0
)
