package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Photo-picker URIs are only valid for a short time, so a chosen avatar would disappear after the
 * app restarts. This copies (and downsizes) the picked image into the app's private storage and
 * returns a permanent file:// URI string.
 */
object ImageStorage {
    private const val MAX_SIDE = 768

    fun importAvatar(context: Context, source: Uri): String? = try {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= MAX_SIDE && bounds.outHeight / (sample * 2) >= MAX_SIDE) {
            sample *= 2
        }
        val bitmap = resolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }

        if (bitmap == null) {
            null
        } else {
            val dir = File(context.filesDir, "avatars").apply { mkdirs() }
            val file = File(dir, "avatar_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
            bitmap.recycle()
            Uri.fromFile(file).toString()
        }
    } catch (_: Exception) {
        null
    }
}
