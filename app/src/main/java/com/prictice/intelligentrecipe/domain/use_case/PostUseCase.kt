package com.prictice.intelligentrecipe.domain.use_case

import androidx.compose.runtime.key
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.LikeRepository
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<List<Post>>> = repository.getPosts(page, size)
}

class CreatePostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(content: String, imageUrl: List<String>): Result<Unit> = repository.createPost(content, imageUrl)
}

class SearchPostUseCase @Inject constructor(private val repository: PostRepository){
    suspend operator fun invoke(keyword:String):Flow<Result<List<Post>>> = repository.searchPost(keyword)
}

class GetMyPostUseCase @Inject constructor(private val repository: PostRepository){
    suspend operator fun invoke():Flow<Result<List<Post>>> = repository.myPost()
}

class DeletePostUseCase @Inject constructor(private val repository: PostRepository){
    suspend operator fun invoke(postId:Long):Result<Unit> = repository.deletePost(postId)
}
class ToggleLikeUseCase @Inject constructor( private val repository: PostRepository){
    suspend operator fun invoke(postId: Long):Result<Unit> = repository.toggleLikePost(postId)
}

//// 包含点赞/取消点赞/检查状态
//class TogglePostLikeUseCase @Inject constructor(private val repository: PostRepository) {
//    suspend fun like(postId: Long) = repository.(postId)
//    suspend fun unlike(postId: Long) = repository.unlikePost(postId)
//    fun checkStatus(postId: Long) = repository.checkIsPostLiked(postId)
//}