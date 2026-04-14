package com.prictice.intelligentrecipe.domain.repository

import java.io.File

interface FileRepository {

    suspend fun uploadImage(file:File):Result<String>
}