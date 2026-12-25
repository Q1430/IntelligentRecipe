package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.model.PagedData
import com.prictice.intelligentrecipe.domain.model.Post
import com.prictice.intelligentrecipe.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(
        page: Int = 1,
        size: Int = 10,
        sortBy: String = "most_viewed"
    ): Flow<Result<PagedData<Post>>> = repository.getPosts(page, size, sortBy)
}

class GetFollowingPostsUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Post>>> = repository.getFollowingPosts(page, size)
}

class CreatePostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit> = repository.createPost(title, content, relatedRecipeId, imageUrls)
}

class UpdatePostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(
        postId: Long,
        title: String,
        content: String,
        relatedRecipeId: Long? = null,
        imageUrls: List<String> = emptyList()
    ): Result<Unit> = repository.updatePost(postId, title, content, relatedRecipeId, imageUrls)
}

class DeletePostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<Unit> = repository.deletePost(postId)
}

class SearchPostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(
        keyword: String,
        page: Int = 1,
        size: Int = 10
    ): Flow<Result<PagedData<Post>>> = repository.searchPost(keyword, page, size)
}

class GetMyPostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(page: Int = 1, size: Int = 10): Flow<Result<PagedData<Post>>> =
        repository.myPost(page, size)
}

class ToggleLikeUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(postId: Long): Flow<Result<Boolean>> =
        repository.toggleLikePost(postId)
}

class CheckPostIsLiked @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(postId: Long): Flow<Result<Boolean>> =
        repository.checkPostIsLiked(postId)
}

class GetPostByIdUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(postId: Long): Flow<Result<Post>> =
        repository.getPostById(postId)
}
