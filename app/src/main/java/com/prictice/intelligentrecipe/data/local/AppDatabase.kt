package com.prictice.intelligentrecipe.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.prictice.intelligentrecipe.data.local.dao.IngredientDao
import com.prictice.intelligentrecipe.data.local.dao.RecipeDao
import com.prictice.intelligentrecipe.data.local.entity.IngredientEntity
import com.prictice.intelligentrecipe.data.local.entity.RecipeEntity

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun ingredientDao(): IngredientDao
}
