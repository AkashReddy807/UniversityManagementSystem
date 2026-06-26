package com.example.universitymanagementsystem.face

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CameraUtils {
    /**
     * Creates a temporary image file in the cache directory.
     * Cache directory is always accessible and doesn't require storage permissions.
     * The path "images" matches the <cache-path name="my_cache_images" path="images" /> 
     * in res/xml/file_paths.xml.
     */
    fun createImageUri(context: Context): Uri? {
        return try {
            // Use MediaStore API for camera - more reliable than FileProvider
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val contentValues = android.content.ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "FACE_${timeStamp}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/UniversityApp")
            }
            
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
            
            android.util.Log.d("CameraUtils", "MediaStore URI created: $uri")
            uri
        } catch (e: Exception) {
            android.util.Log.e("CameraUtils", "CRITICAL ERROR: Failed to create MediaStore URI", e)
            android.util.Log.e("CameraUtils", "Error details: ${e.javaClass.simpleName} - ${e.message}")
            // Fallback to cache directory
            try {
                val imageDir = File(context.cacheDir, "images")
                if (!imageDir.exists()) {
                    imageDir.mkdirs()
                }
                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val imageFile = File(imageDir, "FACE_${timeStamp}.jpg")
                if (!imageFile.exists()) {
                    imageFile.createNewFile()
                }
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    imageFile
                )
            } catch (fallbackError: Exception) {
                android.util.Log.e("CameraUtils", "Fallback also failed", fallbackError)
                null
            }
        }
    }

    /**
     * Loads a Bitmap from a Uri.
     */
    fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } catch (e: Exception) {
            try {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } catch (ex: Exception) {
                null
            }
        }
    }
}
