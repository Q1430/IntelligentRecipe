package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.mapper.toDomain
import com.prictice.intelligentrecipe.data.remote.api.ApiService
import com.prictice.intelligentrecipe.data.remote.dto.AddCommentRequest
import com.prictice.intelligentrecipe.data.remote.remoteType
import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import com.prictice.intelligentrecipe.domain.repository.CommentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) :CommentRepository{
    override suspend fun getComments(
        type: CommentTarget,
        id: Long,
        page: Int,
        size: Int
    ): Flow<Result<List<Comment>>> = flow {
        try {
            //将密封类拆解为后端需要的String
            val remoteTypeString = when(type){
                is CommentTarget.RecipeTarget -> "RECIPE"
                is CommentTarget.PostTarget -> "POST"
            }

            //调用api获取dto并转为Domain实体列表
            val response = apiService.getComments(
                type = remoteTypeString,
                id = id,
                page = page,
                size = size
            )

            val domainComments = response.items.map {
                it.toDomain()
            }
            emit(Result.success(domainComments))
        }catch (e:Exception){
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

//    override suspend fun getCommentByUserId(userId: Long): Result<Flow<List<Comment>>> {
//        try {
//            val
//        }
//    }

    override suspend fun createComment(
        type: CommentTarget,
        id: Long,
        content: String
    ): Result<Unit> {
    return  try{
            val remoteTypeString = when(type){
                is CommentTarget.RecipeTarget -> "RECIPE"
                is CommentTarget.PostTarget -> "POST"
            }

            //调用api获取dto并转为Domain实体列表
            val response = apiService.createComment(
                type = remoteTypeString,
                id = id,
                request = AddCommentRequest(
                    content = content,
                    postId = if (type is CommentTarget.PostTarget) type.postId else null,
                    // 如果是 RecipeTarget，取其 recipeId，否则设为 null
                    recipeId = if (type is CommentTarget.RecipeTarget) type.recipeId else null
                ),
            )
            Result.success(Unit)
        }catch (e:Exception){
            Result.failure(e)
        }
    }
}