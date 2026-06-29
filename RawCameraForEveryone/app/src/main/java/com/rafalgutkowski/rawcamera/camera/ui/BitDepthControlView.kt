package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.BitDepthManager
import com.rafalgutkowski.rawcamera.camera.managers.RawPlusManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.BitDepth

// Widok kontrolny głębi bitowej obrazu RAW (12, 14, 16 bitów)
class BitDepthControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    // Obiekt zarządzający głębią bitową
    private lateinit var bitDepthManager: BitDepthManager

    // Obiekt zarządzający stanem RAWPLUS
    private var rawPlusManager: RawPlusManager? = null

    init {
        // Ustawienie orientacji poziomej
        orientation = HORIZONTAL

        // Ustawienie wyśrodkowania elementów
        gravity = Gravity.CENTER
    }

    // Inicjalizacja menedżera głębi bitowej
    fun init(manager: BitDepthManager) {
        bitDepthManager = manager
        renderButtons()
        updateEnabledState()
    }

    // Inicjalizacja zależności od RAWPLUS (opcjonalnie)
    fun setRawPlusManager(manager: RawPlusManager) {
        rawPlusManager = manager
        updateEnabledState()
    }

    // Renderowanie przycisków reprezentujących tryby bitowe
    private fun renderButtons() {
        // Usunięcie poprzednich przycisków
        removeAllViews()

        // Utworzenie przycisku dla każdego trybu bitowego
        for (mode in BitDepth.values()) {
            val button = TextView(context).apply {
                text = mode.name.replace("BIT_", "") + "-bit" // np. "12-bit"
                setPadding(32, 16, 32, 16)

                // Ustawienie tła przycisku
                background = ContextCompat.getDrawable(context, R.drawable.selector_button)

                // Ustawienie koloru tekstu
                setTextColor(ContextCompat.getColor(context, R.color.white))

                // Przypisanie obiektu jako tag
                tag = mode

                // Reakcja na kliknięcie
                setOnClickListener {
                    if (isEnabled && bitDepthManager.isAvailable()) {
                        bitDepthManager.setMode(mode)
                        updateSelected()
                    }
                }
            }

            // Dodanie przycisku do widoku
            addView(button)
        }

        // Podświetlenie aktualnie wybranego trybu
        updateSelected()
    }

    // Podświetlenie aktualnie wybranego trybu
    private fun updateSelected() {
        val currentMode = bitDepthManager.getMode()

        // Iteracja po przyciskach i ustawienie przezroczystości
        for (i in 0 until childCount) {
            val button = getChildAt(i) as TextView
            val mode = button.tag as BitDepth
            button.alpha = if (mode == currentMode) 1.0f else 0.5f
        }
    }

    // Aktualizacja dostępności widoku na podstawie RAWPLUS
    fun updateEnabledState() {
        val enabled = rawPlusManager?.isRawPlusEnabled() == true
        isEnabled = enabled

        // Zmiana przezroczystości całego widoku
        alpha = if (enabled) 1.0f else 0.3f

        // Włączenie lub wyłączenie każdego przycisku
        for (i in 0 until childCount) {
            getChildAt(i).isEnabled = enabled
        }
    }

    // Nadpisanie metody setEnabled dla kontroli ręcznej
    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        alpha = if (enabled) 1.0f else 0.3f
    }
}
