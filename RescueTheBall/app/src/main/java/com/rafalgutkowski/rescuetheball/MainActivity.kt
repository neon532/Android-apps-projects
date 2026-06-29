package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Patterns
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.work.*
import com.google.android.gms.games.PlayGamesSdk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * KOMPONENT: AKTYWNOŚĆ_GŁÓWNA
 * OBIEKT: KOORDYNATOR_INTERFEJSU_I_SYSTEMU
 */
class MainActivity : AppCompatActivity() {

    // --- SEKCJA: KONFIGURACJA_WSPARCIA ---
    private val help = 1 // ZMIENNA: TRYB_POMOCY
    private val FORMSPREE_BASE_URL = "https://formspree.io/" // ADRES: BAZA_SERWERA

    // --- SEKCJA: KOMPONENTY_WIDOKU ---
    lateinit var gameView: GameView // WIDOK: POWIERZCHNIA_GRY
    private lateinit var menuLayout: LinearLayout // UKŁAD: KONTENER_MENU
    private lateinit var gameHolder: FrameLayout // RAMKA: POJEMNIK_GRY
    private lateinit var gameUiOverlay: View // WIDOK: NAKŁADKA_INTERFEJSU

    // --- SEKCJA: ELEMENTY_HUD ---
    private lateinit var tvScore: TextView // POLE: WYNIK_PUNKTOWY
    private lateinit var tvLevel: TextView // POLE: NUMER_POZIOMU
    private lateinit var tvLives: TextView // POLE: LICZBA_ŻYĆ
    private lateinit var seekPaddleHeight: SeekBar // SUWAK: WYSOKOŚĆ_PALETKI
    private lateinit var btnSettings: Button // PRZYCISK: USTAWIENIA_OBRYSU
    private lateinit var btnStart: Button // PRZYCISK: ROZPOCZĘCIE_ROZGRYWKI
    private lateinit var btnLeaderboard: Button // PRZYCISK: TABELA_WYNIKÓW
    private lateinit var btnDevJump: Button // PRZYCISK: SKOK_DEWELOPERSKI
    private lateinit var btnHelp: Button // PRZYCISK: POMOC_TESTERA
    private lateinit var btnInfo: Button // PRZYCISK: INFORMACJE

    // --- SEKCJA: ANIMACJE_I_NARZĘDZIA ---
    private var pulseAnim: Animation? = null // ANIMACJA: EFEKT_PULSU
    private lateinit var playGamesHelper: PlayGamesHelper // NARZĘDZIE: USŁUGI_GOOGLE
    private lateinit var imageGenerator: ImageGenerator // GENERATOR: GRAFIKA_UDOSTĘPNIANIA

    // --- SEKCJA: STAN_LOGICZNY ---
    @Volatile var gameActive = false // STATUS: AKTYWNOŚĆ_ROZGRYWKI
    private var isFirstStart = true // STATUS: PIERWSZE_URUCHOMIENIE
    private var isReturningFromBackground = false // STATUS: POWRÓT_Z_TŁA

    // --- SEKCJA: PARAMETRY_WIZUALNE ---
    private var strokeRGB = Color.WHITE // KOLOR: OBRYS_RGB
    private var strokeAlpha = 255 // WARTOŚĆ: PRZEZROCZYSTOŚĆ
    private var buttonShapeIndex = 0 // INDEKS: KSZTAŁT_ELEMENTU

    // --- SEKCJA: SYSTEM_AUDIO ---
    private var soundPool: SoundPool? = null // PULA: ZASOBY_DŹWIĘKOWE
    private var clickSoundId: Int = 0 // IDENTYFIKATOR: DŹWIĘK_KLIKNIĘCIA

