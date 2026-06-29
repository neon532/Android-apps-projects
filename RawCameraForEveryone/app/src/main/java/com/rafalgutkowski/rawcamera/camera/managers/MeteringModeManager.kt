// MeteringModeManager.kt
// Pakiet menedżera trybu pomiaru światła
package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.enums.MeteringMode

// Klasa zarządzająca trybem pomiaru światła
class MeteringModeManager(context: Context) {

    // Obiekt preferencji aplikacji
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Zmienna przechowująca aktualny tryb pomiaru
    private var mode: MeteringMode = MeteringMode.valueOf(
        prefs.getString("metering_mode", MeteringMode.MATRIX.name) ?: MeteringMode.MATRIX.name
    )

    // Metoda ustawiająca nowy tryb pomiaru
    fun setMode(newMode: MeteringMode) {
        mode = newMode
        prefs.edit().putString("metering_mode", newMode.name).apply()
        Log.d("MeteringModeManager", "Nowy tryb pomiaru: $newMode")
    }

    // Metoda pobierająca aktualny tryb pomiaru
    fun getMode(): MeteringMode = mode

    // Metoda przekazująca ustawienia do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        controller.setMeteringMode(mode)
    }

    // Metoda zwracająca listę dostępnych trybów pomiaru światła
    fun getAvailableModes(): List<MeteringMode> {
        return MeteringMode.values().toList()
    }
}
