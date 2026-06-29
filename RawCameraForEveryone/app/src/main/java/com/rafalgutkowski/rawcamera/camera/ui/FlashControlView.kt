package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.constraintlayout.widget.ConstraintLayout
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.enums.FlashMode
import com.rafalgutkowski.rawcamera.camera.managers.FlashModeManager

// Widok kontrolki zmiany trybu lampy błyskowej
class FlashControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    // Menedżer trybu błysku
    private val flashModeManager = FlashModeManager(context)

    // Spinner z wyborem trybów
    private val spinner: Spinner

    // Flaga aktywności komponentu UI
    private var isComponentEnabled = true

    init {
        // Inflacja layoutu
        LayoutInflater.from(context).inflate(R.layout.view_flash_control, this, true)
        spinner = findViewById(R.id.flash_mode_spinner)

        // Wypełnienie spinnera trybami
        val modes = FlashMode.values()
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, modes.map { it.name })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Ustawienie domyślnego wyboru
        val currentMode = flashModeManager.mode
        spinner.setSelection(modes.indexOf(currentMode))

        // Obsługa wyboru
        spinner.setOnItemSelectedListener { _, _, position, _ ->
            if (!isComponentEnabled) return@setOnItemSelectedListener
            val selectedMode = modes[position]
            flashModeManager.setMode(selectedMode)
        }
    }

    // Włączenie/wyłączenie komponentu UI
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        isComponentEnabled = enabled
        alpha = if (enabled) 1.0f else 0.5f
        spinner.isEnabled = enabled
    }

    // Ułatwienie dla przypisania OnItemSelectedListener
    private fun Spinner.setOnItemSelectedListener(onChange: (parent: Spinner, view: android.view.View?, position: Int, id: Long) -> Unit) {
        this.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                onChange(this@setOnItemSelectedListener, view, position, id)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }
}