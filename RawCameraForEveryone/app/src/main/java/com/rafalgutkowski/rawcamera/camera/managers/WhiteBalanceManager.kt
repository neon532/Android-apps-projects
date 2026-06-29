// Menedżer trybu balansu bieli
// Lokalizacja: com.rafalgutkowski.rawcamera.camera.managers

package com.rafalgutkowski.rawcamera.camera.managers

import android.content.Context
import androidx.preference.PreferenceManager
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.enums.WhiteBalanceMode

class WhiteBalanceManager(context: Context) {

    // Preferencje współdzielone – przechowywanie ustawień
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    // Tryb balansu bieli – pobranie z pamięci lub ustawienie AUTO
    private var mode: WhiteBalanceMode =
        WhiteBalanceMode.valueOf(prefs.getString("white_balance_mode", WhiteBalanceMode.AUTO.name)!!)

    // Temperatura Kelvina – wartość przechowywana w preferencjach (domyślnie 5500K)
    private var kelvin: Int =
        prefs.getInt("white_balance_kelvin", 5500)

    // Ustawienie trybu balansu bieli
    fun setMode(newMode: WhiteBalanceMode) {
        mode = newMode
        prefs.edit().putString("white_balance_mode", newMode.name).apply()
    }

    // Pobranie trybu balansu bieli
    fun getMode(): WhiteBalanceMode = mode

    // Ustawienie wartości Kelvina
    fun setKelvin(value: Int) {
        kelvin = value
        prefs.edit().putInt("white_balance_kelvin", value).apply()
    }

    // Pobranie wartości Kelvina
    fun getKelvin(): Int = kelvin

    // Zastosowanie balansu bieli do kontrolera kamery
    fun applyToCamera(controller: CameraController) {
        when (mode) {
            WhiteBalanceMode.AUTO -> controller.setAutoWhiteBalance()          // Ustawienie automatyczne
            WhiteBalanceMode.KELVIN -> controller.setKelvinWhiteBalance(kelvin) // Ustawienie manualne (Kelvin)
            WhiteBalanceMode.DAYLIGHT -> controller.setDaylightWhiteBalance()   // Tryb światła dziennego
            WhiteBalanceMode.CLOUDY -> controller.setCloudyWhiteBalance()       // Tryb pochmurny
            WhiteBalanceMode.FLUORESCENT -> controller.setFluorescentWhiteBalance() // Tryb jarzeniowy
            WhiteBalanceMode.INCANDESCENT -> controller.setIncandescentWhiteBalance() // Tryb żarowy
        }
    }
}
