package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraMetadata
import android.util.Log
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.ApertureMode

// Zarządzanie trybem i wartością przysłony
class ApertureManager(private val context: Context) {

    // Klucz preferencji trybu
    private val modeKey = "aperture_mode"

    // Klucz preferencji wartości przysłony
    private val valueKey = "aperture_value"

    // Dostęp do preferencji użytkownika
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualny tryb
    var mode: ApertureMode = ApertureMode.AUTO
        private set

    // Aktualna wartość przysłony
    var apertureValue: Float? = null
        private set

    // Lista dostępnych przysłon
    var availableApertures: List<Float> = emptyList()
        private set

    init {
        // Odczyt trybu z preferencji
        val modeString = prefs.getString(modeKey, ApertureMode.AUTO.name)
        mode = ApertureMode.valueOf(modeString ?: ApertureMode.AUTO.name)

        // Odczyt wartości przysłony
        if (prefs.contains(valueKey)) {
            apertureValue = prefs.getFloat(valueKey, 0f)
        }
    }

    // Aktualizacja dostępnych wartości przysłony z CameraCharacteristics
    fun updateAvailableApertures(characteristics: CameraCharacteristics) {
        val aperturesArray = characteristics.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
        availableApertures = aperturesArray?.toList() ?: emptyList()
        if (apertureValue == null && availableApertures.isNotEmpty()) {
            apertureValue = availableApertures.first()
        }
    }

    // Zmiana trybu
    fun setMode(newMode: ApertureMode) {
        mode = newMode
        prefs.edit().putString(modeKey, newMode.name).apply()
    }

    // Ustawienie wartości przysłony
    fun setAperture(value: Float) {
        apertureValue = value
        prefs.edit().putFloat(valueKey, value).apply()
    }

    // Zastosowanie ustawień przysłony do kamery
    fun applyToCamera(controller: CameraController) {
        if (mode == ApertureMode.MANUAL && apertureValue != null) {
            controller.setAperture(apertureValue!!)
        } else {
            controller.setAutoAperture()
        }
    }

    // Sprawdzenie dostępności (czy urządzenie wspiera przysłonę)
    fun isAvailable(): Boolean = availableApertures.isNotEmpty()
}
