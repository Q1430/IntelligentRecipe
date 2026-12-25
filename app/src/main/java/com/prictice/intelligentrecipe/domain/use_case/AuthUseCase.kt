package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class LoginUseCase @Inject constructor(private val repository: AuthRepository){
    suspend operator  fun invoke(username:String,password:String):Result<Unit>{
        return repository.login(username, password)
    }
}

class RegisterUseCase @Inject constructor(private val repository: AuthRepository){
    suspend operator fun invoke(username: String,password: String,email:String):Result<Unit> {
        return repository.register(username =  username,password = password,email = email)
    }
}

class LoginOutUseCase @Inject constructor(private val repository: AuthRepository){
    suspend operator fun invoke(){
        repository.logout()
    }
}

class CheckLoginStatusUseCase @Inject constructor(private val repository: AuthRepository){
     operator fun invoke():Flow<Boolean>{
        return repository.checkLoginStatus()
    }
}