package com.example.universitymanagementsystem.face

import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

object FaceDetectorHelper {

    private const val TAG = "FaceDetectorHelper"

    // Optimized options for group photos (30-60 people)
    // Balanced between accuracy and performance for multiple faces
    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setMinFaceSize(0.1f) // Smaller minimum face size for distant students
        .build()

    private val detector = FaceDetection.getClient(options)

    /**
     * No-op for ML Kit as it initializes on first use or via Google Play Services.
     */
    fun initDetector(context: android.content.Context) {
        Log.d(TAG, "ML Kit Face Detector ready for group detection")
    }

    /**
     * Detects faces in group photos using ML Kit.
     * Optimized for detecting 30-60 faces in a single image.
     */
    fun detectFaces(bitmap: Bitmap): List<Rect> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val task = detector.process(image)
            
            // Blocking wait for the result
            val faces = Tasks.await(task)
            
            Log.d(TAG, "Detected ${faces.size} faces in image")
            
            faces.map { face ->
                val box = face.boundingBox
                // Expand bounding box slightly to include more face context
                val padding = (box.width() * 0.1f).toInt()
                Rect(
                    (box.left - padding).coerceAtLeast(0),
                    (box.top - padding).coerceAtLeast(0),
                    (box.right + padding).coerceAtMost(bitmap.width),
                    (box.bottom + padding).coerceAtMost(bitmap.height)
                )
            }.filter { it.width() > 50 && it.height() > 50 } // Filter very small detections
        } catch (e: Exception) {
            Log.e(TAG, "ML Kit detection error: ${e.message}")
            emptyList()
        }
    }

    fun close() {
        detector.close()
    }
}
