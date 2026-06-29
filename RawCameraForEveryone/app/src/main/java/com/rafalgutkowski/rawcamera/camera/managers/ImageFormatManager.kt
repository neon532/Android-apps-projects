package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.ImageFormat

/**
 * Menedżer formatu obrazu
 * Funkcja: zapisywanie ustawień, odczytywanie ustawień, stosowanie do kamery
 */
class ImageFormatManager(context: Context) {

    // Obiekt SharedPreferences
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Aktualny format obrazu
    private var format: ImageFormat = ImageFormat.valueOf(
        prefs.getString("image_format", ImageFormat.JPEG.name)!!
    )

    /**
     * Ustawienie nowego formatu
     * @param newFormat format obrazu
     */
    fun setFormat(newFormat: ImageFormat) {
        format = newFormat
        prefs.edit().putString("image_format", newFormat.name).apply()
    }

    /**
     * Pobranie aktualnego formatu
     * @return format obrazu
     */
    fun getFormat(): ImageFormat = format

    /**
     * Zastosowanie formatu do kontrolera kamery
     * @param controller CameraController
     */
    fun applyToCamera(controller: CameraController) {
        controller.setImageFormat(format)
    }
}
