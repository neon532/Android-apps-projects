package com.rafalgutkowski.rawcamera.ui.controls

// Import pakietowy
import android.content.Context
import android.util.AttributeSet
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.IsoModeManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.IsoMode
import com.rafalgutkowski.rawcamera.ui.overlays.SettingsOverlayManager

/**
 * Widok kontrolki ISO
 * Odpowiedzialność: wywołanie popupu wyboru trybu ISO i wartości ISO
 */
class IsoControlView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BaseSettingControlView(context, attrs) {

    /**
     * Metoda inicjalizacji kontrolki ISO
     * Parametry:
     * - manager: IsoModeManager
     * - controller: CameraController
     * - overlay: SettingsOverlayManager
     */
    fun init(
        manager: IsoModeManager,
        controller: CameraController,
        overlay: SettingsOverlayManager
    ) {
        setOnClickListener {
            // Lista trybów ISO (AUTO, MANUAL)
            val modes = IsoMode.values().map { it.name }

            // Wyświetlenie popupu wyboru trybu
            overlay.showOptions(
                title = "ISO Mode",
                options = modes,
                selectedOption = manager.getMode().name,
                onOptionSelected = { selected ->
                    val selectedMode = IsoMode.valueOf(selected)
                    manager.setMode(selectedMode)
                    controller.setIsoMode(selectedMode)

                    // Obsługa trybu MANUAL – wyświetlenie kolejnego popupu z wartościami ISO
                    if (selectedMode == IsoMode.MANUAL) {
                        val availableIsoValues = manager.getAvailableIsoValues(controller)
                        val isoOptions = availableIsoValues.map { it.toString() }

                        overlay.showOptions(
                            title = "ISO Value",
                            options = isoOptions,
                            selectedOption = manager.getManualIso()?.toString(),
                            onOptionSelected = { isoString ->
                                val iso = isoString.toInt()
                                manager.setManualIso(iso)
                                controller.setManualIso(iso)
                            }
                        )
                    }
                }
            )
        }
    }
}
