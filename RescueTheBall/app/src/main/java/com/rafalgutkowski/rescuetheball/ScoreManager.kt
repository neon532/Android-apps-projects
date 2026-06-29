package com.rafalgutkowski.rescuetheball

class ScoreManager {
    var totalScore = 0
    var lives = 3
    private var pointsSinceLastHeart = 0

    /**
     * Dodaje punkt i sprawdza, czy należy przyznać dodatkowe życie.
     * Zwraca aktualną liczbę żyć po zmianie.
     */
    fun addPoint(currentLives: Int): Int {
        totalScore++
        pointsSinceLastHeart++

        var updatedLives = currentLives

        // Punkt 9: Odzyskiwanie serca co 20 punktów, max 3 życia
        if (pointsSinceLastHeart >= 20) {
            pointsSinceLastHeart = 0
            if (currentLives < 3) {
                updatedLives++
            }
        }

        // Aktualizujemy wewnętrzny licznik żyć dla spójności
        lives = updatedLives
        return updatedLives
    }

    /**
     * Wywoływane przy skuszeniu kulki.
     * Resetuje licznik bonusu (opcjonalnie, zależy od poziomu trudności).
     */
    fun loseLife(currentLives: Int): Int {
        pointsSinceLastHeart = 0 // Reset postępu do kolejnego serca przy skuszeniu
        lives = (currentLives - 1).coerceAtLeast(0)
        return lives
    }

    /**
     * Resetuje menedżera do stanu początkowego.
     */
    fun reset() {
        totalScore = 0
        lives = 3
        pointsSinceLastHeart = 0
    }
}