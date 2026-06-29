package com.rafalgutkowski.rawcamera.camera

import android.graphics.Rect
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.params.MeteringRectangle
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min

class TouchFocusHandler(
    private val cameraController: CameraController,
    private val characteristics: CameraCharacteristics,
    private val viewWidth: Int,
    private val viewHeight: Int
) {

    fun attachToView(view: View) {
        view.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                val (x, y) = event.x to event.y
                handleTouch(x, y)
            }
            true
        }
    }

    private fun handleTouch(x: Float, y: Float) {
        val sensorArraySize = characteristics.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE) ?: return

        val fx = x / viewWidth.toFloat()
        val fy = y / viewHeight.toFloat()

        val focusX = (sensorArraySize.width() * fx).toInt()
        val focusY = (sensorArraySize.height() * fy).toInt()

        val rectSize = 200  // wielkość obszaru ostrości
        val left = clamp(focusX - rectSize / 2, 0, sensorArraySize.width() - 1)
        val top = clamp(focusY - rectSize / 2, 0, sensorArraySize.height() - 1)

        val focusRect = MeteringRectangle(Rect(left, top, left + rectSize, top + rectSize), MeteringRectangle.METERING_WEIGHT_MAX)

        cameraController.setTouchFocus(focusRect)
    }

    private fun clamp(value: Int, min: Int, max: Int): Int = max(min, min(value, max))
}
