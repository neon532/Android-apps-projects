package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog

/**
 * KOMPONENT: ZARZĄDZANIE_INTERFEJSEM
 * OBIEKT: KOORDYNATOR_DODATKÓW_MENU
 */
class MenuUIManager(private val activity: MainActivity) {

    private var btnHelp: Button? = null // OBIEKT: PRZYCISK_POMOCY
    private var btnInfo: Button? = null // OBIEKT: PRZYCISK_INFORMACJI

    /**
     * FUNKCJA: INICJALIZACJA_PRZYCISKÓW_MENU
     */
    fun setupExtraButtons(container: FrameLayout, helpEnabled: Int) {
        // WARUNEK: WERYFIKACJA_TRYBU_POMOCY
        if (helpEnabled == 1) {
            val isTester = activity.getSharedPreferences("RescuePrefs", android.content.Context.MODE_PRIVATE)
                .getBoolean("is_tester", false)

            // WARUNEK: STATUS_TESTERA_UŻYTKOWNIKA
            if (!isTester) {
                btnHelp = createStyledButton("HELP", Gravity.TOP or Gravity.START)
                container.addView(btnHelp)
                btnHelp?.setOnClickListener {
                    activity.playClickSound() // REAKCJA: DŹWIĘK_KLIKNIĘCIA
                    activity.showTesterDialog(btnHelp!!) // REAKCJA: OKNO_TESTERA
                }
            }
        }

        // KREACJA: PRZYCISK_INFORMACYJNY
        btnInfo = createStyledButton("INFO", Gravity.BOTTOM or Gravity.START)
        container.addView(btnInfo)
        btnInfo?.setOnClickListener {
            activity.playClickSound() // REAKCJA: DŹWIĘK_KLIKNIĘCIA
            showInfoDialog() // REAKCJA: OKNO_INFORMACJI
        }
    }

    /**
     * FUNKCJA: KREACJA_STYLIZOWANEGO_PRZYCISKU
     */
    private fun createStyledButton(label: String, gravityLocation: Int): Button {
        return Button(activity).apply {
            text = label // PARAMETR: TREŚĆ_ETYKIETY
            setTextColor(Color.WHITE) // PARAMETR: KOLOR_TEKSTU

            // KONFIGURACJA: TŁO_PRZEZROCZYSTE
            setBackgroundColor(Color.TRANSPARENT)

            // KONFIGURACJA: STYL_CZCIONKI
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            // EFEKT: CIEŃ_TEKSTU (DLA_CZYTELNOŚCI)
            setShadowLayer(5f, 2f, 2f, Color.BLACK)

            // PARAMETRY: ROZMIAR_I_MARGINESY
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = gravityLocation // PARAMETR: POZYCJA_W_RAMCE
                setMargins(60, 60, 60, 60) // PARAMETR: ODSTĘPY_ZEWNĘTRZNE
            }

            // USUNIĘCIE: SYSTEMOWE_ARTEFAKTY_WIZUALNE
            stateListAnimator = null
            elevation = 0f

            isClickable = true // STATUS: INTERAKCJA_DOTYKOWA
            isFocusable = true // STATUS: MOŻLIWOŚĆ_SKUPIENIA
        }
    }

    /**
     * FUNKCJA: REGULACJA_WIDOCZNOŚCI_ELEMENTÓW
     */
    fun setButtonsVisibility(visible: Boolean) {
        val state = if (visible) View.VISIBLE else View.GONE

        // OBSŁUGA: WIDOCZNOŚĆ_PRZYCISKU_HELP
        btnHelp?.let {
            val isTester = activity.getSharedPreferences("RescuePrefs", android.content.Context.MODE_PRIVATE)
                .getBoolean("is_tester", false)
            it.visibility = if (visible && !isTester) View.VISIBLE else View.GONE
            if (visible) it.bringToFront() // OPERACJA: WARSTWA_NAJWYŻSZA
        }

        // OBSŁUGA: WIDOCZNOŚĆ_PRZYCISKU_INFO
        btnInfo?.let {
            it.visibility = state
            if (visible) it.bringToFront() // OPERACJA: WARSTWA_NAJWYŻSZA
        }
    }

    /**
     * FUNKCJA: GENEROWANIE_OKNA_INFORMACJI
     */
    private fun showInfoDialog() {
        AlertDialog.Builder(activity)
            .setTitle("GAME INFO") // TYTUŁ: NAGŁÓWEK_OKNA
            .setMessage("GOAL:\nRescue the ball by keeping it on the screen using the paddle.\n\n" +
                    "RULES:\n1. Move the paddle with your finger.\n" +
                    "2. Do not let the ball fall down.\n" +
                    "3. Level difficulty increases with score.\n\n" +
                    "GOOD LUCK!") // TREŚĆ: INSTRUKCJA_GRY
            .setPositiveButton("OK") { d, _ -> d.dismiss() } // REAKCJA: PRZYCISK_ZAMKNIĘCIA
            .create()
            .show()
    }
}