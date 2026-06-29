// Widok kontrolki balansu bieli (seekbar + toggle)
// Lokalizacja: com.rafalgutkowski.rawcamera.camera.ui

package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.ToggleButton
import androidx.constraintlayout.widget.ConstraintLayout
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.enums.WhiteBalanceMode
import com.rafalgutkowski.rawcamera.camera.managers.WhiteBalanceManager

class WhiteBalanceControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : ConstraintLayout(context, attrs) {

    // Menedżer balansu bieli
    private val whiteBalanceManager = WhiteBalanceManager(context)

    // Element przełącznika trybu (AUTO / KELVIN)
    private val toggleMode: ToggleButton
    // Suwak wartości Kelvina
    private val kelvinSeekBar: SeekBar
    // Etykieta wartości Kelvina
    private val kelvinLabel: TextView

    // Flaga włączenia komponentu
    private var isComponentEnabled = true

    init {
        // Inflacja layoutu XML
        LayoutInflater.from(context).inflate(R.layout.view_white_balance_control, this, true)

        toggleMode = findViewById(R.id.white_balance_toggle)
        kelvinSeekBar = findViewById(R.id.kelvin_seekbar)
        kelvinLabel = findViewById(R.id.kelvin_label)

        // Tryb początkowy
        val initialMode = whiteBalanceManager.getMode()
        toggleMode.isChecked = initialMode == WhiteBalanceMode.KELVIN
        updateKelvinVisibility(initialMode == WhiteBalanceMode.KELVIN)

        // Obsługa zmiany trybu
        toggleMode.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            val newMode = if (isChecked) WhiteBalanceMode.KELVIN else WhiteBalanceMode.AUTO
            whiteBalanceManager.setMode(newMode)
            updateKelvinVisibility(isChecked)
        }

        // Ustawienia seekbara
        kelvinSeekBar.max = 10000
        kelvinSeekBar.progress = whiteBalanceManager.getKelvin()
        kelvinLabel.text = "${kelvinSeekBar.progress}K"

        // Obsługa zmiany wartości Kelvina
        kelvinSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                whiteBalanceManager.setKelvin(progress)
                kelvinLabel.text = "${progress}K"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    // Aktualizacja widoczności suwaka i etykiety
    private fun updateKelvinVisibility(visible: Boolean) {
        kelvinSeekBar.visibility = if (visible) View.VISIBLE else View.GONE
        kelvinLabel.visibility = if (visible) View.VISIBLE else View.GONE
    }

    // Obsługa stanu włączenia kontrolki
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        isComponentEnabled = enabled
        alpha = if (enabled) 1.0f else 0.5f
        toggleMode.isEnabled = enabled
        kelvinSeekBar.isEnabled = enabled && toggleMode.isChecked
    }
}
