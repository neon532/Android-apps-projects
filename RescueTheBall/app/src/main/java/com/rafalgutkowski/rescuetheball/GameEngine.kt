package com.rafalgutkowski.rescuetheball

import android.graphics.PointF
import android.util.Log
import kotlin.math.*

/**
 * KOMPONENT: SILNIK_GRY
 * OBIEKT: ZARZĄDZANIE_LOGIKĄ_I_FIZYKĄ
 */
class GameEngine(private val mainActivity: MainActivity, private val onGameOver: (Int) -> Unit) {

    // --- SEKCJA: STATYSTYKI_I_STAN_GRY ---
    var score = 0
    var level = 1
    var lives = 3
    val maxLives = 9
    val balls = mutableListOf<Ball>()

    // --- SEKCJA: MODUŁY_POMOCNICZE ---
    val particleSystem = ParticleSystem()
    private val soundManager = SoundManager(mainActivity)
    private val vibrationHelper = VibrationHelper(mainActivity)

    // --- SEKCJA: PARAMETRY_FIZYKI_I_BALANSU ---
    private var baseBallSpeed = 5f
    private var lastLevelUpScore = 0
    private var pointsEarnedInLevel = 0
    private var lastSpawnTime = 0L

    // --- SEKCJA: MECHANIKA_SLOW_MOTION ---
    var slowMoCharge = 0f
    var isSlowMotionActive = false
    var slowMoTimer = 0L
    private val SLOW_MO_DURATION = 8000L
    private val CHARGE_TIME_SECONDS = 70f

    /**
     * CZYNNOŚĆ: AKTUALIZACJA_KLATKI_GRY
     * PARAMETR: CZAS_BIEŻĄCY, OBIEKT_PALETKI
     */
    fun update(currentTime: Long, paddle: Paddle) {

        // INSTRUKCJA: DYNAMICZNE_PRZELICZENIE_PRĘDKOŚCI
        baseBallSpeed = 5f + (level - 1) * 0.45f

        // WARUNEK: ŁADOWANIE_SPOWALNIACZA
        if (!isSlowMotionActive && slowMoCharge < 1.0f) {
            // PRZYROST: WARTOŚĆ_ŁADOWANIA
            slowMoCharge += 0.0166f / CHARGE_TIME_SECONDS
            if (slowMoCharge > 1.0f) slowMoCharge = 1.0f
        }

        // WARUNEK: WYŁĄCZENIE_SLOW_MOTION
        if (isSlowMotionActive && System.currentTimeMillis() - slowMoTimer > SLOW_MO_DURATION) {
            // STATUS: POWRÓT_DO_NORMALNEGO_CZASU
            isSlowMotionActive = false
            // CZYNNOŚĆ: ZATRZYMANIE_DŹWIĘKU_ZEGARA
            soundManager.stopClockTicking()
        }

        // CZYNNOŚĆ: AKTUALIZACJA_SYSTEMU_CZĄSTECZEK
        particleSystem.update()

        // FUNKCJA: GENEROWANIE_NOWYCH_OBIEKTÓW
        spawnBallsLogic(currentTime, paddle.screenWidth)

        // --- SEKCJA: FIZYKA_KOLIZJI_MIĘDZY_KULAMI ---
        synchronized(balls) {
            for (i in balls.indices) {
                for (j in i + 1 until balls.size) {
                    // OBIEKTY: PARA_KUL
                    val b1 = balls[i]
                    val b2 = balls[j]
                    val dx = b2.x - b1.x
                    val dy = b2.y - b1.y
                    // OBLICZENIE: DYSTANS_GEOMETRYCZNY
                    val distance = sqrt(dx * dx + dy * dy)
                    val minDistance = b1.radius + b2.radius

                    if (distance < minDistance) {
                        // OBIEKT: WEKTOR_PRZESUNIĘCIA
                        val overlap = minDistance - distance
                        val nx = dx / (if (distance == 0f) 1f else distance)
                        val ny = dy / (if (distance == 0f) 1f else distance)

                        // INSTRUKCJA: KOREKTA_POZYCJI_STATYCZNEJ
                        b1.x -= nx * overlap / 2f
                        b1.y -= ny * overlap / 2f
                        b2.x += nx * overlap / 2f
                        b2.y += ny * overlap / 2f

                        // ZMIENNA: PRĘDKOŚĆ_RELATYWNA
                        val velocityInNormal = (b1.vx - b2.vx) * nx + (b1.vy - b2.vy) * ny
                        if (velocityInNormal > 0) continue

                        // PARAMETR: IMPULS_ODBICIA
                        val impulse = -(1.8f) * velocityInNormal
                        b1.vx += impulse * nx
                        b1.vy += impulse * ny
                        b2.vx -= impulse * nx
                        b2.vy -= impulse * ny
                    }
                }
            }
        }

        // --- SEKCJA: RUCH_KUL_I_INTERAKCJA_Z_EKRANEM ---
        synchronized(balls) {
            // OBIEKT: ITERATOR_LISTY_KUL
            val iterator = balls.iterator()

            while (iterator.hasNext()) {
                // OBIEKT: AKTUALNA_KULA
                val ball = iterator.next()

                // CZYNNOŚĆ: AKTUALIZACJA_FIZYKI_KULI
                ball.update(level, paddle.screenWidth, isSlowMotionActive, baseBallSpeed)

                // WARUNEK: KOLIZJA_Z_PALETKĄ
                if (paddle.checkCollision(ball)) {
                    // ZMIENNA: PUNKTACJA
                    score++
                    pointsEarnedInLevel++
                    // KOMPONENT: AUDIO_I_WIZUALIZACJA
                    soundManager.playHit()
                    particleSystem.emit(ball.x, ball.y, 15, isSlowMotionActive)
                    // FUNKCJA: WERYFIKACJA_PROGRESU
                    checkExtraLife()
                    checkLevelUp()
                    // CZYNNOŚĆ: USUNIĘCIE_KULI
                    iterator.remove()
                    continue
                }

                // WARUNEK: ODBICIE_OD_ŚCIAN
                if (ball.x - ball.radius < 0 || ball.x + ball.radius > paddle.screenWidth) {
                    // REAKCJA: ZMIANA_KIERUNKU_I_TŁUMIENIE
                    ball.vx = -ball.vx * 0.7f
                    ball.x = if (ball.x < ball.radius) ball.radius else paddle.screenWidth - ball.radius
                }

                // WARUNEK: WYPADNIĘCIE_DOŁEM
                if (ball.y - ball.radius > paddle.screenHeight) {

                    // WARUNEK: WERYFIKACJA_TRYBU_DEWELOPERA
                    if (!DevModeManager.isDevModeActive) {
                        // ZMIENNA: REDUKCJA_ŻYĆ
                        lives--
                        vibrationHelper.vibrateLoseLife()
                        // WARUNEK: PORAŻKA
                        if (lives <= 0) onGameOver(score)
                    } else {
                        // KOMUNIKAT: LOGOWANIE_POMINIĘCIA_STRATY
                        Log.d("DEV_MODE", "POMINIĘTO_UTRATĘ_ŻYCIA")
                    }

                    // CZYNNOŚĆ: USUNIĘCIE_Z_GRY
                    iterator.remove()
                }
            }
        }
    }

