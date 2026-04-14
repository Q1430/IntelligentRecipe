package com.prictice.intelligentrecipe.domain.use_case

import com.prictice.intelligentrecipe.domain.repository.FileRepository
import java.io.File
import javax.inject.Inject

class FileUploadUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(file:File):Result<String>{
        return repository.uploadImage(file)
    }
}