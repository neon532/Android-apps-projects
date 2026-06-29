// Plik: app/src/main/java/com/rafalgutkowski/rawcamera/camera/managers/PhotoModeManager.kt
package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.enums.PhotoMode

class PhotoModeManager(context: Context) {

    // Obiekt dostępu do preferencji aplikacji
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualny tryb wykonywania zdjęcia (SINGLE, BURST, TIMER itp.)
    private var mode: PhotoMode = PhotoMode.valueOf(
        prefs.getString("photo_mode", PhotoMode.SINGLE.name) ?: PhotoMode.SINGLE.name
    )

    // Metoda ustawiająca tryb zdjęć i zapisująca go w preferencjach
    fun setMode(newMode: PhotoMode) {
        mode = newMode
        prefs.edit().putString("photo_mode", newMode.name).apply()
    }

    // Metoda pobierająca aktualny tryb zdjęć
    fun getMode(): PhotoMode = mode

    // Metoda aplikująca ustawienia trybu zdjęć do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        controller.setPhotoMode(mode)
    }
}
