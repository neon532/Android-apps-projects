package com.rafalgutkowski.rawcamera.camera.ui.controls

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.ApertureManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.ApertureMode

// Widok sterowania przysłoną (ikona F + menu z wartościami)
class ApertureControlView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    // Przycisk F
    private val button: ImageButton

    // Menedżer przysłony
    private lateinit var apertureManager: ApertureManager

    // Kontroler kamery
    private lateinit var controller: CameraController

    init {
        inflate(context, R.layout.view_aperture_control, this)
        button = findViewById(R.id.button_aperture)
        button.setOnClickListener { showPopup() }
    }

    // Inicjalizacja menedżera i kontrolera
    fun initialize(manager: ApertureManager, cameraController: CameraController) {
        this.apertureManager = manager
        this.controller = cameraController
        updateUI()
    }

    // Wyświetlenie popup menu
    private fun showPopup() {
        val popup = PopupMenu(context, button)
        popup.menu.add("AUTO").setOnMenuItemClickListener {
            apertureManager.setMode(ApertureMode.AUTO)
            apertureManager.applyToCamera(controller)
            updateUI()
            true
        }

        apertureManager.availableApertures.forEach { value ->
            popup.menu.add("f/${String.format("%.1f", value)}").setOnMenuItemClickListener {
                apertureManager.setMode(ApertureMode.MANUAL)
                apertureManager.setAperture(value)
                apertureManager.applyToCamera(controller)
                updateUI()
                true
            }
        }

        popup.show()
    }

    // Aktualizacja etykiety/przycisku
    private fun updateUI() {
        val label = when (apertureManager.mode) {
            ApertureMode.AUTO -> "F: AUTO"
            ApertureMode.MANUAL -> "F: ${String.format("%.1f", apertureManager.apertureValue)}"
        }
        button.contentDescription = label
    }
}
