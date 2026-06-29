package com.rafalgutkowski.rawcamera.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.rafalgutkowski.rawcamera.face.MediaPipeFaceDetector
import java.nio.ByteBuffer

class CameraAnalyzer(
    context: Context,
    private val onFaceDetected: (x: Float, y: Float, width: Float, height: Float) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = MediaPipeFaceDetector(context)

    init {
        detector.onDetectionsReceived = { list ->
            if (list.isNotEmpty()) {
                val face = list.first()
                // konwersja bounding box do normalized coord...
                onFaceDetected(/*...*/)
            }
        }
    }

    override fun analyze(proxy: ImageProxy) {
        val bitmap = imageProxyToBitmap(proxy)
        if (bitmap != null) detector.sendBitmap(bitmap)
        proxy.close()
    }

    private fun imageProxyToBitmap(proxy: ImageProxy): Bitmap? {
        val plane = proxy.planes[0]
        val buffer: ByteBuffer = plane.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        return rotateBitmapIfNeeded(bitmap, proxy.imageInfo.rotationDegrees)
    }

    private fun rotateBitmapIfNeeded(b: Bitmap, rotation: Int): Bitmap {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, matrix, true)
    }
}
