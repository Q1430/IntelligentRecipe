package com.prictice.intelligentrecipe.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


private val Context.dataStore:DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenManager@Inject constructor(
    @ApplicationContext private val context:Context
) {
    companion object{
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    //获取token的数据流
    val tokenFlow:Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    //保存token
    suspend fun saveToken(token:String){
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    //清除token
    suspend fun clearToken(){
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }
}