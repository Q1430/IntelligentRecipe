package com.prictice.intelligentrecipe.di

import android.content.Context
import androidx.room.Room
import com.prictice.intelligentrecipe.data.local.AppDatabase
import com.prictice.intelligentrecipe.data.local.dao.IngredientDao
import com.prictice.intelligentrecipe.data.local.dao.RecipeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "intelligent_recipe.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Singleton
    @Provides
    fun provideRecipeDao(database: AppDatabase): RecipeDao = database.recipeDao()

    @Singleton
    @Provides
    fun provideIngredientDao(database: AppDatabase): IngredientDao = database.ingredientDao()
}
