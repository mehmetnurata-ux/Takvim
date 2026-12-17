package com.example.ui.screens

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object ImageStorageHelper {
    fun copyImageToInternalStorage(context: Context, uri: Uri): String? {
        // If it's already an internal file URI, don't copy again
        if (uri.scheme == "file" && uri.path?.contains(context.filesDir.absolutePath) == true) {
            return uri.toString()
        }

        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = "visual_note_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)

            inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
