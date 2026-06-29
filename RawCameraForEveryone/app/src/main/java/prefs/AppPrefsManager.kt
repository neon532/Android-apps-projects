package com.rafalgutkowski.rawcamera.util

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.enums.*
import java.util.*

class AppPrefsManager(private val context: Context) {

    // 📦 Preferencje
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)

    // ------------------------------------------------
    // 🌐 Język aplikacji
    // ------------------------------------------------

    fun getLanguage(): String =
        prefs.getString("selected_language", "en") ?: "en"

    fun setLanguage(langCode: String) {
        prefs.edit().putString("selected_language", langCode).apply()
    }

    fun applyLanguage() {
        val locale = Locale(getLanguage())
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    // ------------------------------------------------
    // 📸 Tryb fotografowania
    // ------------------------------------------------

    fun getPhotoMode(): PhotoMode =
        PhotoMode.valueOf(prefs.getString("photo_mode", PhotoMode.SINGLE.name)!!)

    fun setPhotoMode(mode: PhotoMode) {
        prefs.edit().putString("photo_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // 🔍 Tryb autofokusa
    // ------------------------------------------------

    fun getFocusMode(): FocusMode =
        FocusMode.valueOf(prefs.getString("focus_mode", FocusMode.AF_S.name)!!)

    fun setFocusMode(mode: FocusMode) {
        prefs.edit().putString("focus_mode", mode.name).apply()
    }

    // 🎯 Tryb obszaru ostrości
    fun getFocusAreaMode(): FocusAreaMode =
        FocusAreaMode.valueOf(prefs.getString("focus_area_mode", FocusAreaMode.CENTER.name)!!)

    fun setFocusAreaMode(mode: FocusAreaMode) {
        prefs.edit().putString("focus_area_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // ☀️ Kompensacja ekspozycji
    // ------------------------------------------------

    fun getExposureCompensationMode(): ExposureCompensationMode =
        ExposureCompensationMode.valueOf(prefs.getString("exposure_compensation_mode", ExposureCompensationMode.ZERO.name)!!)

    fun setExposureCompensationMode(mode: ExposureCompensationMode) {
        prefs.edit().putString("exposure_compensation_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // 🌡 ISO
    // ------------------------------------------------

    fun getIsoMode(): IsoMode =
        IsoMode.valueOf(prefs.getString("iso_mode", IsoMode.AUTO.name)!!)

    fun setIsoMode(mode: IsoMode) {
        prefs.edit().putString("iso_mode", mode.name).apply()
    }

    fun getMinISO(default: Int = 50): Int =
        prefs.getInt("min_iso", default)

    fun getMaxISO(default: Int = 3200): Int =
        prefs.getInt("max_iso", default)

    fun saveISORange(minISO: Int, maxISO: Int) {
        prefs.edit()
            .putInt("min_iso", minISO)
            .putInt("max_iso", maxISO)
            .apply()
    }

    // ------------------------------------------------
    // 🔍 Tryb pomiaru światła
    // ------------------------------------------------

    fun getMeteringMode(): MeteringMode =
        MeteringMode.valueOf(prefs.getString("metering_mode", MeteringMode.MATRIX.name)!!)

    fun setMeteringMode(mode: MeteringMode) {
        prefs.edit().putString("metering_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // ⚡ Tryb lampy błyskowej
    // ------------------------------------------------

    fun getFlashMode(): FlashMode =
        FlashMode.valueOf(prefs.getString("flash_mode", FlashMode.OFF.name)!!)

    fun setFlashMode(mode: FlashMode) {
        prefs.edit().putString("flash_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // 🌈 Balans bieli
    // ------------------------------------------------

    fun getWhiteBalanceMode(): WhiteBalanceMode =
        WhiteBalanceMode.valueOf(prefs.getString("white_balance_mode", WhiteBalanceMode.AUTO.name)!!)

    fun setWhiteBalanceMode(mode: WhiteBalanceMode) {
        prefs.edit().putString("white_balance_mode", mode.name).apply()
    }

    fun getCustomWhiteBalanceKelvin(default: Int = 5000): Int =
        prefs.getInt("custom_wb_kelvin", default)

    fun setCustomWhiteBalanceKelvin(temp: Int) {
        prefs.edit().putInt("custom_wb_kelvin", temp).apply()
    }

    // ------------------------------------------------
    // 🧠 Wykrywanie twarzy
    // ------------------------------------------------

    fun isFaceDetectionEnabled(): Boolean =
        prefs.getBoolean("face_detection_enabled", false)

    fun setFaceDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("face_detection_enabled", enabled).apply()
    }

    // ------------------------------------------------
    // 🖼 Format obrazu
    // ------------------------------------------------

    fun getImageFormat(): ImageFormat =
        ImageFormat.valueOf(prefs.getString("image_format", ImageFormat.JPG.name)!!)

    fun setImageFormat(format: ImageFormat) {
        prefs.edit().putString("image_format", format.name).apply()
    }

    // ------------------------------------------------
    // 🗂 Tryb RAW+
    // ------------------------------------------------

    fun getRawPlusMode(): RawPlusMode =
        RawPlusMode.valueOf(prefs.getString("raw_plus_mode", RawPlusMode.DISABLED.name)!!)

    fun setRawPlusMode(mode: RawPlusMode) {
        prefs.edit().putString("raw_plus_mode", mode.name).apply()
    }

    // ------------------------------------------------
    // 🎛 Głębia bitowa
    // ------------------------------------------------

    fun getBitDepth(): BitDepth =
        BitDepth.valueOf(prefs.getString("bit_depth", BitDepth.BIT_12.name)!!)

    fun setBitDepth(bitDepth: BitDepth) {
        prefs.edit().putString("bit_depth", bitDepth.name).apply()
    }

    // ------------------------------------------------
    // ⏱ Ekspozycja – Migawka
    // ------------------------------------------------

    fun getShutterSpeed(default: Long = 10_000_000L): Long =
        prefs.getLong("shutter_speed", default)

    fun setShutterSpeed(ns: Long) {
        prefs.edit().putLong("shutter_speed", ns).apply()
    }

    // ------------------------------------------------
    // 🔍 Ogniskowa i zoom
    // ------------------------------------------------

    fun getLastFocalLength(default: Double = 26.0): Double =
        prefs.getDouble("last_focal", default)

    fun setLastFocalLength(value: Double) {
        prefs.edit().putDouble("last_focal", value).apply()
    }

    fun getLastZoomLevel(default: Double = 1.0): Double =
        prefs.getDouble("last_zoom", default)

    fun setLastZoomLevel(value: Double) {
        prefs.edit().putDouble("last_zoom", value).apply()
    }

    // 🔢 Obsługa typu Double w SharedPreferences
    private fun SharedPreferences.getDouble(key: String, default: Double): Double {
        val bits = getLong(key, java.lang.Double.doubleToRawLongBits(default))
        return java.lang.Double.longBitsToDouble(bits)
    }

    private fun SharedPreferences.Editor.putDouble(key: String, value: Double): SharedPreferences.Editor {
        return putLong(key, java.lang.Double.doubleToRawLongBits(value))
    }

    // 🔁 Lista ogniskowych (zoom levels) – indywidualnie dla kamer
    private fun zoomKey(cameraId: Int) = "zoom_levels_$cameraId"

    fun getSavedZoomLevels(cameraId: Int): List<Double> =
        prefs.getStringSet(zoomKey(cameraId), emptySet())?.mapNotNull { it.toDoubleOrNull() }?.sorted() ?: emptyList()

    fun saveZoomLevels(cameraId: Int, zooms: List<Double>) {
        prefs.edit().putStringSet(zoomKey(cameraId), zooms.map { it.toString() }.toSet()).apply()
    }

    fun addZoomLevel(cameraId: Int, zoom: Double) {
        val current = getSavedZoomLevels(cameraId).toMutableList()
        if (!current.contains(zoom)) {
            current.add(zoom)
            saveZoomLevels(cameraId, current)
        }
    }

    fun removeZoomLevel(cameraId: Int, zoom: Double) {
        val current = getSavedZoomLevels(cameraId).toMutableList()
        current.remove(zoom)
        saveZoomLevels(cameraId, current)
    }

    fun clearZoomLevels(cameraId: Int) {
        prefs.edit().remove(zoomKey(cameraId)).apply()
    }

    // ------------------------------------------------
    // ♻️ Reset – Przywracanie domyślnych trybów
    // ------------------------------------------------

    fun resetAllModesToDefault() {
        setPhotoMode(PhotoMode.SINGLE)
        setFocusMode(FocusMode.AF_S)
        setFocusAreaMode(FocusAreaMode.CENTER)
        setExposureCompensationMode(ExposureCompensationMode.ZERO)
        setIsoMode(IsoMode.AUTO)
        setMeteringMode(MeteringMode.MATRIX)
        setFlashMode(FlashMode.OFF)
        setWhiteBalanceMode(WhiteBalanceMode.AUTO)
        setCustomWhiteBalanceKelvin(5000)
        setFaceDetectionEnabled(false)
        setImageFormat(ImageFormat.JPG)
        setRawPlusMode(RawPlusMode.DISABLED)
        setBitDepth(BitDepth.BIT_12)
        setShutterSpeed(10_000_000L)
    }
}

Dodanie metody resetAllToDefaults()
📄 Plik: AppPrefsManager.kt (lub w dowolnym wspólnym miejscu)
Dodaj funkcję:
object AppPrefsManager {

    fun resetAllToDefaults(context: Context) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit().clear().apply()
    }

    // Możesz tu też dodać: re-inicjalizację domyślnych wartości (np. iso = AUTO)
}

package com.rafalgutkowski.rawcamera.preferences

import android.content.Context
import androidx.preference.PreferenceManager

object AppPrefsManager {

    fun resetAllToDefaults(context: Context) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit().clear().apply()
    }
}


AppPrefsManager.kt
Dodaj nowy enum i getter/setter silnika:

// FaceDetectionEngine.kt
package com.rafalgutkowski.rawcamera.camera.managers.enums

// Definicja silnika wykrywania twarzy
enum class FaceDetectionEngine {
    ML_KIT, MEDIAPIPE, OPENCV
}

fun getFaceDetectionEngine(): FaceDetectionEngine {
    val value = prefs.getString("face_detection_engine", FaceDetectionEngine.ML_KIT.name)
    return FaceDetectionEngine.valueOf(value!!)
}

fun setFaceDetectionEngine(engine: FaceDetectionEngine) {
    prefs.edit().putString("face_detection_engine", engine.name).apply()
}

Integracja z AppPrefsManager
📄 Plik: AppPrefsManager.kt

Dodaj import com.rafalgutkowski.rawcamera.camera.managers.enums.FaceDetectionEngine

Dodaj getter/setter:

fun getFaceDetectionEngine(): FaceDetectionEngine {
    val value = prefs.getString("face_detection_engine", FaceDetectionEngine.ML_KIT.name)
    return FaceDetectionEngine.valueOf(value!!)
}

fun setFaceDetectionEngine(engine: FaceDetectionEngine) {
    prefs.edit().putString("face_detection_engine", engine.name).apply()
}
