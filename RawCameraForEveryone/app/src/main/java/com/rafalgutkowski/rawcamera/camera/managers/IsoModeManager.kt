package com.rafalgutkowski.rawcamera.camera.managers

// Import pakietowy
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraMetadata
import android.util.Log
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.IsoMode

/**
 * Menedżer trybu ISO
 * Odpowiedzialność: przechowywanie trybu AUTO/MANUAL, wartości ISO, synchronizacja z kontrolerem kamery
 */
class IsoModeManager(private val context: Context) {

    // Obiekt dostępu do preferencji aplikacji
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Zmienna przechowująca aktualny tryb ISO (AUTO lub MANUAL)
    private var mode: IsoMode = IsoMode.valueOf(
        prefs.getString("iso_mode", IsoMode.AUTO.name) ?: IsoMode.AUTO.name
    )

    // Zmienna przechowująca aktualną wartość ręcznego ISO
    private var manualIso: Int = prefs.getInt("manual_iso", 100)

    /**
     * Metoda ustawiania trybu ISO
     * Parametr: newMode – nowy tryb ISO
     * Działanie: zapisanie trybu w preferencjach
     */
    fun setMode(newMode: IsoMode) {
        mode = newMode
        prefs.edit().putString("iso_mode", newMode.name).apply()
    }

    /**
     * Metoda ustawiania ręcznego ISO
     * Parametr: iso – nowa wartość ISO
     * Działanie: wymuszenie trybu MANUAL i zapis wartości ISO
     */
    fun setManualIso(iso: Int) {
        setMode(IsoMode.MANUAL)
        manualIso = iso
        prefs.edit().putInt("manual_iso", iso).apply()
    }

    /**
     * Metoda pobierania trybu ISO
     * Wynik: tryb ISO (AUTO/MANUAL)
     */
    fun getMode(): IsoMode = mode

    /**
     * Metoda pobierania wartości ISO w trybie MANUAL
     * Wynik: wartość ISO lub null, jeśli tryb = AUTO
     */
    fun getManualIso(): Int? {
        return if (mode == IsoMode.MANUAL) manualIso else null
    }

    /**
     * Metoda stosowania ustawień ISO do kontrolera kamery
     * Parametr: controller – kontroler kamery
     */
    fun applyToCamera(controller: CameraController) {
        // Przekazanie trybu ISO do kontrolera
        controller.setIsoMode(mode)

        // Obsługa trybu ręcznego ISO
        if (mode == IsoMode.MANUAL) {
            val aeMode = controller.getAeMode()
            if (aeMode == CameraMetadata.CONTROL_AE_MODE_OFF) {
                // Ustawienie ręcznego ISO tylko przy wyłączonym AE
                controller.setManualIso(manualIso)
            } else {
                // Ostrzeżenie logowania przy aktywnym AE
                Log.w("IsoModeManager", "ISO MANUAL ignorowane — AE_MODE=$aeMode")
            }
        }
    }

    /**
     * Metoda pobierania listy dostępnych wartości ISO
     * Parametr: controller – kontroler kamery
     * Wynik: lista wartości ISO z charakterystyki kamery
     */
    fun getAvailableIsoValues(controller: CameraController): List<Int> {
        // Pobranie charakterystyki bieżącej kamery
        val characteristics: CameraCharacteristics? = controller.getCameraCharacteristics()

        // Pobranie zakresu czułości ISO
        val isoRange = characteristics?.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)

        // Obsługa braku danych o zakresie ISO
        if (isoRange == null) {
            Log.w("IsoModeManager", "SENSOR_INFO_SENSITIVITY_RANGE is null")
            return listOf(100, 200, 400, 800, 1600) // Lista zapasowa
        }

        val minIso = isoRange.lower
        val maxIso = isoRange.upper

        // Generowanie listy ISO w krokach co 100
        return generateSequence(minIso) { previous ->
            val next = previous + 100
            if (next > maxIso) null else next
        }.toList()
    }
}
