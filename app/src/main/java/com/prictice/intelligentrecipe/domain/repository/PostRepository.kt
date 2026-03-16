package com.prictice.intelligentrecipe.domain.repository

import com.prictice.intelligentrecipe.data.remote.dto.PostDto
import com.prictice.intelligentrecipe.domain.model.Post
import kotlinx.coroutines.flow.Flow


interface PostRepository {

    suspend fun createPost(content:String, imageUrls:List<String>):Result<Unit>

    suspend fun getPosts(page:Int = 1, size:Int = 10):Flow<Result<List<Post>>>

    // 帖子点赞

    suspend fun toggleLikePost(postId: Long):Result<Unit>

    suspend fun checkPostIsLiked(postId: Long):Flow<Result<Boolean>>
    // 查找帖子
    suspend fun searchPost(keyword:String):Flow<Result<List<Post>>>

    //我的帖子
    suspend fun myPost():Flow<Result<List<Post>>>
    //删除帖子
    suspend fun deletePost(postId: Long):Result<Unit>

}