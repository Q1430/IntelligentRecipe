package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.domain.model.Post
import kotlinx.coroutines.flow.Flow


interface PostRepository {

    suspend fun createPost(content:String, imageUrls:List<String>):Result<Unit>

    suspend fun getPosts(page:Int = 1, size:Int = 10):Flow<Result<List<Post>>>

    //帖子收藏还没写
//
//    suspend fun toggleLikePost(postId: Long):Result<Unit>
//
//    fun checkPostIsLiked(postId: Long):Flow<Result<Boolean>>

}