package com.rafalgutkowski.rescuetheball

import android.graphics.*

class BallRenderer {
    // Wewnętrzne pędzle dla efektów
    private val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
    }
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    /**
     * Zmodyfikowana metoda render przyjmująca zewnętrzny paint z filtrem BNW
     */
    fun render(canvas: Canvas, ball: Ball, time: Long, externalPaint: Paint) {
        // Pobieramy filtr koloru z GameView (jeśli tryb BNW jest aktywny, filtr tam będzie)
        val currentFilter = externalPaint.colorFilter

        // 1. Rysowanie smug (kreseczek) nad kulką
        streakPaint.strokeWidth = 4f
        streakPaint.colorFilter = currentFilter // Aplikujemy filtr BNW do smug

        for (i in 0..3) {
            val lineOffset = (i * 15) - 22f
            val lineLength = 60f + (Math.random() * 40f).toFloat()

            // W trybie spowolnienia (BNW) smugi będą białe/szare
            streakPaint.color = Color.parseColor("#4FC3F7")
            streakPaint.alpha = 100
            canvas.drawLine(ball.x + lineOffset, ball.y - 20, ball.x + lineOffset, ball.y - lineLength, streakPaint)
        }

        // 2. Efekt poświaty (Glow)
        glowPaint.colorFilter = currentFilter // Aplikujemy filtr BNW do poświaty
        glowPaint.color = Color.parseColor("#81D4FA")
        canvas.drawCircle(ball.x, ball.y, ball.radius + 10, glowPaint)

        // 3. Główna kulka z gradientem radialnym
        ballPaint.colorFilter = currentFilter // Aplikujemy filtr BNW do kuli

        val gradient = RadialGradient(
            ball.x, ball.y, ball.radius,
            intArrayOf(Color.WHITE, Color.parseColor("#0288D1"), Color.parseColor("#01579B")),
            null, Shader.TileMode.CLAMP
        )
        ballPaint.shader = gradient
        canvas.drawCircle(ball.x, ball.y, ball.radius, ballPaint)

        // Resetowanie stanów dla bezpieczeństwa
        ballPaint.shader = null
    }
}