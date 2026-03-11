package com.prictice.intelligentrecipe.domain.repository

import kotlinx.coroutines.flow.Flow
import okhttp3.Request

interface AuthRepository {

    suspend fun login(username:String,password:String):Result<Unit>

    suspend fun register(username: String,email:String,password: String):Result<Unit>

    suspend fun logout()

    //用于给ui层观察当前登录状态
    fun checkLoginStatus():Flow<Boolean>
}