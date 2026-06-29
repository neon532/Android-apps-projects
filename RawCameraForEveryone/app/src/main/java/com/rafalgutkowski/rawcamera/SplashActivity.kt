package com.rafalgutkowski.rawcamera

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class SplashActivity : AppCompatActivity() {

    private val PREFS_NAME = "app_prefs"
    private val KEY_LANGUAGE = "selected_language"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedLang = prefs.getString(KEY_LANGUAGE, null)

        if (savedLang != null) {
            setLocale(savedLang)
            goToMainActivity()
            return
        }

        setContentView(R.layout.activity_splash)

        val btnPolish = findViewById<Button>(R.id.btnPolish)
        val btnEnglish = findViewById<Button>(R.id.btnEnglish)
        val btnStart = findViewById<Button>(R.id.button_start)

        btnPolish.setOnClickListener {
            setLocale("pl")
            saveLanguage(prefs, "pl")
            goToMainActivity()
        }

        btnEnglish.setOnClickListener {
            setLocale("en")
            saveLanguage(prefs, "en")
            goToMainActivity()
        }

        btnStart.setOnClickListener {
            // Jeśli użytkownik kliknie "Start" bez wyboru języka, ustaw domyślnie angielski
            setLocale("en")
            saveLanguage(prefs, "en")
            goToMainActivity()
        }
    }

    private fun saveLanguage(prefs: SharedPreferences, lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
    }

    private fun setLocale(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)

        resources.updateConfiguration(config, resources.displayMetrics)
    }

    private fun goToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
