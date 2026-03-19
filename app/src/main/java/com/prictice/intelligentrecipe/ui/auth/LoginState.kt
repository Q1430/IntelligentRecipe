package com.prictice.intelligentrecipe.ui.auth

data class LoginState(
    val username:String = "",
    val password:String = "",
    val isPasswordVisible:Boolean = false,
    val isLoading:Boolean = false,
    val error:String? = null,
    val isLoginSuccessful:Boolean = false
)