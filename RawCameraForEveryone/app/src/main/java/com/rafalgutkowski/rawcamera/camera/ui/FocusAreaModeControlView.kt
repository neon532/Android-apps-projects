package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.constraintlayout.widget.ConstraintLayout
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.enums.FocusAreaMode
import com.rafalgutkowski.rawcamera.camera.managers.FocusAreaModeManager

// Widok kontrolera wyboru trybu ostrości
class FocusAreaModeControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    // Menedżer trybu ostrości
    private val manager = FocusAreaModeManager(context)

    // Spinner wyboru trybu
    private lateinit var spinner: Spinner

    init {
        LayoutInflater.from(context).inflate(R.layout.view_focus_area_mode_control, this, true)

        // Inicjalizacja spinnera
        spinner = findViewById(R.id.focus_area_mode_spinner)

        // Lista trybów jako tekst
        val modes = FocusAreaMode.values()
        val adapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            modes.map { it.name }
        )

        // Layout rozwijanej listy
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Ustawienie domyślnego wyboru
        spinner.setSelection(modes.indexOf(manager.getMode()))

        // Obsługa wyboru trybu
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                manager.setMode(modes[pos])
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }

    // Zmiana aktywności komponentu UI
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        spinner.isEnabled = enabled
        alpha = if (enabled) 1.0f else 0.5f
    }
}
