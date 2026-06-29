package com.rafalgutkowski.rescuetheball

import android.graphics.*

class Paddle(val screenWidth: Int, val screenHeight: Int) {
    // Punkt 2: Parametry bazowe do skalowania
    private val baseWidth = 320f
    var width = baseWidth
    var height = 60f

    // Pozycjonowanie (początkowo na środku, 200px od dołu)
    var x = (screenWidth - width) / 2
    var y = screenHeight - 200f

    // Punkt 4: Parametry prędkości
    private val baseSpeed = 28f
    var currentSpeed = baseSpeed

    /**
     * Punkt 2 i 4: Logika aktualizacji paletki
     */
    fun update(isLeft: Boolean, isRight: Boolean, level: Int, ballSpeed: Float) {
        // Punkt 2: Skracanie liniowe (Level 1: 100% -> Level 100: 50%)
        val widthFactor = 1f - ((level - 1) / 99f) * 0.5f
        width = baseWidth * widthFactor

        // Punkt 4: Prędkość paletki rośnie o połowę wolniej niż prędkość kulek
        val ballSpeedGain = (ballSpeed - 5f).coerceAtLeast(0f)
        currentSpeed = baseSpeed + (ballSpeedGain * 0.5f)

        // Ruch paletki
        if (isLeft) x -= currentSpeed
        if (isRight) x += currentSpeed

        // Blokada krawędzi ekranu
        x = x.coerceIn(0f, screenWidth - width)
    }

    /**
     * Metoda sprawdzająca kolizję z kulą
     */
    fun checkCollision(ball: Ball): Boolean {
        return ball.y + ball.radius >= y &&
                ball.y - ball.radius <= y + height &&
                ball.x >= x && ball.x <= x + width
    }

    /**
     * POPRAWIONE: Rysowanie paletki z obsługą filtra BNW
     * Używamy przekazanego obiektu externalPaint z GameView
     */
    fun draw(canvas: Canvas, externalPaint: Paint) {
        val rect = RectF(x, y, x + width, y + height)

        // Twoja oryginalna logika gradientu (3 kolory)
        // Nakładamy shader na przekazany pędzel, aby zachować filtr koloru (BNW)
        externalPaint.shader = LinearGradient(0f, y, 0f, y + height,
            intArrayOf(
                Color.parseColor("#F39C12"), // Pomarańczowy
                Color.parseColor("#D35400"), // Ciemny pomarańcz
                Color.parseColor("#5E2F00")  // Brązowy
            ),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )

        // Rysujemy zaokrągloną paletkę używając pędzla z filtrem
        canvas.drawRoundRect(rect, height / 2, height / 2, externalPaint)

        // Ważne: Czyścimy shader po narysowaniu, aby nie wpływał na inne elementy
        externalPaint.shader = null
    }
}