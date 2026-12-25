package com.prictice.intelligentrecipe.domain.repository

import android.net.Uri
import com.prictice.intelligentrecipe.domain.model.UploadCategory

interface FileRepository {

    suspend fun uploadImage(
        uri: Uri,
        category: UploadCategory? = null
    ): Result<String>
}