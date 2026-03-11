package com.prictice.intelligentrecipe.di

import com.prictice.intelligentrecipe.data.repository.AuthRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.FavoriteRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.RecipeAiAnalysisRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.RecipeRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.UserPantryRepositoryImpl
import com.prictice.intelligentrecipe.domain.repository.AuthRepository
import com.prictice.intelligentrecipe.domain.repository.RecipeAiAnalysisRepository
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class  RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRecipeRepository(
        recipeRepositoryImpl: RecipeRepositoryImpl
    ):RecipeRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ):AuthRepository

    @Binds
    @Singleton
    abstract fun bindPantryRepository(
        pantryRepositoryImpl: UserPantryRepositoryImpl
    ):UserPantryRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        favoriteRepositoryImpl: FavoriteRepositoryImpl
    ): UserFavoriteRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(
        recipeAiAnalysisRepositoryImpl: RecipeAiAnalysisRepositoryImpl
    ): RecipeAiAnalysisRepository
}