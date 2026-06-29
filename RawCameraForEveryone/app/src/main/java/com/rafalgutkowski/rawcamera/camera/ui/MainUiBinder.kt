package com.rafalgutkowski.rawcamera.camera.ui

import android.view.View
import android.widget.*
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.CameraController

class MainUiBinder(
    private val activity: android.app.Activity,
    private val cameraController: CameraController
) {

    // Inicjalizacja widoków interfejsu
    private val captureButton: ImageButton = activity.findViewById(R.id.captureButton)
    private val isoSeekBar: SeekBar = activity.findViewById(R.id.isoSeekBar)
    private val shutterSeekBar: SeekBar = activity.findViewById(R.id.shutterSeekBar)
    private val focusSeekBar: SeekBar = activity.findViewById(R.id.focusSeekBar)
    private val currentFocalLengthText: TextView = activity.findViewById(R.id.currentFocalLengthText)
    private val manualToggle: Switch = activity.findViewById(R.id.manualToggle)
    private val lastPhotoThumbnail: ImageView = activity.findViewById(R.id.lastPhotoThumbnail)
    private val settingsButton: ImageButton = activity.findViewById(R.id.settingsButton)

    // Zmienna funkcyjna dla kliknięcia przycisku zdjęcia
    private var onCaptureClicked: ((iso: Int, shutter: Long, focus: Float) -> Unit)? = null

    // Zmienna funkcyjna dla kliknięcia ustawień
    private var onSettingsClicked: (() -> Unit)? = null

    // Zmienna funkcyjna dla przełącznika trybu manualnego
    private var onManualToggle: ((Boolean) -> Unit)? = null

    // Wiązanie interfejsu użytkownika
    fun bindUI() {
        captureButton.setOnClickListener {
            val iso = isoSeekBar.progress
            val shutter = shutterSeekBar.progress * 1_000_000L
            val focus = focusSeekBar.progress / 100f
            onCaptureClicked?.invoke(iso, shutter, focus)
        }

        settingsButton.setOnClickListener {
            onSettingsClicked?.invoke()
        }

        manualToggle.setOnCheckedChangeListener { _, isChecked ->
            onManualToggle?.invoke(isChecked)
            toggleManualControls(isChecked)
        }
    }

    // Ustawienie zakresu suwaków ISO
    fun updateSlidersRange(minISO: Int, maxISO: Int) {
        isoSeekBar.max = maxISO - minISO
        isoSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                cameraController.setISO(minISO + progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    // Konfiguracja ręcznych suwaków
    fun setupManualSliders() {
        shutterSeekBar.max = 100
        shutterSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                cameraController.setShutterSpeed(progress * 1_000_000L)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        focusSeekBar.max = 100
        focusSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                cameraController.setFocusDistance(progress / 100f)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    // Ustawienie maksymalnej odległości ogniskowania
    fun setMaxFocusDistance(maxDistance: Float) {
        focusSeekBar.isEnabled = maxDistance > 0f
    }

    // Aktualizacja tekstu ogniskowej
    fun updateZoomText(currentZoom: Double) {
        currentFocalLengthText.text = String.format("Zoom: %.1fx", currentZoom)
    }

    // Ustawienie miniatury ostatniego zdjęcia
    fun updateLastPhoto(uri: android.net.Uri) {
        lastPhotoThumbnail.setImageURI(uri)
    }

    // Przełączanie widoczności ręcznych kontrolek
    private fun toggleManualControls(show: Boolean) {
        val visibility = if (show) View.VISIBLE else View.GONE
        isoSeekBar.visibility = visibility
        shutterSeekBar.visibility = visibility
        focusSeekBar.visibility = visibility
    }

    // Rejestracja callbacka kliknięcia przycisku zdjęcia
    fun setOnCaptureClicked(callback: (iso: Int, shutter: Long, focus: Float) -> Unit) {
        onCaptureClicked = callback
    }

    // Rejestracja callbacka kliknięcia przycisku ustawień
    fun setOnSettingsClicked(callback: () -> Unit) {
        onSettingsClicked = callback
    }

    // Rejestracja callbacka przełącznika manualnego
    fun setOnManualToggle(callback: (Boolean) -> Unit) {
        onManualToggle = callback
    }
}
