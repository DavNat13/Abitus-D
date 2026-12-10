package com.abitusd.app.feature.cardio.ui.summary

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore

/** Saves the card as PNG in Pictures/Abitus-D through MediaStore: no storage permission on API 29 and up. */
internal object ShareSave {
    private const val FOLDER = "Pictures/Abitus-D"
    private const val MIME = "image/png"
    private const val QUALITY = 100

    /** Returns the saved image, or null when the gallery refuses it. Keeps the alpha channel. */
    fun toGallery(
        context: Context,
        bitmap: Bitmap,
        now: Long = System.currentTimeMillis(),
    ): Uri? {
        val resolver = context.contentResolver
        val pending =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "abitus-$now.png")
                put(MediaStore.Images.Media.MIME_TYPE, MIME)
                put(MediaStore.Images.Media.RELATIVE_PATH, FOLDER)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, pending) ?: return null
        val written =
            runCatching {
                resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, QUALITY, it) } == true
            }.getOrDefault(false)
        if (!written) {
            resolver.delete(uri, null, null)
            return null
        }
        val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
        resolver.update(uri, done, null, null)
        return uri
    }
}
