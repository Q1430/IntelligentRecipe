package com.prictice.intelligentrecipe.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

data class TokenPair(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAtMs: Long = 0L
) {
    val hasSession: Boolean
        get() = !accessToken.isNullOrBlank() || !refreshToken.isNullOrBlank()
}

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val EXPIRES_AT_KEY = longPreferencesKey("access_token_expires_at")
        // 兼容旧版本单 Token 键，升级时自动清理
        private val LEGACY_TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cachedPair = AtomicReference(TokenPair())
    private val initialized = AtomicBoolean(false)

    init {
        ioScope.launch {
            context.dataStore.data.collect { prefs ->
                cachedPair.set(prefs.toTokenPair())
                initialized.set(true)
            }
        }
    }

    val tokenPairFlow: Flow<TokenPair> = context.dataStore.data.map { it.toTokenPair() }

    val tokenFlow: Flow<String?> = tokenPairFlow.map { it.accessToken }

    val isLoggedInFlow: Flow<Boolean> = tokenPairFlow.map { it.hasSession }

    private fun Preferences.toTokenPair(): TokenPair {
        return TokenPair(
            accessToken = this[ACCESS_TOKEN_KEY],
            refreshToken = this[REFRESH_TOKEN_KEY],
            expiresAtMs = this[EXPIRES_AT_KEY] ?: 0L
        )
    }

    private fun ensureInitialized(): TokenPair {
        if (!initialized.get()) {
            val loaded = runBlocking(Dispatchers.IO) {
                context.dataStore.data.first().toTokenPair()
            }
            cachedPair.set(loaded)
            initialized.set(true)
        }
        return cachedPair.get()
    }

    fun getAccessTokenSync(): String? = ensureInitialized().accessToken

    fun getRefreshTokenSync(): String? = ensureInitialized().refreshToken

    fun hasSessionSync(): Boolean = ensureInitialized().hasSession

    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresInSeconds: Long) {
        val expiresAtMs = System.currentTimeMillis() + expiresInSeconds * 1000L
        val newPair = TokenPair(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtMs = expiresAtMs
        )
        // 先更新内存缓存，确保并发后续请求立刻拿到新 Token
        cachedPair.set(newPair)
        initialized.set(true)
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
            preferences[EXPIRES_AT_KEY] = expiresAtMs
            preferences.remove(LEGACY_TOKEN_KEY)
        }
    }

    fun saveTokensBlocking(accessToken: String, refreshToken: String, expiresInSeconds: Long) {
        runBlocking(Dispatchers.IO) {
            saveTokens(accessToken, refreshToken, expiresInSeconds)
        }
    }

    suspend fun clearToken() {
        cachedPair.set(TokenPair())
        initialized.set(true)
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(EXPIRES_AT_KEY)
            preferences.remove(LEGACY_TOKEN_KEY)
        }
    }

    fun clearTokenBlocking() {
        runBlocking(Dispatchers.IO) {
            clearToken()
        }
    }
}
