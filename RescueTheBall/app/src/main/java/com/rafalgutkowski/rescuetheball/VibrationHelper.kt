package com.rafalgutkowski.rescuetheball

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Klasa pomocnicza do obsługi wibracji (Haptic Feedback).
 * Obsługuje nowoczesne API (VibratorManager) oraz starsze systemy.
 */
class VibrationHelper(context: Context) {

    // Inicjalizacja odpowiedniego serwisu wibracji w zależności od wersji systemu
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Android 12 (API 31) i nowsze używają VibratorManager
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        // Starsze wersje używają bezpośrednio Vibrator
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    /**
     * Uruchamia wibrację sygnalizującą utratę życia.
     * Czas trwania: 250ms.
     */
    fun vibrateLoseLife() {
        val duration = 250L // Czas trwania wibracji w milisekundach

        vibrator?.let { v ->
            if (v.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Android 8.0 (API 26+) - używamy VibrationEffect dla precyzji
                    v.vibrate(
                        VibrationEffect.createOneShot(
                            duration,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    // Starsze wersje Androida
                    @Suppress("DEPRECATION")
                    v.vibrate(duration)
                }
            }
        }
    }

    /**
     * Opcjonalna metoda do krótkiej wibracji (np. przy kliknięciu w menu)
     */
    fun vibrateTick() {
        vibrator?.let { v ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(50)
            }
        }
    }
}