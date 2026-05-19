package com.elderlyphone.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoUtils {

    private const val PHOTO_DIR = "contact_photos"
    private const val MAX_PHOTO_SIZE = 512

    fun getPhotoDir(context: Context): File {
        val dir = File(context.filesDir, PHOTO_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun saveContactPhoto(context: Context, bitmap: Bitmap): String {
        val cropped = cropSquare(bitmap)
        val resized = resizeIfNeeded(cropped, MAX_PHOTO_SIZE)
        val file = File(getPhotoDir(context), "contact_${UUID.randomUUID()}.jpg")
        FileOutputStream(file).use { out ->
            resized.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return file.absolutePath
    }

    fun saveContactPhotoFromUri(context: Context, uri: Uri): String? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        return bitmap?.let { saveContactPhoto(context, it) } ?: run {
            bitmap?.recycle()
            null
        }
    }

    private fun cropSquare(bitmap: Bitmap): Bitmap {
        val size = minOf(bitmap.width, bitmap.height)
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        return Bitmap.createBitmap(bitmap, x, y, size, size)
    }

    private fun resizeIfNeeded(bitmap: Bitmap, maxSize: Int): Bitmap {
        if (bitmap.width <= maxSize && bitmap.height <= maxSize) return bitmap
        val scale = maxSize.toFloat() / maxOf(bitmap.width, bitmap.height)
        val newWidth = (bitmap.width * scale).toInt()
        val newHeight = (bitmap.height * scale).toInt()
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
