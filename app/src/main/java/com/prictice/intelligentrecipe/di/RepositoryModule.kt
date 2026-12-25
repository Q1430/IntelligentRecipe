package com.prictice.intelligentrecipe.di

import com.prictice.intelligentrecipe.data.repository.AuthRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.CommentRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.FileRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.IngredientRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.PostRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.RecipeAiAnalysisRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.RecipeRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.SmartKitchenRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.UserFavoriteRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.UserPantryRepositoryImpl
import com.prictice.intelligentrecipe.data.repository.UserProfileRepositoryImpl
import com.prictice.intelligentrecipe.domain.repository.AuthRepository
import com.prictice.intelligentrecipe.domain.repository.CommentRepository
import com.prictice.intelligentrecipe.domain.repository.FileRepository
import com.prictice.intelligentrecipe.domain.repository.IngredientRepository
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import com.prictice.intelligentrecipe.domain.repository.RecipeAiAnalysisRepository
import com.prictice.intelligentrecipe.domain.repository.RecipeRepository
import com.prictice.intelligentrecipe.domain.repository.SmartKitchenRepository
import com.prictice.intelligentrecipe.domain.repository.UserFavoriteRepository
import com.prictice.intelligentrecipe.domain.repository.UserPantryRepository
import com.prictice.intelligentrecipe.domain.repository.UserProfileRepository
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
    abstract fun bindUserFavoriteRepository(
        userFavoriteRepositoryImpl: UserFavoriteRepositoryImpl
    ): UserFavoriteRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(
        recipeAiAnalysisRepositoryImpl: RecipeAiAnalysisRepositoryImpl
    ): RecipeAiAnalysisRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(
        commentRepositoryImpl: CommentRepositoryImpl
    ): CommentRepository

    @Binds
    @Singleton
    abstract fun bindFileRepository(
        fileRepositoryImpl: FileRepositoryImpl
    ): FileRepository

    @Binds
    @Singleton
    abstract fun bindPostRepository(
        postRepositoryImpl: PostRepositoryImpl
    ): PostRepository

    @Binds
    @Singleton
    abstract fun bindIngredientRepository(
        ingredientRepositoryImpl: IngredientRepositoryImpl
    ): IngredientRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        userProfileRepositoryImpl: UserProfileRepositoryImpl
    ): UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindSmartKitchenRepository(
        smartKitchenRepositoryImpl: SmartKitchenRepositoryImpl
    ): SmartKitchenRepository

    @Binds
    @Singleton
    abstract fun bindShoppingListRepository(
        shoppingListRepositoryImpl: com.prictice.intelligentrecipe.data.repository.ShoppingListRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.ShoppingListRepository

    @Binds
    @Singleton
    abstract fun bindAiKitchenRepository(
        aiKitchenRepositoryImpl: com.prictice.intelligentrecipe.data.repository.AiKitchenRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.AiKitchenRepository

    @Binds
    @Singleton
    abstract fun bindHealthProfileRepository(
        healthProfileRepositoryImpl: com.prictice.intelligentrecipe.data.repository.HealthProfileRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.HealthProfileRepository

    @Binds
    @Singleton
    abstract fun bindMealPlanRepository(
        mealPlanRepositoryImpl: com.prictice.intelligentrecipe.data.repository.MealPlanRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.MealPlanRepository

    @Binds
    @Singleton
    abstract fun bindSocialRepository(
        socialRepositoryImpl: com.prictice.intelligentrecipe.data.repository.SocialRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.SocialRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        adminRepositoryImpl: com.prictice.intelligentrecipe.data.repository.AdminRepositoryImpl
    ): com.prictice.intelligentrecipe.domain.repository.AdminRepository
}