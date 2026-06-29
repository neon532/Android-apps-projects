package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.rafalgutkowski.rawcamera.R

class FocusIndicatorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var circleX = 0f
    private var circleY = 0f
    private var visible = false

    private val radius = 40f
    private val paint = Paint().apply {
        style = Paint.Style.STROKE
        color = ContextCompat.getColor(context, R.color.focus_circle_color)  // Dodaj ten kolor do colors.xml
        strokeWidth = 4f
        isAntiAlias = true
    }

    fun showAt(x: Float, y: Float) {
        circleX = x
        circleY = y
        visible = true
        invalidate()

        // Automatyczne ukrycie po 1 sek.
        postDelayed({
            visible = false
            invalidate()
        }, 1000)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (visible) {
            canvas.drawCircle(circleX, circleY, radius, paint)
        }
    }
}


// FocusIndicatorView.kt
package com.rafalgutkowski.rawcamera.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class FocusIndicatorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var x: Float = -1f
    private var y: Float = -1f
    private val radius = 20f
    private val paint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    fun showAt(x: Float, y: Float) {
        this.x = x
        this.y = y
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (x >= 0 && y >= 0) {
            canvas.drawCircle(x, y, radius, paint)
        }
    }
}


