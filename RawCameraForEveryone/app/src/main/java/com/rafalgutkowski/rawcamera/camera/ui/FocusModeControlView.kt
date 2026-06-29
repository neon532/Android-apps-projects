package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import com.rafalgutkowski.rawcamera.camera.managers.FocusModeManager
import com.rafalgutkowski.rawcamera.camera.managers.ModeDependencyController
import com.rafalgutkowski.rawcamera.camera.managers.enums.FocusMode

/**
 * Widok kontrolny trybu ostrości
 * - Wyświetlanie opcji trybów ostrości
 * - Reagowanie na zmianę trybu
 * - Pokazywanie suwaka przy trybie MANUAL
 */
class FocusModeControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    // Obiekt managera trybu ostrości
    private lateinit var manager: FocusModeManager

    // Obiekt kontrolera zależności trybów
    private lateinit var dependencyController: ModeDependencyController

    // Grupa przycisków radiowych
    private val group = RadioGroup(context).apply {
        orientation = RadioGroup.HORIZONTAL
    }

    // Suwak odległości ostrości dla trybu MANUAL
    private val manualFocusSlider = SeekBar(context).apply {
        max = 100 // Zakres ostrości
        progress = 50 // Domyślna wartość
        visibility = GONE
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Wywołanie zmiany odległości ostrości w kontrolerze kamery
                dependencyController.onManualFocusDistanceChanged(progress / 100f)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    /**
     * Metoda inicjalizacyjna
     */
    fun init(manager: FocusModeManager, dependencyController: ModeDependencyController) {
        this.manager = manager
        this.dependencyController = dependencyController

        val modes = FocusMode.values()
        modes.forEach { mode ->
            val btn = RadioButton(context).apply {
                text = mode.name
                isChecked = manager.getMode() == mode
                setOnClickListener {
                    manager.setMode(mode)
                    dependencyController.onFocusModeChanged(mode)
                    updateManualFocusVisibility(mode)
                }
            }
            group.addView(btn)
        }

        removeAllViews()
        addView(group)
        addView(manualFocusSlider)

        updateManualFocusVisibility(manager.getMode())
    }

    /**
     * Metoda aktualizująca widoczność suwaka dla trybu MANUAL
     */
    private fun updateManualFocusVisibility(mode: FocusMode) {
        manualFocusSlider.visibility = if (mode == FocusMode.MANUAL) VISIBLE else GONE
    }
}

cameraController.setFocusMode(selectedMode)

// Dodanie suwaka dla trybu manualnego
private lateinit var focusSlider: SeekBar

fun setupManualFocusUI(cameraController: CameraController) {
    focusSlider = findViewById(R.id.manual_focus_slider)
    focusSlider.max = 100 // reprezentacja 0.0 - 1.0 w %
    focusSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            if (fromUser) {
                val distance = progress / 100f
                cameraController.setManualFocusDistance(distance)
            }
        }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    })
}

Logika (do pliku Kotlin — np. FocusModeControlView.kt)
if (selectedMode == FocusMode.MANUAL) {
    focusSlider.visibility = View.VISIBLE
} else {
    focusSlider.visibility = View.GONE
}

powinien znaleźć się wewnątrz metody updateUI() lub np. listenerze Spinnera w FocusModeControlView.kt, czyli mniej więcej tak:
focusModeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        val selectedMode = FocusMode.values()[position]

        if (selectedMode == FocusMode.MANUAL) {
            manualFocusSlider.visibility = View.VISIBLE
        } else {
            manualFocusSlider.visibility = View.GONE
        }

        manager.setFocusMode(selectedMode)
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {}
}
Efekt końcowy:

🔍 emoji symbolizuje tryb ostrości (czytelne i estetyczne),

Spinner pozwala wybrać tryb (np. AUTO / MANUAL / CONTINUOUS),

SeekBar pojawia się tylko w trybie MANUAL, ukryty w pozostałych,