    /**
     * FUNKCJA: INICJALIZACJA_AKTYWNOŚCI
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen() // START: EKRAN_POWITALNY
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) // BLOKADA: WYGASZANIE_EKRANU
        setTheme(R.style.Theme_RescueTheBall) // STYL: MOTYW_GRAFICZNY
        PlayGamesSdk.initialize(this) // START: SDK_GIER
        playGamesHelper = PlayGamesHelper(this) // KREACJA: POMOCNIK_GOOGLE
        imageGenerator = ImageGenerator(this) // KREACJA: GENERATOR_OBRAZÓW
        initSoundPool() // START: SYSTEM_AUDIO
        pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse) // ŁADOWANIE: ANIMACJA
        setupMenu() // KONFIGURACJA: INTERFEJS_MENU
        loadButtonSettings() // ODCZYT: KONFIGURACJA_WIZUALNA

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { // OBSŁUGA: PRZYCISK_WSTECZ
                if (::menuLayout.isInitialized && menuLayout.visibility == View.GONE) {
                    showMenu() // POWRÓT: WIDOK_MENU
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed() // WYJŚCIE: ZAMKNIĘCIE
                }
            }
        })

        Handler(Looper.getMainLooper()).post { showSplashScreenTemporarily(3000) } // CZAS: EKRAN_POWITALNY
    }

    /**
     * FUNKCJA: KONFIGURACJA_MENU_GŁÓWNEGO
     */
    private fun setupMenu() {
        setContentView(R.layout.activity_main) // UKŁAD: WIDOK_GŁÓWNY
        menuLayout = findViewById(R.id.menu_layout) // PRZYPISANIE: KONTENER_MENU
        gameHolder = findViewById(R.id.game_holder) // PRZYPISANIE: POJEMNIK_GRY
        gameUiOverlay = findViewById(R.id.game_ui_overlay) // PRZYPISANIE: HUD_GRY
        tvScore = findViewById(R.id.tv_score) // PRZYPISANIE: TEKST_PUNKTÓW
        tvLevel = findViewById(R.id.tv_level) // PRZYPISANIE: TEKST_POZIOMU
        tvLives = findViewById(R.id.tv_lives) // PRZYPISANIE: TEKST_ŻYĆ
        seekPaddleHeight = findViewById(R.id.seek_paddle_height) // PRZYPISANIE: SUWAK
        btnSettings = findViewById(R.id.btn_config_stroke) // PRZYPISANIE: PRZYCISK_OBRYSU
        btnStart = findViewById(R.id.btn_start) // PRZYPISANIE: PRZYCISK_STARTU
        btnLeaderboard = findViewById(R.id.btn_leaderboard) // PRZYPISANIE: PRZYCISK_RANKINGU
        btnDevJump = findViewById(R.id.btnDevJump) // PRZYPISANIE: PRZYCISK_SKOKU
        btnHelp = findViewById(R.id.btnHelpSupport) // PRZYPISANIE: PRZYCISK_HELP
        btnInfo = findViewById(R.id.btnInfo) // PRZYPISANIE: PRZYCISK_INFO

        gameView = GameView(this, this) // KREACJA: OBIEKT_WIDOKU_GRY
        gameView.currentShapeIndex = buttonShapeIndex // PARAMETR: KSZTAŁT
        gameHolder.addView(gameView, 0) // DODANIE: WARSTWA_GRY
        gameView.resume() // START: WĄTEK_GRY

        seekPaddleHeight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) { // REAKCJA: ZMIANA_WYSOKOŚCI
                    gameView.updatePaddleHeight(progress)
                    for (i in 0 until menuLayout.childCount) {
                        val child = menuLayout.getChildAt(i)
                        if (child.id != R.id.seek_paddle_height) child.visibility = View.INVISIBLE
                    }
                    menuLayout.setBackgroundColor(Color.TRANSPARENT) // TŁO: PRZEZROCZYSTOŚĆ
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { btnStart.clearAnimation() } // STOP: ANIMACJA
            override fun onStopTrackingTouch(seekBar: SeekBar?) { // POWRÓT: WIDOCZNOŚĆ_ELEMENTÓW
                for (i in 0 until menuLayout.childCount) {
                    val child = menuLayout.getChildAt(i)
                    child.visibility = if (child.id == R.id.btnDevJump && !DevModeManager.isDevModeActive) View.GONE else View.VISIBLE
                    child.alpha = 1.0f
                }
                menuLayout.setBackgroundColor(Color.parseColor("#E60A0E14")) // TŁO: KOLOR_MENU
                startStartButtonAnimation() // START: PULSOWANIE
            }
        })

        btnStart.setOnClickListener { playClickSound(); startGame() } // KLIK: START
        btnSettings.setOnClickListener { // KLIK: USTAWIENIA
            playClickSound()
            val dialog = ButtonSettingsDialog(gameView.btnRadius, getStrokeColor(), buttonShapeIndex) { size, color, shapeIndex ->
                gameView.btnRadius = size; strokeRGB = color; strokeAlpha = Color.alpha(color)
                buttonShapeIndex = shapeIndex; gameView.currentShapeIndex = shapeIndex
                saveButtonSettings(size, color, shapeIndex) // ZAPIS: KONFIGURACJA
            }
            dialog.show(supportFragmentManager, "buttonSettings")
        }
        btnLeaderboard.setOnClickListener { playClickSound(); playGamesHelper.showLeaderboard() } // KLIK: RANKING
        btnInfo.setOnClickListener { playClickSound(); showInfoDialog() } // KLIK: INFORMACJE
        btnHelp.setOnClickListener { playClickSound(); showTesterDialog(btnHelp) } // KLIK: POMOC
    }

    /**
     * FUNKCJA: KONFIGURACJA_WIDOCZNOŚCI_PRZYCISKÓW_DODATKOWYCH
     */
    private fun setupExtraButtons() {
        val isTester = getSharedPreferences("RescuePrefs", MODE_PRIVATE).getBoolean("is_tester", false)
        // LOGIKA: PRZYCISK_HELP_WIDOCZNY_TYLKO_DLA_NIE_TESTERÓW
        btnHelp.visibility = if (help == 1 && !isTester) View.VISIBLE else View.GONE
        // LOGIKA: PRZYCISK_INFO_ZAWSZE_WIDOCZNY_W_MENU
        btnInfo.visibility = View.VISIBLE
    }

    /**
     * FUNKCJA: DIALOG_TESTERA_I_REGULAMIN
     */
    fun showTesterDialog(mainButton: Button) {
        val dialog = android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen) // KREACJA: OKNO_DIALOGOWE
        dialog.setContentView(R.layout.dialog_tester) // UKŁAD: WNĘTRZE_DIALOGU

        val tvDisclaimer = dialog.findViewById<TextView>(R.id.tvTesterRules) // PRZYPISANIE: REGULAMIN
        val etEmail = dialog.findViewById<EditText>(R.id.etTesterEmail) // PRZYPISANIE: POLE_EMAIL
        val btnSubmit = dialog.findViewById<Button>(R.id.btnSubmitTester) // PRZYPISANIE: PRZYCISK_WYŚLIJ
        val btnBackInDialog = dialog.findViewById<ImageButton>(R.id.btnBack) // PRZYPISANIE: PRZYCISK_COFNIJ

        val bodyText = getString(R.string.tester_dialog_body) // TREŚĆ: REGULAMIN_TESTÓW
        tvDisclaimer.text = android.text.Html.fromHtml(bodyText, android.text.Html.FROM_HTML_MODE_LEGACY) // FORMATOWANIE: HTML
        btnSubmit.text = getString(R.string.btn_accept_send) // TREŚĆ: PRZYCISK_AKCEPTACJI

        btnBackInDialog.setOnClickListener { playClickSound(); dialog.dismiss() } // AKCJA: POWRÓT
        btnSubmit.setOnClickListener { // AKCJA: WERYFIKACJA_I_WYSYŁKA
            val email = etEmail.text.toString().trim()
            if (Patterns.EMAIL_ADDRESS.matcher(email).matches() && email.endsWith("@gmail.com")) {
                sendToFormspree(email, mainButton, dialog) // START: PROCES_WYSYŁKI
            } else {
                Toast.makeText(this, "Valid @gmail.com required", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show() // WYŚWIETLENIE: DIALOG_TESTERA
    }

    /**
     * FUNKCJA: WYSYŁKA_ZGŁOSZENIA
     */
    private fun sendToFormspree(userEmail: String, mainButton: Button, dialog: android.app.Dialog) {
        val retrofit = Retrofit.Builder().baseUrl(FORMSPREE_BASE_URL) // KONSTRUKTOR: RETROFIT
            .addConverterFactory(GsonConverterFactory.create()).build()
        val api = retrofit.create(FormspreeApi::class.java) // KREACJA: SERWIS_API

        val appName = getString(R.string.app_name) // POBRANIE: NAZWA_APLIKACJI
        val messageBody = "Application: $appName\nTester Email: $userEmail\nStatus: New Closed Test Participant Request"

        val request = FormspreeRequest(userEmail, messageBody) // OBIEKT: DANE_ZGŁOSZENIA

        lifecycleScope.launch(Dispatchers.IO) { // WĄTEK: OPERACJA_SIECIOWA
            try {
                val response = api.sendContactForm(request) // TRANSMISJA: WYSYŁKA_DANYCH
                withContext(Dispatchers.Main) { // WĄTEK: AKTUALIZACJA_UI
                    if (response.isSuccessful) {
                        Toast.makeText(this@MainActivity, "Application sent for $appName!", Toast.LENGTH_LONG).show()
                        getSharedPreferences("RescuePrefs", MODE_PRIVATE).edit().putBoolean("is_tester", true).apply()
                        mainButton.visibility = View.GONE // UKRYCIE: PRZYCISK_POMOCY
                        dialog.dismiss() // KONIEC: OKNO_DIALOGOWE
                        scheduleDailyNotifications() // START: HARMONOGRAM_REMINDER
                    } else {
                        Toast.makeText(this@MainActivity, "Server error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Connection failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * FUNKCJA: DIALOG_INFORMACYJNY
     */
    private fun showInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.game_info_title)) // POBRANIE: TYTUŁ_Z_ZASOBÓW
            .setMessage(getString(R.string.game_info_content)) // POBRANIE: TREŚĆ_Z_ZASOBÓW
            .setPositiveButton("OK") { d, _ ->
                playClickSound() // REAKCJA: DŹWIĘK_KLIKNIĘCIA
                d.dismiss() // AKCJA: ZAMKNIĘCIE_OKNA
            }
            .show() // WYŚWIETLENIE: KOMUNIKAT_SYSTEMOWY
    }

    /**
     * FUNKCJA: HARMONOGRAM_POWIADOMIEŃ
     */
    private fun scheduleDailyNotifications() {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS) // KONSTRUKTOR: ZADANIE_OKRESOWE
            .setInitialDelay(12, TimeUnit.HOURS).addTag("daily_reminder").build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("daily_reminder", ExistingPeriodicWorkPolicy.KEEP, request) // KOLEJKA: WORK_MANAGER
    }

    /**
     * FUNKCJA: OBSŁUGA_KLAWISZY_GŁOŚNOŚCI (DEV_MODE)
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) { // DETEKCJA: KLAWISZE_DŹWIĘKU
            if (DevModeManager.onVolumeKeyPressed(keyCode)) { // WERYFIKACJA: SEKWENCJA_KODU
                val status = if (DevModeManager.isDevModeActive) "ACTIVATED" else "DEACTIVATED"
                Toast.makeText(this, "DEV MODE $status", Toast.LENGTH_SHORT).show()
                if (menuLayout.visibility == View.VISIBLE) showMenu() // ODŚWIEŻENIE: WIDOK_MENU
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * FUNKCJA: EKRAN_POWITALNY_CZASOWY
     */
    private fun showSplashScreenTemporarily(duration: Long) {
        runOnUiThread {
            gameActive = false
            if (::menuLayout.isInitialized) menuLayout.visibility = View.GONE
            btnHelp.visibility = View.GONE
            btnInfo.visibility = View.GONE

            val splashView = layoutInflater.inflate(R.layout.splash_screen, null)
            gameHolder.addView(splashView)

            Handler(Looper.getMainLooper()).postDelayed({
                gameHolder.removeView(splashView)
                showMenu() // POWRÓT: MENU_GŁÓWNE
            }, duration)
        }
    }

    /**
     * FUNKCJA: ROZPOCZĘCIE_GRY
     */
    fun startGame() {
        runOnUiThread {
            gameActive = true
            btnStart.clearAnimation()
            menuLayout.visibility = View.GONE
            gameUiOverlay.visibility = View.VISIBLE
            btnHelp.visibility = View.GONE // UKRYCIE_POMOCY_W_GRZE
            btnInfo.visibility = View.GONE // UKRYCIE_INFO_W_GRZE

            if (isFirstStart) {
                gameView.engine.reset()
                isFirstStart = false
            }
        }
    }

    /**
     * FUNKCJA: POWRÓT_DO_MENU
     */
    fun showMenu() {
        runOnUiThread { // ZMIANA: STAN_INTERFEJSU
            gameActive = false
            menuLayout.visibility = View.VISIBLE // POKAZANIE: UKŁAD_MENU
            gameUiOverlay.visibility = View.GONE // UKRYCIE: HUD_GRY

            setupExtraButtons() // AKTUALIZACJA: WIDOCZNOŚĆ_INFO_I_HELP

            btnDevJump.visibility = if (DevModeManager.isDevModeActive) View.VISIBLE else View.GONE // WIDOK: PRZYCISK_SKOKU
            if (DevModeManager.isDevModeActive) { // AKCJA: FUNKCJA_DEWELOPERSKA
                btnDevJump.setOnClickListener {
                    DevModeManager.jumpToMaxLevel(gameView.engine)
                    Toast.makeText(this, "JUMP TO LEVEL 99", Toast.LENGTH_SHORT).show()
                    startGame()
                }
            }
            menuLayout.setBackgroundColor(Color.parseColor("#E60A0E14")) // KOLOR: TŁO_MENU
            startStartButtonAnimation() // START: EFEKT_WIZUALNY
        }
    }

    /**
     * FUNKCJA: AKTUALIZACJA_HUD
     */
    fun updateXML_UI(score: Int, level: Int, lives: Int) {
        runOnUiThread { // AKTUALIZACJA: ELEMENTY_TEKSTOWE
            if (::tvScore.isInitialized) tvScore.text = "Score: $score"
            if (::tvLevel.isInitialized) tvLevel.text = "Level: $level"
            if (::tvLives.isInitialized) tvLives.text = "Lives: $lives"
        }
    }

    /**
     * FUNKCJA: KONIEC_GRY
     */
    fun gameOver(finalScore: Int) {
        if (!DevModeManager.isDevModeActive) playGamesHelper.submitScore(finalScore) // WYSYŁKA: WYNIK_GOOGLE
        runOnUiThread { // KOMUNIKAT: KONIEC_ROZGRYWKI
            gameActive = false
            val isVictory = gameView.engine.level >= 100
            val builder = AlertDialog.Builder(this) // KREACJA: DIALOG_KOŃCOWY
            builder.setTitle(if (isVictory) "CONGRATULATIONS!" else "GAME OVER")
            builder.setMessage("Score: $finalScore").setCancelable(false)
            builder.setPositiveButton("SHARE") { _, _ -> playClickSound(); shareGameResult(finalScore); showMenu() }
            builder.setNegativeButton("RETRY") { _, _ -> playClickSound(); isFirstStart = true; startGame() }
            builder.setNeutralButton("MENU") { _, _ -> playClickSound(); showMenu() }
            builder.show() // WYŚWIETLENIE: OKNO_WYNIKU
        }
    }

    /**
     * FUNKCJA: UDOSTĘPNIANIE_WYNIKU
     */
    private fun shareGameResult(score: Int) {
        val bitmap = if (gameView.engine.level >= 100) imageGenerator.createLegendaryShareImage(score) else imageGenerator.createShareImage(score) // GEN: OBRAZ_WYNIKU
        val uri = saveBitmapToExternalStorage(bitmap) // ZAPIS: PLIK_TYMCZASOWY
        if (uri != null) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply { // KREACJA: INTENCJA_SYSTEMOWA
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "My score: $score in Rescue The Ball!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Score")) // WYBÓR: APLIKACJA_UDOSTĘPNIANIA
        }
    }

    /**
     * FUNKCJA: ZAPIS_OBRAZU
     */
    private fun saveBitmapToExternalStorage(bitmap: Bitmap): Uri? {
        val filename = "RTB_${System.currentTimeMillis()}.jpg" // NAZWA: PLIK_ZAPISU
        val contentValues = ContentValues().apply { // DANE: PARAMETRY_MEDIASTORE
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/RescueTheBall")
        }
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) // INSERT: BAZA_DANYCH_MEDIA
        uri?.let { contentResolver.openOutputStream(it).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out!!) } } // KOMPRESJA: ZAPIS_BITMAPY
        return uri
    }

    /**
     * FUNKCJA: ANIMACJA_PRZYCISKU_START
     */
    private fun startStartButtonAnimation() {
        if (::btnStart.isInitialized && menuLayout.visibility == View.VISIBLE) { // WARUNEK: WIDOCZNOŚĆ_PRZYCISKU
            btnStart.clearAnimation(); btnStart.startAnimation(pulseAnim) // START: ANIMATOR
        }
    }

    /**
     * FUNKCJA: ZAPIS_USTAWIEN_PRZYCISKU
     */
    private fun saveButtonSettings(size: Float, color: Int, shapeIndex: Int) {
        getSharedPreferences("GameConfig", MODE_PRIVATE).edit().apply { // EDYCJA: PREFERENCJE_GRY
            putFloat("btn_size", size); putInt("btn_color", color); putInt("btn_shape", shapeIndex); apply()
        }
    }

    /**
     * FUNKCJA: ODCZYT_USTAWIEN_PRZYCISKU
     */
    private fun loadButtonSettings() {
        val prefs = getSharedPreferences("GameConfig", MODE_PRIVATE) // DOSTĘP: USTAWIENIA_GRY
        strokeRGB = prefs.getInt("btn_color", Color.WHITE); buttonShapeIndex = prefs.getInt("btn_shape", 0); strokeAlpha = Color.alpha(strokeRGB) // PRZYPISANIE: DANE
        if (::gameView.isInitialized) { gameView.btnRadius = prefs.getFloat("btn_size", 130f); gameView.currentShapeIndex = buttonShapeIndex } // APLIKACJA: PARAMETRY
    }

    fun getStrokeColor(): Int = Color.argb(strokeAlpha, Color.red(strokeRGB), Color.green(strokeRGB), Color.blue(strokeRGB)) // GENERACJA: KOLOR_OBRYSU

    override fun onRestart() { super.onRestart(); isReturningFromBackground = true } // STATUS: PONOWNE_URUCHOMIENIE
    override fun onResume() { // AKCJA: WZNOWIENIE_AKTYWNOŚCI
        super.onResume()
        if (::gameView.isInitialized) gameView.resume()
        if (isReturningFromBackground) { showSplashScreenTemporarily(1500); isReturningFromBackground = false }
    }
    override fun onPause() { super.onPause(); if (::gameView.isInitialized) gameView.pause() } // AKCJA: WSTRZYMANIE_AKTYWNOŚCI
    override fun onDestroy() { super.onDestroy(); soundPool?.release(); soundPool = null } // AKCJA: ZWOLNIENIE_ZASOBÓW

    /**
     * FUNKCJA: INICJALIZACJA_DŹWIĘKÓW
     */
    private fun initSoundPool() {
        val attr = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build() // KONFIGURACJA: ATRYBUTY_AUDIO
        soundPool = SoundPool.Builder().setMaxStreams(10).setAudioAttributes(attr).build() // KREACJA: OBIEKT_SOUNDPOOL
        clickSoundId = soundPool?.load(this, R.raw.click, 1) ?: 0 // ŁADOWANIE: PLIK_DŹWIĘKOWY
    }

    fun playClickSound() { if (clickSoundId != 0) soundPool?.play(clickSoundId, 1f, 1f, 1, 0, 1f) } // ODTWARZANIE: DŹWIĘK_KLIKU
}