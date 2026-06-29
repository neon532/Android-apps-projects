package com.rafalgutkowski.scrabblehelper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import java.util.Locale

// Adres bazowy serwera obsługi formularzy kontaktowych
private const val FORMSPREE_BASE_URL = "https://formspree.io/"

// Główna klasa aktywności zarządzająca interfejsem użytkownika i logiką gry
class MainActivity : AppCompatActivity() {

    // Zmienna sterująca widocznością przycisku wsparcia (1 = widoczny, 0 = ukryty)
    private val HELP_MODE = 1

    // Adapter do obsługi listy wyników wyszukiwania
    private lateinit var adapter: ResultsAdapter
    // Silnik do analizy lingwistycznej i wyszukiwania anagramów
    private lateinit var searcher: WordSearcher
    // Zakres zarządzania procesami asynchronicznymi aktywności
    private val activityScope = CoroutineScope(Dispatchers.Main)
    // Wskaźnik wizualny trwania operacji w tle
    private lateinit var progressBar: ProgressBar
    // Kontener sekcji sugestii wymiany liter
    private lateinit var layoutExchangeSuggestion: LinearLayout
    // Identyfikator wybranej wersji językowej słownika
    private var selectedLang: String = "pl"

    // Nadpisanie bazowego kontekstu dla poprawnej obsługi lokalizacji
    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("app_prefs", MODE_PRIVATE)
        val lang = prefs.getString("selected_lang", "pl") ?: "pl"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    // Inicjalizacja komponentów systemowych i widoków po starcie aplikacji
    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        selectedLang = prefs.getString("selected_lang", "pl") ?: "pl"

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicjalizacja modułu wyszukiwania i paska postępu
        searcher = WordSearcher(this)
        progressBar = findViewById(R.id.searchProgressBar)

        // Powiązanie zmiennej z identyfikatorem w układzie XML
        layoutExchangeSuggestion = findViewById(R.id.layoutExchangeSuggestion)
        // Stan początkowy: całkowite ukrycie sekcji sugestii przed wyszukiwaniem
        layoutExchangeSuggestion.visibility = View.GONE

        // Konfiguracja kanału powiadomień dla systemu Android
        createNotificationChannel()
        // Konfiguracja pól tekstowych stojaka na litery
        setupRackTiles()
        // Konfiguracja pól tekstowych punktów styku na planszy
        setupBoardTiles()
        // Konfiguracja przełącznika motywu wizualnego
        setupThemeSwitch()
        // Inicjalizacja listy wyników w widoku przewijanym
        setupRecyclerView()
        // Konfiguracja przycisku zgłoszeń testera z uwzględnieniem trybu HELP_MODE
        setupTesterButton()

