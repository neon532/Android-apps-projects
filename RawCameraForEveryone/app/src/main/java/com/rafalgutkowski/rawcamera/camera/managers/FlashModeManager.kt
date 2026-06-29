package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.enums.FlashMode

// Menedżer trybu lampy błyskowej
class FlashModeManager(private val context: Context) {

    // Dostęp do preferencji użytkownika
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualnie wybrany tryb błysku
    var mode: FlashMode = FlashMode.valueOf(prefs.getString("flash_mode", FlashMode.OFF.name)!!)
        private set

    // Ustawienie nowego trybu i zapisanie w preferencjach
    fun setMode(newMode: FlashMode) {
        mode = newMode
        prefs.edit().putString("flash_mode", newMode.name).apply()
    }

    // Zastosowanie trybu błysku do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        controller.setFlashMode(mode)
    }
}
