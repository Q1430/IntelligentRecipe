package com.prictice.intelligentrecipe.domain.repository

import kotlinx.coroutines.flow.Flow
import java.util.Date

interface UserRepository {

    fun getNicknameByUsername(username:String):Flow<Result<String>>

    fun getCreateTimeByUsername(username:String):Flow<Result<Date>>


}