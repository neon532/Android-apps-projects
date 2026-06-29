package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.FocusMode

/**
 * Klasa zarządzająca trybem ostrości
 * - Przechowywanie bieżącego trybu w SharedPreferences
 * - Ustawianie trybu na kamerze
 * - Integracja z UI
 */
class FocusModeManager(context: Context) {

    // Obiekt przechowywania ustawień
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualny tryb ostrości
    private var mode: FocusMode =
        FocusMode.valueOf(prefs.getString("focus_mode", FocusMode.AF_S.name) ?: FocusMode.AF_S.name)

    /**
     * Metoda ustawiająca nowy tryb ostrości
     */
    fun setMode(newMode: FocusMode) {
        mode = newMode
        prefs.edit().putString("focus_mode", newMode.name).apply()
    }

    /**
     * Metoda pobierająca bieżący tryb ostrości
     */
    fun getMode(): FocusMode = mode

    /**
     * Metoda stosująca wybrany tryb do kamery
     */
    fun applyToCamera(controller: CameraController) {
        when (mode) {
            FocusMode.AF_S -> controller.setAutoFocus(CameraController.AF_MODE_SINGLE)
            FocusMode.AF_C -> controller.setAutoFocus(CameraController.AF_MODE_CONTINUOUS)
            FocusMode.MANUAL -> controller.setManualFocus()
        }
    }
}
