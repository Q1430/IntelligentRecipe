package com.prictice.intelligentrecipe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.prictice.intelligentrecipe.data.local.entity.IngredientEntity

@Dao
interface IngredientDao {

    @Query("SELECT * FROM ingredients ORDER BY id ASC")
    suspend fun getAll(): List<IngredientEntity>

    @Query("SELECT * FROM ingredients WHERE name LIKE '%' || :keyword || '%' OR category LIKE '%' || :keyword || '%' ORDER BY id ASC")
    suspend fun searchByKeyword(keyword: String): List<IngredientEntity>

    @Query("SELECT MAX(cachedAtMs) FROM ingredients")
    suspend fun getLastCachedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<IngredientEntity>)

    @Query("DELETE FROM ingredients")
    suspend fun clearAll()
}