    /**
     * CZYNNOŚĆ: AKTYWACJA_SPOWOLNIENIA_CZASU
     */
    fun activateSlowMotion() {
        if (slowMoCharge >= 1.0f) {
            // STATUS: AKTYWACJA_TRYBU
            isSlowMotionActive = true
            slowMoCharge = 0f
            slowMoTimer = System.currentTimeMillis()
            mainActivity.playClickSound()
            // CZYNNOŚĆ: START_AUDIO_ZEGARA
            soundManager.playClockTicking()
        }
    }

    /**
     * FUNKCJA: KONTROLA_BONUSU_ŻYCIA
     */
    private fun checkExtraLife() {
        // ZMIENNA: PROG_PUNKTOWY
        val threshold = (25f - ((level - 1).coerceAtMost(99) * (20f / 99f))).roundToInt().coerceAtLeast(5)
        if (pointsEarnedInLevel >= threshold) {
            // NAGRODA: DODATKOWE_ŻYCIE
            if (lives < maxLives) lives++
            pointsEarnedInLevel = 0
        }
    }

    /**
     * FUNKCJA: KONTROLA_POZIOMU_TRUDNOŚCI
     */
    private fun checkLevelUp() {
        // WARUNEK: OSIĄGNIĘCIE_PROGU_PUNKTOWEGO
        if (score - lastLevelUpScore >= 10) {
            if (level < 100) {
                // PROGRES: NOWY_POZIOM
                level++
                lastLevelUpScore = score
            } else if (level == 100) {
                // STATUS: WYGRANA_FINAŁOWA
                onGameOver(score)
            }
        }
    }

    /**
     * FUNKCJA: LOGIKA_GENEROWANIA_PRZECIWNIKÓW
     */
    private fun spawnBallsLogic(now: Long, screenWidth: Int) {
        // POPRAWKA: MNOŻNIK_CZASU_SPOWOLNIENIA (REDUKCJA_CZĘSTOTLIWOŚCI_W_SLOW_MO)
        val timeMultiplier = if (isSlowMotionActive) 3.33f else 1.0f

        // ZMIENNA: BAZOWY_INTERWAŁ_GENERACJI
        val baseSpawnInterval = max(380L, 850L - (level * 5))

        // INSTRUKCJA: DOSTOSOWANIE_INTERWAŁU_DO_PRĘDKOŚCI_CZASU
        val spawnInterval = (baseSpawnInterval * timeMultiplier).toLong()

        if (now - lastSpawnTime > spawnInterval) {
            // PARAMETRY: NOWA_KULA
            val radius = 42f
            val x = (radius + Math.random() * (screenWidth - radius * 2)).toFloat()
            synchronized(balls) {
                // CZYNNOŚĆ: DODANIE_OBIEKTU
                balls.add(Ball(x, -radius, radius, screenWidth, baseBallSpeed))
            }
            lastSpawnTime = now
        }
    }

    /**
     * CZYNNOŚĆ: RESET_PARAMETRÓW_GRY
     */
    fun reset() {
        // INSTRUKCJA: PRZYWRÓCENIE_WARTOŚCI_DOMYŚLNYCH
        score = 0; level = 1; lives = 3; pointsEarnedInLevel = 0
        baseBallSpeed = 5f; slowMoCharge = 0f; isSlowMotionActive = false
        lastLevelUpScore = 0; lastSpawnTime = 0L
        // CZYNNOŚĆ: CZYSZCZENIE_EFEKTÓW
        soundManager.stopClockTicking()
        synchronized(balls) { balls.clear() }
        particleSystem.clear()
    }
}