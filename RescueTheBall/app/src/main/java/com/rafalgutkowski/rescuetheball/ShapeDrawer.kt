package com.rafalgutkowski.rescuetheball

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.sin

class ShapeDrawer {

    private val path = Path()

    /**
     * Główna funkcja (Punkt 7): Rysuje dwie warstwy kształtu poruszające się przeciwsobnie.
     */
    fun drawShape(canvas: Canvas, cx: Float, cy: Float, r: Float, index: Int, paint: Paint) {
        // Obliczanie przesunięcia (offset) na podstawie czasu dla efektu pływania
        val time = (System.currentTimeMillis() % 1500) / 1500f
        val offset = sin(time * 2 * PI).toFloat() * 6f

        // 1. Rysowanie ramki zewnętrznej (przesunięcie dodatnie)
        drawCore(canvas, cx + offset, cy + offset, r, index, paint)

        // 2. Rysowanie ramki wewnętrznej (Punkt 7: ruch w przeciwną stronę i mniejszy rozmiar)
        val innerPaint = Paint(paint).apply {
            strokeWidth = paint.strokeWidth * 0.5f // Cieńsza linia dla wnętrza
        }
        drawCore(canvas, cx - offset, cy - offset, r * 0.7f, index, innerPaint)
    }

    /**
     * Funkcja bazowa rysująca geometrię konkretnego kształtu.
     */
    private fun drawCore(canvas: Canvas, cx: Float, cy: Float, r: Float, index: Int, paint: Paint) {
        path.reset()
        when (index) {
            0 -> canvas.drawCircle(cx, cy, r, paint)
            1 -> drawSquare(canvas, cx, cy, r, paint)
            2 -> drawRoundedSquare(canvas, cx, cy, r, paint)
            3 -> drawTriangle(canvas, cx, cy, r, paint, false)
            4 -> drawTriangle(canvas, cx, cy, r, paint, true)
            5 -> drawDiamond(canvas, cx, cy, r, paint)
            6 -> drawClover(canvas, cx, cy, r, paint)
            7 -> drawRectangle(canvas, cx, cy, r, paint, true)
            8 -> drawRectangle(canvas, cx, cy, r, paint, false)
            9 -> drawDonut(canvas, cx, cy, r, paint)
            10 -> drawFlames(canvas, cx, cy, r, paint)
        }
    }

    // --- PRYWATNE METODY GEOMETRYCZNE ---

    private fun drawSquare(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
    }

    private fun drawRoundedSquare(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.4f, r * 0.4f, paint)
    }

    private fun drawTriangle(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint, rounded: Boolean) {
        path.moveTo(cx, cy - r)
        path.lineTo(cx - r, cy + r)
        path.lineTo(cx + r, cy + r)
        path.close()
        if (rounded) {
            val oldJoin = paint.strokeJoin
            paint.strokeJoin = Paint.Join.ROUND
            canvas.drawPath(path, paint)
            paint.strokeJoin = oldJoin
        } else {
            canvas.drawPath(path, paint)
        }
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r, cy)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r, cy)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawClover(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val leafR = r * 0.5f
        canvas.drawCircle(cx, cy - leafR, leafR, paint)
        canvas.drawCircle(cx, cy + leafR, leafR, paint)
        canvas.drawCircle(cx - leafR, cy, leafR, paint)
        canvas.drawCircle(cx + leafR, cy, leafR, paint)
    }

    private fun drawRectangle(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint, vertical: Boolean) {
        if (vertical) {
            canvas.drawRect(cx - r * 0.6f, cy - r, cx + r * 0.6f, cy + r, paint)
        } else {
            canvas.drawRect(cx - r, cy - r * 0.6f, cx + r, cy + r * 0.6f, paint)
        }
    }

    private fun drawDonut(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r * 0.5f, paint)
    }

    private fun drawFlames(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val time = (System.currentTimeMillis() % 1000) / 1000f
        val wave = (sin(time * 2 * PI).toFloat()) * (r * 0.15f)

        path.reset()
        path.moveTo(cx, cy + r)
        path.quadTo(cx - r - wave, cy, cx, cy - r)
        path.quadTo(cx - r * 0.3f + wave, cy - r * 0.2f, cx + r * 0.2f, cy - r * 0.9f)
        path.quadTo(cx + r - wave, cy, cx, cy + r)
        canvas.drawPath(path, paint)
    }
}