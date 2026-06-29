package com.rafalgutkowski.scrabblehelper

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

// Aktywność odpowiedzialna za wybór wersji językowej i rekonfigurację zasobów aplikacji
class LanguageActivity : AppCompatActivity() {

    // Inicjalizacja komponentów interfejsu użytkownika i weryfikacja stanu zapisu języka
    override fun onCreate(savedInstanceState: Bundle?) {
        // Odczyt pamięci trwałej w poszukiwaniu zapisanego wyboru języka
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedLang = prefs.getString("selected_lang", null)

        // Automatyczne przejście do ekranu ładowania w przypadku istnienia zapisanego wyboru
        if (savedLang != null) {
            startAppWithLanguage(savedLang)
            return
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        // Obsługa kliknięcia w sekcję wyboru języka polskiego
        findViewById<LinearLayout>(R.id.layoutPolish).setOnClickListener {
            startAppWithLanguage("pl")
        }

        // Obsługa kliknięcia w sekcję wyboru języka angielskiego
        findViewById<LinearLayout>(R.id.layoutEnglish).setOnClickListener {
            startAppWithLanguage("en")
        }
    }

    // Metoda aktualizacji ustawień regionalnych i restartu procesu aplikacji (Naprawa ostrzeżenia Deprecation)
    @Suppress("DEPRECATION")
    private fun startAppWithLanguage(lang: String) {
        // Zapis wybranego identyfikatora języka w pamięci trwałej urządzenia
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("selected_lang", lang).apply()

        // Przygotowanie obiektu nowej lokalizacji na podstawie kodu ISO
        val locale = Locale(lang)
        Locale.setDefault(locale)

        // Konstrukcja nowej konfiguracji zasobów systemowych
        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        // Wybór metody aktualizacji zależnie od wersji systemu operacyjnego Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Tworzenie nowego kontekstu konfiguracji dla systemów Android 7.0 i nowszych
            createConfigurationContext(config)
        }

        // Aktualizacja zasobów globalnych dla natychmiastowej widoczności zmian w interfejsie
        resources.updateConfiguration(config, resources.displayMetrics)

        // Przygotowanie intencji restartu aplikacji od ekranu powitalnego Splash
        val intent = Intent(this, SplashActivity::class.java)
        // Definicja flag czyszczenia stosu aktywności dla pełnego odświeżenia zasobów językowych
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        // Uruchomienie procesu przejścia do ekranu ładowania danych
        startActivity(intent)
        // Zamknięcie bieżącej aktywności wyboru języka
        finish()
    }
}