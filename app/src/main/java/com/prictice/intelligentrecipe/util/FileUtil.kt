package com.prictice.intelligentrecipe.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtil {
    /**
     * 将系统相册返回的 Uri 转换为真实的 File 对象，存放在 App 缓存目录中
     */
    fun uriToFile(context: Context, uri: Uri): File? {
        val contentResolver = context.contentResolver
        // 在内部缓存目录创建一个临时文件
        val tempFile = File(context.cacheDir, "upload_temp_${System.currentTimeMillis()}.jpg")

        return try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(tempFile)

            // 将流复制到临时文件中
            inputStream?.copyTo(outputStream)

            inputStream?.close()
            outputStream.close()

            tempFile // 返回创建好的文件
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}