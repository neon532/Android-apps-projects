package com.rafalgutkowski.rescuetheball

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class PreviewView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val shapeDrawer = ShapeDrawer()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }

    var currentShapeIndex: Int = 0
    var strokeColor: Int = 0xFFFFFFFF.toInt()
    var shapeRadius: Float = 100f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = strokeColor
        // Rysujemy na środku tego małego widoku
        shapeDrawer.drawShape(canvas, width / 2f, height / 2f, shapeRadius, currentShapeIndex, paint)

        // Wymuszamy odświeżanie dla animacji (płomienie)
        invalidate()
    }
}