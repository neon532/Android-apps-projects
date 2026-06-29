package com.rafalgutkowski.rescuetheball

import android.graphics.*

class UIManager(private val screenWidth: Int, private val screenHeight: Int) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun draw(canvas: Canvas, score: Int, level: Int, lives: Int, gameActive: Boolean) {
        // Interfejs (Wynik, Level, Serca)
        paint.color = Color.WHITE
        paint.textSize = 60f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Score: $score", 50f, 100f, paint)

        paint.color = Color.YELLOW
        canvas.drawText("Level: $level", 400f, 100f, paint)

        val hearts = "❤️".repeat(Math.max(0, lives))
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(hearts, screenWidth - 50f, 100f, paint)

        if (!gameActive) {
            drawGameOver(canvas, score, level)
        }
    }

    private fun drawGameOver(canvas: Canvas, score: Int, level: Int) {
        paint.color = Color.argb(200, 0, 0, 0)
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)

        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 80f
        val text = if (level >= 50) "YOU COMPLETED THE GAME!" else "GAME OVER"
        canvas.drawText(text, screenWidth / 2f, screenHeight / 2f, paint)

        paint.textSize = 60f
        canvas.drawText("Final Score: $score", screenWidth / 2f, screenHeight / 2f + 100f, paint)
    }
}