package com.rafalgutkowski.rescuetheball

import kotlin.math.*
import java.util.Random

/**
 * Klasa reprezentująca kulę w grze.
 * Implementuje chaotyczny ruch balonowy oraz fizykę zderzeń sprężystych.
 */
class Ball(
    var x: Float,
    var y: Float,
    var radius: Float = 40f,
    val screenWidth: Int,
    var speed: Float // Prędkość bazowa przekazywana z GameEngine
) {
    private val random = Random()

    // Wektor prędkości własnej - zainicjowany losowo
    var vx = (random.nextFloat() * 4 - 2)
    var vy = speed

    // Parametr do generowania płynnego, ale chaotycznego dryfu (szumu)
    private var chaosStep = random.nextFloat() * 100f

    /**
     * Główna funkcja aktualizująca fizykę kuli.
     */
    fun update(level: Int, screenWidth: Int, isSlowMotion: Boolean, currentBaseSpeed: Float) {

        // --- 1. LOGIKA PRĘDKOŚCI PIONOWEJ ---
        // Na poziomie 1 prędkość wynosi 3f. Na poziomie 100 osiąga currentBaseSpeed.
        val startSpeed = 3f
        val targetSpeed = currentBaseSpeed

        vy = if (isSlowMotion) {
            3f // Stała prędkość w trybie spowolnienia
        } else {
            // Liniowa progresja prędkości pionowej względem poziomu
            startSpeed + (targetSpeed - startSpeed) * ((level - 1) / 99f)
        }

        // --- 2. CHAOTYCZNY RUCH (Zamiast sinusoidy) ---
        // Na Lvl 1 chaosIntensity jest duże (6.0f), co daje efekt balonu na wietrze.
        // Na Lvl 100 chaosIntensity wynosi 0.0f, co daje idealnie prosty tor lotu.
        val chaosIntensity = (6.0f - (level - 1) * 6.0f / 99f).coerceAtLeast(0f)

        // chaosStep zmienia się w każdej klatce, generując "szum"
        chaosStep += 0.05f

        // Wykorzystujemy sin do dryfu X, aby ruch był płynny, ale przez losowy start chaosStep - unikalny dla każdej kuli
        val driftX = sin(chaosStep.toDouble()).toFloat() * chaosIntensity

        // --- 3. AKTUALIZACJA POZYCJI ---
        x += vx + driftX
        y += vy

        // --- 4. ODBICIA OD ŚCIAN (Naprawione: brak przyklejania) ---
        if (x - radius <= 0) {
            x = radius // Natychmiastowa korekta pozycji
            vx = abs(vx) // Zmiana kierunku na dodatni (prawo)
        } else if (x + radius >= screenWidth) {
            x = screenWidth - radius // Natychmiastowa korekta pozycji
            vx = -abs(vx) // Zmiana kierunku na ujemny (lewo)
        }
    }

    /**
     * Fizyka odbić między kulami (PRZYWRÓCONA PEŁNA LOGIKA).
     * Zapobiega przenikaniu się kulek i realizuje wymianę pędów.
     */
    fun resolveCollision(other: Ball) {
        val dx = other.x - x
        val dy = other.y - y
        val distance = sqrt(dx * dx + dy * dy)
        val minDistance = radius + other.radius

        // Sprawdzenie kolizji
        if (distance < minDistance && distance > 0) {

            // 1. Rozwiązanie problemu nakładania się (wypychanie kul z siebie)
            // Zapobiega "sklejaniu się" kulek w locie
            val overlap = minDistance - distance
            val nx = dx / distance // Wektor normalny X
            val ny = dy / distance // Wektor normalny Y

            val moveX = nx * (overlap / 2)
            val moveY = ny * (overlap / 2)

            this.x -= moveX
            this.y -= moveY
            other.x += moveX
            other.y += moveY

            // 2. Zamiana wektorów prędkości (Odbicie sprężyste / Bilard)
            val tempVx = this.vx
            val tempVy = this.vy

            this.vx = other.vx
            this.vy = other.vy

            other.vx = tempVx
            other.vy = tempVy
        }
    }
}