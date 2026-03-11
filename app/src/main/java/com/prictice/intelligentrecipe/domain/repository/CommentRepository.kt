package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Comment
import com.prictice.intelligentrecipe.domain.model.CommentTarget
import kotlinx.coroutines.flow.Flow

interface CommentRepository {

    suspend fun getComments(type:CommentTarget,id:Long,page:Int,size:Int):Flow<Result<List<Comment>>>
//   TODO("删评论后端还没写")
//  suspend fun getCommentByUserId(userId:Long):Result<Flow<List<Comment>>>

    suspend fun createComment(type:CommentTarget,id: Long,content:String):Result<Unit>
//    TODO("删评论后端还没写")
//    suspend fun deleteComment(commentId:Long):Result<Unit>

}