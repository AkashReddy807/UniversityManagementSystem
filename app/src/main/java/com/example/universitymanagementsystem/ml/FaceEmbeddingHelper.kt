package com.example.universitymanagementsystem.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * AI Helper for generating facial embeddings using the FaceNet/MobileFaceNet model.
 * Handles dynamic input/output sizes and prevents "cannot copy to a tensorflowlite tensor" errors.
 */
class FaceEmbeddingHelper(context: Context) {

    private var interpreter: Interpreter? = null
    private var inputSize: Int = 160 // Default fallback
    private var isModelQuantized: Boolean = false
    private var outputSize: Int = 128 // Default fallback
    private var isNCHW: Boolean = false
    private var expectedInputBytes: Int = 0

    init {
        try {
            val modelBuffer = FileUtil.loadMappedFile(context, "facenet.tflite")
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            val interp = Interpreter(modelBuffer, options)
            
            val inputTensor = interp.getInputTensor(0)
            val inputShape = inputTensor.shape() 
            
            // Critical: Get the exact byte count required by the model
            expectedInputBytes = inputTensor.numBytes()
            
            // Detect input resolution (112x112, 160x160, etc.)
            // Common shapes: [1, 160, 160, 3] (NHWC) or [1, 3, 112, 112] (NCHW)
            if (inputShape.size == 4) {
                if (inputShape[1] == 3) {
                    isNCHW = true
                    inputSize = inputShape[2]
                } else {
                    isNCHW = false
                    inputSize = inputShape[1]
                }
            }

            isModelQuantized = inputTensor.dataType() == DataType.UINT8
            
            val outputShape = interp.getOutputTensor(0).shape()
            outputSize = outputShape[1]
            
            interpreter = interp
            Log.d("FaceEmbeddingHelper", "Model Loaded: Resolution=${inputSize}, Format=${if(isNCHW) "NCHW" else "NHWC"}, Quantized=${isModelQuantized}, BytesRequired=$expectedInputBytes")
        } catch (e: Exception) {
            Log.e("FaceEmbeddingHelper", "CRITICAL: Failed to load facenet.tflite: ${e.message}")
        }
    }

    /**
     * Generates facial embedding from a cropped face bitmap.
     */
    fun getEmbedding(faceBitmap: Bitmap): FloatArray {
        val interp = interpreter ?: return FloatArray(outputSize)

        // 1. Resize to model's expected input resolution
        val resized = Bitmap.createScaledBitmap(faceBitmap, inputSize, inputSize, true)
        
        // 2. Calculate the exact buffer size needed based on model requirements
        val bytesPerValue = if (isModelQuantized) 1 else 4
        val totalPixels = inputSize * inputSize * 3
        val calculatedBytes = totalPixels * bytesPerValue
        
        // Use the larger of calculated or expected bytes to ensure we have enough space
        val bufferSize = maxOf(calculatedBytes, expectedInputBytes)
        
        // 3. Allocate ByteBuffer with sufficient size
        val input = ByteBuffer.allocateDirect(bufferSize)
        input.order(ByteOrder.nativeOrder())

        // 4. Fill the buffer with normalized pixel data
        val pixels = IntArray(inputSize * inputSize)
        resized.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        if (isNCHW) {
            // Channel-First (RRR... GGG... BBB...)
            for (c in 0 until 3) {
                for (y in 0 until inputSize) {
                    for (x in 0 until inputSize) {
                        val pixel = pixels[y * inputSize + x]
                        val v = when (c) {
                            0 -> (pixel shr 16 and 0xFF)
                            1 -> (pixel shr 8 and 0xFF)
                            else -> (pixel and 0xFF)
                        }
                        if (isModelQuantized) input.put(v.toByte()) 
                        else input.putFloat((v - 127.5f) / 128f)
                    }
                }
            }
        } else {
            // Channel-Last (RGB, RGB, RGB...)
            for (y in 0 until inputSize) {
                for (x in 0 until inputSize) {
                    val pixel = pixels[y * inputSize + x]
                    val r = (pixel shr 16 and 0xFF)
                    val g = (pixel shr 8 and 0xFF)
                    val b = (pixel and 0xFF)
                    
                    if (isModelQuantized) {
                        input.put(r.toByte()); input.put(g.toByte()); input.put(b.toByte())
                    } else {
                        input.putFloat((r - 127.5f) / 128f)
                        input.putFloat((g - 127.5f) / 128f)
                        input.putFloat((b - 127.5f) / 128f)
                    }
                }
            }
        }

        // IMPORTANT: Rewind buffer to start so interpreter reads from the beginning
        input.rewind()

        val output = Array(1) { FloatArray(outputSize) }
        try {
            interp.run(input, output)
        } catch (e: Exception) {
            Log.e("FaceEmbeddingHelper", "TFLite Inference Error: ${e.message}")
            Log.e("FaceEmbeddingHelper", "Buffer size: $bufferSize, Expected: $expectedInputBytes, Calculated: $calculatedBytes")
            throw e 
        } finally {
            resized.recycle()
        }
        
        return output[0]
    }
}
