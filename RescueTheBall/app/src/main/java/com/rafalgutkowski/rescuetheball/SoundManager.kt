package com.rafalgutkowski.rescuetheball

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * Manager odpowiedzialny za efekty dźwiękowe w grze.
 * Obsługuje ładowanie i odtwarzanie plików hit.mp3 oraz clock_ticking.mp3.
 */
class SoundManager(context: Context) {

    private var hitSoundId: Int = 0
    private var clockSoundId: Int = 0
    private var clockStreamId: Int = 0
    private var isHitLoaded: Boolean = false
    private var isClockLoaded: Boolean = false

    // Konfiguracja puli dźwięków (SoundPool) dla niskich opóźnień
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10) // Zwiększono limit dla obsługi tykania i wielu uderzeń
        .setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build())
        .build()

    init {
        // Dynamiczne pobieranie ID zasobów z folderu res/raw
        val hitResId = context.resources.getIdentifier("hit", "raw", context.packageName)
        val clockResId = context.resources.getIdentifier("clock_ticking", "raw", context.packageName)

        // Ustawiamy listener, aby wiedzieć dokładnie, kiedy dźwięki są gotowe
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                if (sampleId == hitSoundId) isHitLoaded = true
                if (sampleId == clockSoundId) isClockLoaded = true
            }
        }

        if (hitResId != 0) {
            hitSoundId = soundPool.load(context, hitResId, 1)
        }

        if (clockResId != 0) {
            clockSoundId = soundPool.load(context, clockResId, 1)
        }
    }

    /**
     * Odtwarza dźwięk uderzenia kulki o paletkę.
     * Wywoływane z poziomu GameEngine przy wykryciu kolizji.
     */
    fun playHit() {
        // Odtwarzamy tylko jeśli ID jest poprawne i plik został załadowany
        if (hitSoundId != 0 && isHitLoaded) {
            // PARAMETR: ODTWARZANIE_DŹWIĘKU_KOLIZJI
            soundPool.play(hitSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    /**
     * OBIEKT: FUNKCJA_STARTU_TYKANIA
     * Uruchamia zapętlony dźwięk zegara podczas Slow Motion.
     */
    fun playClockTicking() {
        if (clockSoundId != 0 && isClockLoaded) {
            // Zapisujemy streamId, aby móc później zatrzymać ten konkretny dźwięk
            // PARAMETR: ZAPĘTLENIE_DŹWIĘKU_ZEGARA (-1 oznacza pętlę nieskończoną)
            clockStreamId = soundPool.play(clockSoundId, 0.8f, 0.8f, 2, -1, 1f)
        }
    }

    /**
     * OBIEKT: FUNKCJA_STOPU_TYKANIA
     * Zatrzymuje dźwięk zegara po zakończeniu Slow Motion.
     */
    fun stopClockTicking() {
        if (clockStreamId != 0) {
            // CZYNNOŚĆ: ZATRZYMANIE_STRUMIENIA_AUDIO
            soundPool.stop(clockStreamId)
            clockStreamId = 0
        }
    }

    /**
     * Zwalnianie zasobów (opcjonalne, wywoływane przy zamknięciu gry)
     */
    fun release() {
        // CZYNNOŚĆ: ZWOLNIENIE_PULI_DŹWIĘKÓW
        soundPool.release()
    }
}