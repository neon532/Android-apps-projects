package com.rafalgutkowski.scrabblehelper

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*

// Aktywność ekranu powitalnego aplikacji z obsługą importu danych
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    // Zakres procesów asynchronicznych aktywności
    private val activityScope = CoroutineScope(Dispatchers.Main)

    // Inicjalizacja komponentów i logiki startowej
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Referencja do wizualnego paska postępu
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // Start procedury sprawdzania zasobów i wyboru języka
        activityScope.launch {
            // Referencja do pamięci podręcznej ustawień aplikacji
            val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            // Identyfikator wybranego języka
            val lang = prefs.getString("selected_lang", "pl") ?: "pl"
            // Ustalenie nazwy pliku zasobów na podstawie wyboru
            val fileName = if (lang == "en") "words.txt" else "slowa.txt"

            // Dostęp do instancji bazy danych
            val db = AppDatabase.getDatabase(applicationContext)
            // Narzędzie importu plików tekstowych
            val importer = WordImporter(applicationContext)

            // Weryfikacja liczby rekordów dla wybranego języka w wątku tła
            val count = withContext(Dispatchers.IO) {
                try { db.wordDao().getCount(lang) } catch (e: Exception) { 0 }
            }
            // Flaga konieczności przeprowadzenia pierwszego importu
            val isFirstRun = count == 0

            // Aktywacja paska postępu przy pustym słowniku
            if (isFirstRun) {
                progressBar.visibility = View.VISIBLE
            }

            // Czas trwania animacji zależny od stanu bazy danych
            val duration = if (isFirstRun) 12000L else 2000L

            // Animator wartości paska postępu
            val animation = ObjectAnimator.ofInt(progressBar, "progress", 0, 100)
            animation.duration = duration
            animation.interpolator = DecelerateInterpolator()
            animation.start()

            // Wykonanie importu słownika w wątku roboczym z przekazaniem parametrów
            withContext(Dispatchers.IO) {
                importer.importIfNeeded(fileName, lang)
            }

            // Oczekiwanie na finalizację animacji wizualnej
            while (animation.isRunning) {
                delay(100)
            }

            // Utworzenie intencji przejścia do ekranu głównego aplikacji
            val intent = Intent(this@SplashActivity, MainActivity::class.java)
            startActivity(intent)

            // Zamknięcie ekranu powitalnego
            finish()
        }
    }

    // Zwolnienie zasobów i przerwanie procesów
    override fun onDestroy() {
        super.onDestroy()
        // Kasowanie wszystkich aktywnych zadań asynchronicznych
        activityScope.cancel()
    }
}