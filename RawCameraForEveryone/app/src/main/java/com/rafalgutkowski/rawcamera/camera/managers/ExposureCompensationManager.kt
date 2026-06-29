package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController

// Menedżer kompensacji ekspozycji
class ExposureCompensationManager(context: Context) {

    // Klucz preferencji ekspozycji
    private val key = "exposure_compensation"

    // Obiekt preferencji użytkownika
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualna wartość ekspozycji
    private var compensation: Float = prefs.getFloat(key, 0.0f)

    // Poprzednia wartość ekspozycji — do przywrócenia po wyłączeniu
    private var previousCompensation: Float? = null

    // Flaga dostępności funkcji
    private var isEnabled: Boolean = true

    // Ustawienie nowej wartości ekspozycji (jeśli dostępne)
    fun set(value: Float) {
        if (!isEnabled) return
        compensation = value
        prefs.edit().putFloat(key, value).apply()
    }

    // Pobranie bieżącej wartości ekspozycji
    fun get(): Float = compensation

    // Zastosowanie do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        if (!isEnabled) return
        controller.setExposureCompensation(compensation)
    }

    // Dezaktywacja funkcji
    fun disable() {
        if (isEnabled) {
            previousCompensation = compensation
            isEnabled = false
        }
    }

    // Przywrócenie poprzedniej wartości
    fun restore() {
        if (!isEnabled) {
            isEnabled = true
            previousCompensation?.let { set(it) }
        }
    }

    // Sprawdzenie dostępności
    fun isAvailable(): Boolean = isEnabled
}
