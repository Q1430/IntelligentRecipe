package com.prictice.intelligentrecipe.data.repository

import android.content.Context
import android.net.Uri
import com.prictice.intelligentrecipe.data.remote.api.FileApi
import com.prictice.intelligentrecipe.data.remote.common.safeApiCall
import com.prictice.intelligentrecipe.domain.model.UploadCategory
import com.prictice.intelligentrecipe.domain.repository.FileRepository
import com.prictice.intelligentrecipe.util.ImageCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FileRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fileApi: FileApi
) : FileRepository {

    override suspend fun uploadImage(
        uri: Uri,
        category: UploadCategory?
    ): Result<String> = withContext(Dispatchers.IO) {
        val part = ImageCompressor.toMultipartPart(context, uri, filePrefix = "img")
            .getOrElse { return@withContext Result.failure(it) }
        safeApiCall { fileApi.uploadImage(part, category?.value) }.map { it.url.trim() }
    }
}