        // Rejestracja zdarzenia kliknięcia dla przycisku wyszukiwania słów
        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            performSearch()
            // Aktywacja widoczności sekcji wymiany po naciśnięciu przycisku
            layoutExchangeSuggestion.visibility = View.VISIBLE
        }

        // Rejestracja zdarzenia kliknięcia dla przycisku czyszczenia pól
        findViewById<Button>(R.id.btnReset).setOnClickListener {
            resetAllTiles()
        }

        // Rejestracja zdarzenia kliknięcia dla przycisku wymiany liter strategicznych
        findViewById<Button>(R.id.btnExchange).setOnClickListener {
            val letters = getLettersFromRack()
            activityScope.launch {
                val indices = searcher.suggestLettersToExchange(letters, selectedLang)
                showExchangeDialog(indices, letters)
            }
        }
    }

    // Kreacja kanału komunikacji dla powiadomień systemowych powyżej Android Oreo
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Tester Reminder"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("tester_channel", name, importance)
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    // Konfiguracja automatycznego przenoszenia fokusu między polami stojaka
    private fun setupRackTiles() {
        val tiles = getRackTilesList()
        tiles[0].requestFocus()
        tiles.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : SimpleTextWatcher {
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && index < tiles.size - 1) tiles[index + 1].requestFocus()
                }
            })
        }
    }

    // Konfiguracja automatycznego przenoszenia fokusu między polami planszy
    private fun setupBoardTiles() {
        val tiles = getBoardTilesList()
        tiles.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : SimpleTextWatcher {
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && index < tiles.size - 1) tiles[index + 1].requestFocus()
                }
            })
        }
    }

    // Metoda zwracająca kolekcję pól tekstowych stojaka gracza
    private fun getRackTilesList(): List<EditText> = listOf(
        findViewById(R.id.tile_1), findViewById(R.id.tile_2), findViewById(R.id.tile_3),
        findViewById(R.id.tile_4), findViewById(R.id.tile_5), findViewById(R.id.tile_6),
        findViewById(R.id.tile_7)
    )

    // Metoda zwracająca kolekcję pól tekstowych planszy do gry
    private fun getBoardTilesList(): List<EditText> = listOf(
        findViewById(R.id.board_1), findViewById(R.id.board_2), findViewById(R.id.board_3),
        findViewById(R.id.board_4), findViewById(R.id.board_5)
    )

    // Agregacja wpisanych znaków ze stojaka do formy tekstowej
    private fun getLettersFromRack(): String {
        val sb = StringBuilder()
        getRackTilesList().forEach { sb.append(it.text.toString()) }
        return sb.toString().uppercase()
    }

    // Agregacja wpisanych znaków z planszy do formy tekstowej
    private fun getLettersFromBoard(): String {
        val sb = StringBuilder()
        getBoardTilesList().forEach { sb.append(it.text.toString()) }
        return sb.toString().uppercase()
    }

    // Procedura czyszczenia zawartości wszystkich pól tekstowych kafelków
    private fun resetAllTiles() {
        (getRackTilesList() + getBoardTilesList()).forEach { it.text.clear() }
        getRackTilesList()[0].requestFocus()
        adapter.updateData(emptyList())
        findViewById<TextView>(R.id.tvExchangeSuggestion).text = ""
        // Ponowne ukrycie sekcji wymiany po zresetowaniu stanu aplikacji
        layoutExchangeSuggestion.visibility = View.GONE
    }

    // Konfiguracja menedżera układu i adaptera dla listy wyników
    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvResults)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ResultsAdapter(emptyList())
        rv.adapter = adapter
    }

    // Zarządzanie logiką zmiany motywu kolorystycznego aplikacji
    private fun setupThemeSwitch() {
        val themeSwitch = findViewById<SwitchMaterial>(R.id.themeSwitch)
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    // Realizacja algorytmu wyszukiwania haseł i aktualizacja widoku wyników
    private fun performSearch() {
        val rack = getLettersFromRack()
        val board = getLettersFromBoard()

        if (rack.length >= 3 || (rack.length + board.length >= 3 && board.isNotEmpty())) {
            progressBar.visibility = View.VISIBLE
            activityScope.launch {
                val smartResults = searcher.findSmartResults(rack, board, selectedLang)
                adapter.updateData(smartResults)

                // Aktualizacja etykiety promptu na podstawie aktualnego języka
                findViewById<TextView>(R.id.tvExchangeLabel).text = getString(R.string.suggestion_prompt)

                // Generowanie strategii wymiany przez silnik wyszukiwania (wsparcie Lang)
                val strategy = searcher.getExchangeStrategy(rack, selectedLang)
                findViewById<TextView>(R.id.tvExchangeSuggestion).text = strategy

                progressBar.visibility = View.GONE
            }
        } else {
            Toast.makeText(this, getString(R.string.toast_min_letters), Toast.LENGTH_SHORT).show()
            // Ukrycie sekcji w przypadku niespełnienia kryteriów wejściowych
            layoutExchangeSuggestion.visibility = View.GONE
        }
    }

    // Zarządzanie widocznością i logiką przycisku sekcji testerskiej na podstawie trybu pomocy
    private fun setupTesterButton() {
        val btnTester = findViewById<Button>(R.id.btnBecomeTester)
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

        // Warunek wyświetlenia: tryb pomocy aktywny oraz brak statusu testera
        if (HELP_MODE == 1 && !prefs.getBoolean("is_tester", false)) {
            btnTester.visibility = View.VISIBLE
        } else {
            btnTester.visibility = View.GONE
        }

        btnTester.setOnClickListener { showTesterDialog(btnTester) }
    }

    // Wyświetlanie pełnoekranowego okna dialogowego zgłoszeń testerskich
    private fun showTesterDialog(mainButton: Button) {
        val dialog = android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.setContentView(R.layout.dialog_tester)

        val etEmail = dialog.findViewById<EditText>(R.id.etTesterEmail)
        val btnSubmit = dialog.findViewById<Button>(R.id.btnSubmitTester)

        dialog.findViewById<ImageButton>(R.id.btnBack).setOnClickListener { dialog.dismiss() }

        btnSubmit.setOnClickListener {
            val email = etEmail.text.toString()
            if (email.contains("@")) {
                sendToFormspree(email)
                scheduleNotifications()
                getSharedPreferences("app_prefs", MODE_PRIVATE).edit().putBoolean("is_tester", true).apply()
                mainButton.visibility = View.GONE
                dialog.dismiss()
            } else {
                Toast.makeText(this, getString(R.string.tester_error_email), Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    // Wysyłka danych formularza do serwera zewnętrznego Formspree (Treść po polsku)
    private fun sendToFormspree(userEmail: String) {
        val retrofit = Retrofit.Builder().baseUrl(FORMSPREE_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()).build()
        val api = retrofit.create(FormspreeApi::class.java)
        // Treść wiadomości zgodnie z wytycznymi
        val messageBody = "Dopisz mnie do listy testerów aplikacji Rescue the ball. Email: $userEmail"

        activityScope.launch(Dispatchers.IO) {
            try {
                val response = api.sendContactForm(FormspreeRequest(userEmail, messageBody))
                withContext(Dispatchers.Main) {
                    val msg = if (response.isSuccessful) getString(R.string.tester_success) else getString(R.string.tester_error_server)
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, getString(R.string.tester_error_conn), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Planowanie codziennych powiadomień przypominających na okres 20 dni
    private fun scheduleNotifications() {
        for (i in 1..20) {
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(i * 24L, TimeUnit.HOURS)
                .addTag("tester_reminder")
                .build()
            WorkManager.getInstance(this).enqueue(request)
        }
    }

    // Prezentacja sugestii wymiany liter w dedykowanym oknie dialogowym
    private fun showExchangeDialog(indices: List<Int>, letters: String) {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(R.layout.dialog_exchange)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val exchangeLetters = indices.map { letters[it] }.joinToString(", ")
        dialog.findViewById<TextView>(R.id.tvExchangeMessage).text =
            getString(R.string.dialog_exchange_msg, indices.size, exchangeLetters)

        dialog.findViewById<Button>(R.id.btnDialogOk).setOnClickListener {
            val tiles = getRackTilesList()
            indices.forEach { tiles[it].text.clear() }
            tiles.firstOrNull { it.text.isEmpty() }?.requestFocus()
            dialog.dismiss()
        }
        dialog.show()
    }

    // Przerwanie aktywnych procesów asynchronicznych podczas cyklu niszczenia aktywności
    override fun onDestroy() {
        super.onDestroy()
        activityScope.cancel()
    }
}

// Interfejs pomocniczy do uproszczenia implementacji nasłuchu zmian tekstowych
interface SimpleTextWatcher : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun afterTextChanged(s: android.text.Editable?) {}
}