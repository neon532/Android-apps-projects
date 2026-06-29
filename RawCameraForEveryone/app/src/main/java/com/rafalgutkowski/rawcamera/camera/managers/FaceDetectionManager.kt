package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.settings.AppPrefsManager

// Menedżer wykrywania twarzy – kontrola stanu oraz zastosowanie do kontrolera kamery
class FaceDetectionManager(private val context: Context) {

    // Dostęp do ustawień aplikacji
    private val prefs = AppPrefsManager(context)

    // Flaga aktywacji wykrywania twarzy
    val isEnabled: Boolean
        get() = prefs.getBoolean("face_detection", false)

    // Aktywacja wykrywania twarzy
    fun setEnabled(enabled: Boolean) {
        prefs.setBoolean("face_detection", enabled)
    }

    // Zastosowanie logiki detekcji twarzy do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        if (!isEnabled) {
            // Wyłączenie detekcji, jeśli flaga jest fałszywa
            controller.disableFaceDetection()
            return
        }

        // Włączenie detekcji twarzy z użyciem MediaPipe
        controller.enableMediaPipeDetection()
    }
}
