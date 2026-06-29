package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import android.net.Uri
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.BitDepth
import com.rafalgutkowski.rawcamera.camera.managers.enums.RawPlusMode
import java.io.File

// Manager trybu RawPlus + HDR stacking
class RawPlusManager(context: Context, private val bitDepthManager: BitDepthManager) {

    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val key = "raw_plus_mode"

    // Aktualny tryb RawPlus
    private var mode: RawPlusMode =
        RawPlusMode.valueOf(prefs.getString(key, RawPlusMode.OFF.name)!!)

    // Ustawianie trybu
    fun setMode(newMode: RawPlusMode) {
        mode = newMode
        prefs.edit().putString(key, newMode.name).apply()

        // Jeżeli RawPlus OFF → blokujemy wybór BitDepth
        if (newMode == RawPlusMode.OFF) {
            bitDepthManager.disable()
        } else {
            bitDepthManager.restore()
        }
    }

    fun getMode(): RawPlusMode = mode
    fun isRawPlusEnabled(): Boolean = mode == RawPlusMode.ON

    // Zastosowanie trybu do CameraController
    fun applyToCamera(controller: CameraController) {
        controller.setRawPlusMode(mode)
        if (isRawPlusEnabled()) {
            controller.setBitDepth(bitDepthManager.getMode())
        }
    }

    // Scalanie JPEG → HDR → zapis do DNG
    fun processAndSaveRawPlus(
        inputJpegs: List<Uri>,
        outputFile: File
    ): Boolean {
        return try {
            // Tu można podpiąć Adobe HDR lub własną implementację
            val bitDepth: BitDepth = bitDepthManager.getMode()

            // TODO: HDR merge z inputJpegs
            // TODO: zapis do DNG w głębi bitDepth

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
