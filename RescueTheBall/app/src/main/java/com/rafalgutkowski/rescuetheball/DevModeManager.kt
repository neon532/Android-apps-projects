package com.rafalgutkowski.rescuetheball

import android.util.Log

/**
 * KOMPONENT: MENEDŻER_TRYBU_DEWELOPERSKIEGO
 * OBIEKT: ZARZĄDZANIE_UPRAWNIENIAMI_TESTOWYMI
 */
object DevModeManager {

    // ZMIENNA: STAN_AKTYWNOŚCI_TRYBU
    var isDevModeActive = false

    // ZMIENNA: REJESTR_SEKWENCJI_PRZYCISKÓW
    private val secretCode = mutableListOf<Int>()

    // PARAMETR: DEFINICJA_KODU_DOSTĘPU (0 = CISZEJ, 1 = GŁOŚNIEJ)
    private val TARGET_CODE = listOf(0, 1, 0, 0)

    /**
     * FUNKCJA: REJESTRACJA_ZDARZENIA_KLIKNIĘCIA
     * PARAMETR: KOD_KLAWISZA_FIZYCZNEGO
     */
    fun onVolumeKeyPressed(keyCode: Int): Boolean {
        // INSTRUKCJA: KONWERSJA_SYGNAŁU_WEJŚCIOWEGO
        val input = if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) 0 else 1
        // CZYNNOŚĆ: REJESTRACJA_W_KOLEJCE
        secretCode.add(input)

        // WARUNEK: WERYFIKACJA_ROZMIARU_BUFORA
        if (secretCode.size > TARGET_CODE.size) {
            // CZYNNOŚĆ: USUNIĘCIE_NAJSTARSZEGO_ELEMENTU
            secretCode.removeAt(0)
        }

        // WARUNEK: SPRAWDZENIE_POPRAWNOŚCI_SEKWENCJI
        if (secretCode == TARGET_CODE) {
            // CZYNNOŚĆ: ZMIANA_STANU_LOGICZNEGO
            isDevModeActive = !isDevModeActive
            // CZYNNOŚĆ: CZYSZCZENIE_REJESTRU
            secretCode.clear()
            return true
        }
        return false
    }

    /**
     * FUNKCJA: MODYFIKACJA_PARAMETRÓW_SILNIKA
     * PARAMETR: INSTANCJA_OBIEKTU_GAME_ENGINE
     */
    fun jumpToMaxLevel(engine: GameEngine) {
        // WARUNEK: WERYFIKACJA_UPRAWNIEŃ_DEWELOPERA
        if (isDevModeActive) {
            // INSTRUKCJA: NADPISANIE_WARTOŚCI_POZIOMU
            engine.level = 99
            // INSTRUKCJA: NADPISANIE_WARTOŚCI_PUNKTACJI
            engine.score = 990
            // CZYNNOŚĆ: LOGOWANIE_ZMIANY_PARAMETRÓW
            Log.d("DEV_MODE", "LEVEL_JUMP_EXECUTED")
        }
    }
}