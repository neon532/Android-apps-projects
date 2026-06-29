package com.rafalgutkowski.rawcamera.ui

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class SettingsDialogManager(private val context: Context) {

    // Wyświetlenie dialogu wyboru języka
    fun showLanguageDialog(onLanguageSelected: (String) -> Unit) {
        val options = arrayOf("PL", "EN") // Lista dostępnych języków

        AlertDialog.Builder(context)
            .setTitle("Wybierz język") // Tytuł dialogu
            .setItems(options) { _, which -> // Obsługa kliknięcia
                val selected = options[which]
                onLanguageSelected(selected)
            }
            .setNegativeButton("Anuluj", null) // Przycisk anulujący
            .show()
    }

    // Wyświetlenie dialogu ustawień ISO
    fun showISOSettingsDialog(
        currentMinISO: Int,
        currentMaxISO: Int,
        onSettingsChanged: (minISO: Int, maxISO: Int) -> Unit
    ) {
        // Utworzenie pola tekstowego dla danych wejściowych
        val input = EditText(context).apply {
            hint = "$currentMinISO - $currentMaxISO" // Podpowiedź z aktualnymi wartościami
            inputType = InputType.TYPE_CLASS_TEXT // Ustawienie typu wejścia
        }

        // Opakowanie pola w layout, by zachować marginesy
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
            addView(input)
        }

        // Budowanie i wyświetlenie dialogu
        AlertDialog.Builder(context)
            .setTitle("Zakres ISO") // Tytuł dialogu
            .setMessage("Podaj minimalne i maksymalne ISO, np. 50-3200") // Opis
            .setView(container) // Ustawienie widoku
            .setPositiveButton("Zapisz") { _, _ ->
                // Walidacja danych wejściowych
                val range = input.text.toString()
                    .split("-")
                    .mapNotNull { it.trim().toIntOrNull() }

                // Przekazanie poprawnych danych do callbacka
                if (range.size == 2 && range[0] < range[1]) {
                    onSettingsChanged(range[0], range[1])
                } else {
                    // Powiadomienie o błędnym formacie
                    Toast.makeText(context, "Nieprawidłowy format zakresu ISO", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Anuluj", null) // Przycisk anulujący
            .show()
    }
}

Dodanie opcji „Resetuj ustawienia” do widoku SettingsDialogManager
📄 Plik: SettingsDialogManager.kt
Dodaj do dialogu przycisk (np. Button, TextView, MaterialButton) o treści:

val resetButton = Button(context).apply {
    text = "Resetuj ustawienia"
    setTextColor(Color.RED)
    setOnClickListener {
        AppPrefsManager.resetAllToDefaults(context)
        Toast.makeText(context, "Ustawienia zresetowane", Toast.LENGTH_SHORT).show()
        // Możesz tu dodać także: restart UI, zamknięcie dialogu, itp.
    }
}
layout.addView(resetButton)


package com.rafalgutkowski.rawcamera.ui.settings

import android.app.AlertDialog
import android.content.Context
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.rafalgutkowski.rawcamera.preferences.AppPrefsManager

object SettingsDialogManager {

    fun show(context: Context) {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        // Nagłówek
        val title = TextView(context).apply {
            text = "Ustawienia aplikacji"
            textSize = 20f
            setPadding(0, 0, 0, 40)
        }

        // Przycisk resetu
        val resetButton = TextView(context).apply {
            text = "🔄 Resetuj ustawienia do domyślnych"
            textSize = 18f
            setTextColor(0xFFFF4444.toInt()) // czerwony
            setOnClickListener {
                AppPrefsManager.resetAllToDefaults(context)
                Toast.makeText(context, "Zresetowano ustawienia", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(resetButton)

        val scrollView = ScrollView(context)
        scrollView.addView(layout)

        AlertDialog.Builder(context)
            .setView(scrollView)
            .setNegativeButton("Zamknij", null)
            .show()
    }
}

