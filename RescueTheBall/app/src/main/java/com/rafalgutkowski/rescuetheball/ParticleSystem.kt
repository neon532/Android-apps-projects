package com.rafalgutkowski.rescuetheball

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import java.util.Random
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Klasa reprezentująca pojedynczą cząsteczkę efektu rozbicia.
 */
class Particle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val color: Int,
    val size: Float
) {
    var alpha = 255
    var life = 1.0f // 1.0 to pełne życie, 0.0 to śmierć
    private var currentVy = vy

    /**
     * Aktualizacja fizyki cząsteczki
     */
    fun update(): Boolean {
        x += vx
        y += currentVy

        // Grawitacja – cząsteczki lekko opadają po wystrzale w górę
        currentVy += 0.5f

        // Zmniejszanie życia (prędkość zanikania)
        life -= 0.04f
        alpha = (life * 255).toInt().coerceIn(0, 255)

        // Zwraca true, jeśli cząsteczka wciąż żyje
        return life > 0 && alpha > 0
    }
}

/**
 * System zarządzający emisją i cyklem życia wszystkich cząsteczek.
 */
class ParticleSystem {
    // NAPRAWA: CopyOnWriteArrayList jest bezpieczna dla wielowątkowości.
    // Pozwala na jednoczesne dodawanie (emit) i iterowanie (draw/update) bez crashy.
    private val particles = CopyOnWriteArrayList<Particle>()
    private val random = Random()

    /**
     * Tworzy nowe cząsteczki w miejscu uderzenia.
     * @param isSlowMo – jeśli aktywny, cząsteczki są białe (styl B&W).
     */
    fun emit(x: Float, y: Float, count: Int, isSlowMo: Boolean) {
        // Złoty kolor dla normalnej gry, biały dla Slow Motion
        val color = if (isSlowMo) Color.WHITE else Color.parseColor("#FFD700")

        repeat(count) {
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = (random.nextFloat() * 10 - 5), // Rozrzut poziomy
                    vy = (random.nextFloat() * -10 - 5), // Wystrzał w górę
                    color = color,
                    size = random.nextFloat() * 8 + 4 // Losowy rozmiar cząsteczki
                )
            )
        }
    }

    /**
     * Aktualizuje stan wszystkich aktywnych cząsteczek.
     */
    fun update() {
        // Przy CopyOnWriteArrayList bezpieczniej jest użyć pętli for-each lub removeIf
        for (p in particles) {
            val isAlive = p.update()
            if (!isAlive) {
                particles.remove(p)
            }
        }
    }

    /**
     * Rysuje cząsteczki na Canvasie.
     */
    fun draw(canvas: Canvas, paint: Paint) {
        // Dzięki CopyOnWriteArrayList nie potrzebujemy już bloku synchronized
        // Iteracja odbywa się na "migawce" (snapshot) listy
        for (p in particles) {
            paint.color = p.color
            paint.alpha = p.alpha
            canvas.drawCircle(p.x, p.y, p.size, paint)
        }
        paint.alpha = 255 // Resetujemy przezroczystość dla kolejnych elementów
    }

    /**
     * Czyści system (wywoływana przy resetowaniu gry).
     */
    fun clear() {
        particles.clear()
    }
}