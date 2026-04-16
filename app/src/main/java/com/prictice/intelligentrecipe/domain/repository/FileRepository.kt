package com.prictice.intelligentrecipe.domain.repository

import android.net.Uri

interface FileRepository {

    suspend fun uploadImage(uri: Uri): Result<String>
}