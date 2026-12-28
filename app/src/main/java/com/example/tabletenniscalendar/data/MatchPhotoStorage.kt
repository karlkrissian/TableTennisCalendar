package com.example.tabletenniscalendar.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.util.UUID

object MatchPhotoStorage {
    private const val DIRECTORY_NAME = "match_photos"

    fun copyFromUri(context: Context, matchId: String, uri: Uri): String? {
        val directory = File(context.filesDir, "$DIRECTORY_NAME/$matchId")
        if (!directory.exists() && !directory.mkdirs()) {
            return null
        }

        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        return try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return null
            input.use { source ->
                destination.outputStream().use { target ->
                    source.copyTo(target)
                }
            }
            destination.absolutePath
        } catch (_: IOException) {
            destination.delete()
            null
        }
    }

    fun delete(path: String) {
        File(path).delete()
    }
}
