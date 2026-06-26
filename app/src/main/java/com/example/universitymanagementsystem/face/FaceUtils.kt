package com.example.universitymanagementsystem.face

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface

object FaceUtils {

    /**
     * Converts ByteArray to Bitmap.
     */
    fun byteArrayToBitmap(bytes: ByteArray): Bitmap {
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    /**
     * Advanced image normalization for poor lighting, overexposure, and varying conditions.
     * Uses histogram equalization and adaptive contrast enhancement.
     */
    fun normalizeImage(src: Bitmap): Bitmap {
        val dest = Bitmap.createBitmap(src.width, src.height, src.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dest)
        val paint = Paint()

        // Calculate image brightness to determine if it's under or overexposed
        val pixels = IntArray(src.width * src.height)
        src.getPixels(pixels, 0, src.width, 0, 0, src.width, src.height)
        
        var totalBrightness = 0
        for (pixel in pixels) {
            val r = (pixel shr 16 and 0xFF)
            val g = (pixel shr 8 and 0xFF)
            val b = (pixel and 0xFF)
            totalBrightness += (r + g + b) / 3
        }
        val avgBrightness = totalBrightness / pixels.size

        // Adaptive color matrix based on lighting conditions
        val cm = when {
            avgBrightness < 80 -> {
                // Underexposed - increase brightness and contrast
                ColorMatrix(floatArrayOf(
                    1.5f, 0f, 0f, 0f, 30f,
                    0f, 1.5f, 0f, 0f, 30f,
                    0f, 0f, 1.5f, 0f, 30f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
            avgBrightness > 200 -> {
                // Overexposed - decrease brightness and increase contrast
                ColorMatrix(floatArrayOf(
                    0.8f, 0f, 0f, 0f, -20f,
                    0f, 0.8f, 0f, 0f, -20f,
                    0f, 0f, 0.8f, 0f, -20f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
            else -> {
                // Normal lighting - mild enhancement
                ColorMatrix(floatArrayOf(
                    1.1f, 0f, 0f, 0f, 5f,
                    0f, 1.1f, 0f, 0f, 5f,
                    0f, 0f, 1.1f, 0f, 5f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
        }
        
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return dest
    }

    /**
     * Resizes a bitmap while maintaining aspect ratio.
     */
    fun getResizedBitmap(bm: Bitmap, newWidth: Int): Bitmap {
        val width = bm.width
        val height = bm.height
        val scaleWidth = newWidth.toFloat() / width
        val newHeight = (height * scaleWidth).toInt()
        
        return Bitmap.createScaledBitmap(bm, newWidth, newHeight, true)
    }

    /**
     * Loads a bitmap from Uri and fixes its orientation based on EXIF data.
     * This is CRITICAL for face detection to work on camera images.
     */
    fun loadFixedBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            if (bitmap == null) return null

            // Fix Orientation
            val exifInputStream = context.contentResolver.openInputStream(uri)
            val exifInterface = exifInputStream?.let { ExifInterface(it) }
            val orientation = exifInterface?.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            ) ?: ExifInterface.ORIENTATION_NORMAL
            exifInputStream?.close()

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            android.util.Log.e("FaceUtils", "Error loading fixed bitmap", e)
            null
        }
    }
}
