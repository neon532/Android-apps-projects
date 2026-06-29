package com.rafalgutkowski.rawcamera.camera.ui

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.util.ZoomLevelManager
import com.rafalgutkowski.rawcamera.util.dp

class ZoomViewRenderer(
    private val context: Context,
    private val zoomContainer: LinearLayout,
    private val onZoomSelected: (zoom: Double) -> Unit
) {

    fun render(cameraId: String, nativeFocal: Double) {
        zoomContainer.removeAllViews()

        val zooms = ZoomLevelManager.getZoomsForCamera(cameraId).distinct().sorted()

        val baseSizeDp = 48
        val maxCircles = 6
        val sizeFactor = if (zooms.size <= maxCircles) 1.0 else maxCircles.toDouble() / zooms.size
        val circleSize = (baseSizeDp * sizeFactor).toInt().coerceAtLeast(32)

        for (zoomMm in zooms) {
            val isNative = zoomMm == nativeFocal

            val textView = TextView(context).apply {
                text = "%.1f mm".format(zoomMm)
                background = context.getDrawable(
                    if (isNative) R.drawable.circle_solid_background else R.drawable.circle_dashed_background
                )
                gravity = Gravity.CENTER
                textSize = 10f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(8, 8, 8, 8)
                layoutParams = LinearLayout.LayoutParams(circleSize.dp, circleSize.dp).apply {
                    setMargins(4, 4, 4, 4)
                }

                setOnClickListener {
                    onZoomSelected(zoomMm)
                }

                if (!isNative) {
                    setOnLongClickListener {
                        AlertDialog.Builder(context)
                            .setMessage("Usunąć tę ogniskową?")
                            .setPositiveButton("Tak") { _, _ ->
                                ZoomLevelManager.removeZoomLevel(cameraId, zoomMm)
                                render(cameraId, nativeFocal)
                            }
                            .setNegativeButton("Nie", null)
                            .show()
                        true
                    }
                }
            }

            zoomContainer.addView(textView)
        }

        // Dodaj przerywane koło z "+" do dodawania nowej ogniskowej
        val addCircle = TextView(context).apply {
            text = "+"
            background = context.getDrawable(R.drawable.circle_dashed_background)
            gravity = Gravity.CENTER
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 8, 8, 8)
            layoutParams = LinearLayout.LayoutParams(circleSize.dp, circleSize.dp).apply {
                setMargins(4, 4, 4, 4)
            }

            setOnClickListener {
                // Dodaj ogniskową: ostatni znany zoom + 5mm
                val suggestedFocal = (zooms.maxOrNull() ?: nativeFocal) + 5.0
                ZoomLevelManager.addZoomLevel(cameraId, suggestedFocal)
                render(cameraId, nativeFocal)
            }
        }

        zoomContainer.addView(addCircle)
    }
}
