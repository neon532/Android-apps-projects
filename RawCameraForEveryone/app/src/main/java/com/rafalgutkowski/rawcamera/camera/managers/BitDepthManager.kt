package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.BitDepth

// Zarządzanie trybem głębi bitowej RAW (12/14/16 bit)
class BitDepthManager(context: Context) {

    // Klucz preferencji
    private val key = "bit_depth"

    // Preferencje użytkownika
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualnie wybrany tryb
    private var mode: BitDepth

    // Poprzedni tryb — do przywracania
    private var previousMode: BitDepth? = null

    // Flaga dostępności
    private var isEnabled = true

    init {
        val saved = prefs.getString(key, null)
        mode = if (saved != null) {
            try {
                BitDepth.valueOf(saved)
            } catch (e: IllegalArgumentException) {
                BitDepth.BIT_12
            }
        } else {
            BitDepth.BIT_12
        }
    }

    // Ustawianie trybu
    fun setMode(newMode: BitDepth) {
        if (!isEnabled) return
        mode = newMode
        prefs.edit().putString(key, newMode.name).apply()
    }

    // Pobieranie trybu
    fun getMode(): BitDepth = mode

    // Zastosowanie trybu do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        if (!isEnabled) return
        controller.setBitDepth(mode)
    }

    // Dezaktywacja ustawienia
    fun disable() {
        if (isEnabled) {
            previousMode = mode
            isEnabled = false
        }
    }

    // Przywrócenie dostępności
    fun restore() {
        if (!isEnabled) {
            isEnabled = true
            previousMode?.let { setMode(it) }
        }
    }

    // Sprawdzenie dostępności
    fun isAvailable(): Boolean = isEnabled
}
