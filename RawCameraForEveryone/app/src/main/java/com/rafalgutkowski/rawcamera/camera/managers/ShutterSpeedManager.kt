package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.util.Range
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.ShutterSpeedMode

// Klasa zarządzająca czasem otwarcia migawki
class ShutterSpeedManager(context: Context) {

    // Klucz preferencji
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val modeKey = "shutter_speed_mode"
    private val valueKey = "shutter_speed_value"

    // Aktualny tryb
    private var mode: ShutterSpeedMode

    // Aktualna wartość czasu migawki (w nanosekundach)
    private var shutterSpeedNs: Long

    // Zakres dostępnych czasów migawki
    private var exposureTimeRange: Range<Long> = Range(100000L, 1000000000L) // domyślny zakres (0.1ms - 1s)

    init {
        mode = try {
            ShutterSpeedMode.valueOf(prefs.getString(modeKey, ShutterSpeedMode.AUTO.name)!!)
        } catch (e: IllegalArgumentException) {
            ShutterSpeedMode.AUTO
        }

        shutterSpeedNs = prefs.getLong(valueKey, 100000000L) // domyślnie 1/10s
    }

    // Aktualizacja dostępnego zakresu czasów migawki z charakterystyki kamery
    fun updateFromCharacteristics(characteristics: CameraCharacteristics) {
        exposureTimeRange =
            characteristics.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
                ?: exposureTimeRange
    }

    // Zastosowanie ustawień do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        when (mode) {
            ShutterSpeedMode.AUTO -> controller.setAutoExposureTime()
            ShutterSpeedMode.MANUAL -> controller.setManualExposureTime(shutterSpeedNs)
        }
    }

    // Ustawienie trybu
    fun setMode(newMode: ShutterSpeedMode) {
        mode = newMode
        prefs.edit().putString(modeKey, newMode.name).apply()
    }

    // Ustawienie wartości ręcznej migawki
    fun setShutterSpeedNs(valueNs: Long) {
        shutterSpeedNs = valueNs
        prefs.edit().putLong(valueKey, valueNs).apply()
    }

    // Pobranie trybu
    fun getMode(): ShutterSpeedMode = mode

    // Pobranie wartości
    fun getShutterSpeedNs(): Long = shutterSpeedNs

    // Pobranie zakresu
    fun getAvailableRange(): Range<Long> = exposureTimeRange
}
