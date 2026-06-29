// MeteringModeControlView.kt
// Pakiet widoku UI dla wyboru trybu pomiaru światła
package com.rafalgutkowski.rawcamera.ui.controls

import android.content.Context
import android.util.AttributeSet
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.MeteringModeManager
import com.rafalgutkowski.rawcamera.enums.MeteringMode
import com.rafalgutkowski.rawcamera.util.SettingsOverlayManager

// Klasa widoku kontrolki UI dla trybu pomiaru światła
class MeteringModeControlView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BaseSettingControlView(context, attrs) {

    // Metoda inicjalizująca komponent
    fun init(
        manager: MeteringModeManager,
        controller: CameraController,
        overlay: SettingsOverlayManager
    ) {
        setOnClickListener {
            // Lista dostępnych trybów pomiaru
            val modes = manager.getAvailableModes()
            val options = modes.map { it.name }

            // Wyświetlenie popupu z listą trybów pomiaru
            overlay.showOptions(
                title = "Metering Mode",
                options = options,
                selectedOption = manager.getMode().name,
                onOptionSelected = { selected ->
                    val mode = MeteringMode.valueOf(selected)
                    manager.setMode(mode)
                    controller.setMeteringMode(mode)
                }
            )
        }
    }
}
