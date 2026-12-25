package com.prictice.intelligentrecipe.di

import com.prictice.intelligentrecipe.BuildConfig
import com.prictice.intelligentrecipe.data.remote.api.AiApi
import com.prictice.intelligentrecipe.data.remote.api.AuthApi
import com.prictice.intelligentrecipe.data.remote.api.AuthRefreshApi
import com.prictice.intelligentrecipe.data.remote.api.CommentApi
import com.prictice.intelligentrecipe.data.remote.api.FileApi
import com.prictice.intelligentrecipe.data.remote.api.IngredientApi
import com.prictice.intelligentrecipe.data.remote.api.InteractionApi
import com.prictice.intelligentrecipe.data.remote.api.PantryApi
import com.prictice.intelligentrecipe.data.remote.api.PostApi
import com.prictice.intelligentrecipe.data.remote.api.RecipeApi
import com.prictice.intelligentrecipe.data.remote.api.SmartKitchenApi
import com.prictice.intelligentrecipe.data.remote.api.UserApi
import com.prictice.intelligentrecipe.data.remote.interceptor.AppSignatureInterceptor
import com.prictice.intelligentrecipe.data.remote.interceptor.AuthInterceptor
import com.prictice.intelligentrecipe.data.remote.interceptor.ClockSkewRetryInterceptor
import com.prictice.intelligentrecipe.data.remote.interceptor.ServerClockManager
import com.prictice.intelligentrecipe.data.remote.interceptor.TokenAuthenticator
import com.prictice.intelligentrecipe.data.remote.interceptor.TraceIdInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AiOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AiRetrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModel {

    @Singleton
    @Provides
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Singleton
    @Provides
    fun provideAppSignatureInterceptor(
        serverClockManager: ServerClockManager
    ): AppSignatureInterceptor {
        return AppSignatureInterceptor(
            serverClockManager = serverClockManager,
            enabled = BuildConfig.APP_SIGNATURE_ENABLED,
            appId = BuildConfig.APP_ID,
            secret = BuildConfig.APP_ANDROID_SECRET
        )
    }

    @Singleton
    @Provides
    fun provideClockSkewRetryInterceptor(
        serverClockManager: ServerClockManager
    ): ClockSkewRetryInterceptor {
        return ClockSkewRetryInterceptor(
            serverClockManager = serverClockManager,
            enabled = BuildConfig.APP_SIGNATURE_ENABLED,
            secret = BuildConfig.APP_ANDROID_SECRET
        )
    }

    /**
     * 无鉴权基础客户端：专供 Token 刷新与服务端校时使用，避免 Authenticator 递归；
     * 通过 NetworkInterceptor 自动附加 HMAC-SHA256 签名防重放头（豁免 /api/auth/server-time）
     */
    @Singleton
    @Provides
    @BaseOkHttpClient
    fun provideBaseOkHttpClient(
        traceIdInterceptor: TraceIdInterceptor,
        clockSkewRetryInterceptor: ClockSkewRetryInterceptor,
        appSignatureInterceptor: AppSignatureInterceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(traceIdInterceptor)
            .addInterceptor(clockSkewRetryInterceptor)
            .addInterceptor(loggingInterceptor)
            .addNetworkInterceptor(appSignatureInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    /**
     * 主业务客户端：携带 AccessToken + 并发安全双令牌自动刷新（继承签名防重放拦截器）
     */
    @Singleton
    @Provides
    @MainOkHttpClient
    fun provideMainOkHttpClient(
        @BaseOkHttpClient baseClient: OkHttpClient,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        return baseClient.newBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * AI 专用客户端：延长读写超时适配 Gemini 多模态识图与生成
     */
    @Singleton
    @Provides
    @AiOkHttpClient
    fun provideAiOkHttpClient(
        @MainOkHttpClient mainClient: OkHttpClient
    ): OkHttpClient {
        return mainClient.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    @AuthRetrofit
    fun provideAuthRetrofit(@BaseOkHttpClient client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    @MainRetrofit
    fun provideMainRetrofit(@MainOkHttpClient client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    @AiRetrofit
    fun provideAiRetrofit(@AiOkHttpClient client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    fun provideAuthRefreshApi(@AuthRetrofit retrofit: Retrofit): AuthRefreshApi =
        retrofit.create(AuthRefreshApi::class.java)

    @Singleton
    @Provides
    fun provideAuthApi(@MainRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Singleton
    @Provides
    fun provideUserApi(@MainRetrofit retrofit: Retrofit): UserApi =
        retrofit.create(UserApi::class.java)

    @Singleton
    @Provides
    fun provideRecipeApi(@MainRetrofit retrofit: Retrofit): RecipeApi =
        retrofit.create(RecipeApi::class.java)

    @Singleton
    @Provides
    fun provideIngredientApi(@MainRetrofit retrofit: Retrofit): IngredientApi =
        retrofit.create(IngredientApi::class.java)

    @Singleton
    @Provides
    fun providePantryApi(@MainRetrofit retrofit: Retrofit): PantryApi =
        retrofit.create(PantryApi::class.java)

    @Singleton
    @Provides
    fun provideShoppingListApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.ShoppingListApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.ShoppingListApi::class.java)

    @Singleton
    @Provides
    fun provideSmartKitchenApi(@MainRetrofit retrofit: Retrofit): SmartKitchenApi =
        retrofit.create(SmartKitchenApi::class.java)

    @Singleton
    @Provides
    fun provideAiApi(@AiRetrofit retrofit: Retrofit): AiApi =
        retrofit.create(AiApi::class.java)

    @Singleton
    @Provides
    fun provideHealthProfileApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.HealthProfileApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.HealthProfileApi::class.java)

    @Singleton
    @Provides
    fun provideMealPlanApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.MealPlanApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.MealPlanApi::class.java)

    @Singleton
    @Provides
    fun providePostApi(@MainRetrofit retrofit: Retrofit): PostApi =
        retrofit.create(PostApi::class.java)

    @Singleton
    @Provides
    fun provideCommentApi(@MainRetrofit retrofit: Retrofit): CommentApi =
        retrofit.create(CommentApi::class.java)

    @Singleton
    @Provides
    fun provideInteractionApi(@MainRetrofit retrofit: Retrofit): InteractionApi =
        retrofit.create(InteractionApi::class.java)

    @Singleton
    @Provides
    fun provideNotificationApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.NotificationApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.NotificationApi::class.java)

    @Singleton
    @Provides
    fun provideReportApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.ReportApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.ReportApi::class.java)

    @Singleton
    @Provides
    fun provideFileApi(@MainRetrofit retrofit: Retrofit): FileApi =
        retrofit.create(FileApi::class.java)

    @Singleton
    @Provides
    fun provideAdminApi(@MainRetrofit retrofit: Retrofit): com.prictice.intelligentrecipe.data.remote.api.AdminApi =
        retrofit.create(com.prictice.intelligentrecipe.data.remote.api.AdminApi::class.java)
}
