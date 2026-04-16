package com.prictice.intelligentrecipe.domain.use_case

import android.net.Uri
import com.prictice.intelligentrecipe.domain.repository.FileRepository
import javax.inject.Inject

class FileUploadUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(uri: Uri): Result<String> {
        return repository.uploadImage(uri)
    }
}