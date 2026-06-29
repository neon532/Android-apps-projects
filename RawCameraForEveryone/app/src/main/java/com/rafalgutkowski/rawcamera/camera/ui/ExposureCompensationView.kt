package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.SeekBar
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.ExposureCompensationManager

// Widok kontrolny kompensacji ekspozycji EV (od -5.0 do +5.0, krok co 0.3)
class ExposureCompensationControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : ConstraintLayout(context, attrs, defStyle) {

    // Odwołanie do menedżera ekspozycji
    private lateinit var manager: ExposureCompensationManager

    // Suwak wyboru EV
    private val seekBar: SeekBar

    // Etykieta z aktualną wartością
    private val label: TextView

    // Zakres: -5.0 do +5.0 → 34 kroków (co 0.3)
    private val minEV = -5.0f
    private val maxEV = 5.0f
    private val step = 0.3f
    private val totalSteps = ((maxEV - minEV) / step).toInt()

    init {
        LayoutInflater.from(context).inflate(R.layout.view_exposure_compensation, this, true)

        seekBar = findViewById(R.id.seekBarExposure)
        label = findViewById(R.id.labelExposure)
    }

    // Inicjalizacja z menedżerem ekspozycji
    fun init(manager: ExposureCompensationManager) {
        this.manager = manager

        seekBar.max = totalSteps
        val initialProgress = ((manager.get() - minEV) / step).toInt()
        seekBar.progress = initialProgress
        updateLabel(manager.get())

        // Obsługa zmiany suwaka
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val ev = minEV + progress * step
                updateLabel(ev)
                manager.set(ev)
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    // Aktualizacja etykiety tekstowej
    private fun updateLabel(ev: Float) {
        label.text = "EV: %.1f".format(ev)
    }

    // Nadpisanie aktywności widoku
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        alpha = if (enabled) 1.0f else 0.3f
        isClickable = enabled
        isFocusable = enabled
        seekBar.isEnabled = enabled
    }
}
