/* File: FocusAreaModeManager.kt */
package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.enums.FocusAreaMode

/**
 * Menedżer trybu obszaru ostrości.
 * Odpowiada za zapis/odczyt ustawień oraz ich zastosowanie do kontrolera kamery.
 */
class FocusAreaModeManager(context: Context) {
    // Dostęp do zapisanych preferencji aplikacji
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualny tryb obszaru ostrości
    var mode: FocusAreaMode =
        FocusAreaMode.valueOf(prefs.getString("focus_area_mode", FocusAreaMode.CENTER.name)!!)
        private set

    // Ustawienie nowego trybu ostrości i zapis do preferencji
    fun setMode(newMode: FocusAreaMode) {
        mode = newMode
        prefs.edit().putString("focus_area_mode", newMode.name).apply()
    }

    // Zastosowanie aktualnego trybu do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        when (mode) {
            FocusAreaMode.CENTER -> {
                controller.setFocusAreaCenter()        // Ustawienie centralnego obszaru ostrości
                controller.setMeteringModeCenter()     // Centralny metering ekspozycji
            }
            FocusAreaMode.MULTI -> {
                controller.setFocusAreaMulti()         // Automatyczny wybór punktu ostrości
                controller.setMeteringModeMatrix()     // Matrycowy metering ekspozycji
            }
            FocusAreaMode.SPOT -> {
                controller.setFocusAreaSpot()          // Punktowy obszar ostrości
                controller.setMeteringModeSpot()       // Punktowy metering ekspozycji
            }
            FocusAreaMode.TOUCH -> {
                controller.setFocusAreaTouch()         // Dotykowy wybór ostrości
                controller.setMeteringModeSpot()       // Punktowy metering w miejscu dotyku
            }
        }
    }

    // Flaga aktywacji modułu ostrości (do ewentualnej przyszłej kontroli)
    private var enabled = true

    // Sprawdzenie aktywności modułu
    fun isEnabled(): Boolean = enabled

    // Ustawienie aktywności modułu
    fun setEnabled(value: Boolean) {
        enabled = value
    }
}
