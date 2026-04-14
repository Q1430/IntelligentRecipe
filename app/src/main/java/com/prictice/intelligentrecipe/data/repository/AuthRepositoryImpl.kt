package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.LoginRequest
import com.prictice.intelligentrecipe.data.remote.dto.RegisterRequest
import com.prictice.intelligentrecipe.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl@Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
):AuthRepository{
    override suspend fun login(username: String, password: String): Result<Unit> {
        return try{
            val response = apiService.login(LoginRequest(username,password))
            // 后端有时在业务错误时仍返回200，token为null，需要显式处理
            val token = response.token
                ?: throw Exception(response.message ?: "登录失败，服务器未返回Token")
            tokenManager.saveToken(token)
            Result.success(Unit)
        }catch (e:Exception){
            Result.failure(e)
        }
    }

//    override suspend fun register(username: String, email: String, password: String): Result<Unit> {
//        return try {
//            apiService.register(RegisterRequest(username,email,password))
//            // 后端注册接口不直接返回 Token，这里只需 return success。
//            // 用户注册完需要重新跳回登录页。如果后端直接返回了 Token，这里可以像 Login 一样 saveToken
//            Result.success(Unit)
//        }catch (e:Exception){
//            Result.failure(e)
//        }
//    }
    //注册成功后保存Token
    override suspend fun register(username: String, email: String, password: String): Result<Unit> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            val token = response.token
                ?: throw Exception(response.message ?: "注册失败，服务器未返回Token")
            tokenManager.saveToken(token)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override fun checkLoginStatus(): Flow<Boolean> {
        //如果token不为空且不全是空格
         return tokenManager.tokenFlow.map { !it.isNullOrBlank() }
    }
}