package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

// KLASA: PRACOWNIK_HARMONOGRAMU_POWIADOMIEŃ
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    // FUNKCJA: WYKONANIE_ZADANIA
    override fun doWork(): Result {
        // OBIEKT: PREFERENCJE_UŻYTKOWNIKA
        val sharedPrefs = applicationContext.getSharedPreferences("RescuePrefs", Context.MODE_PRIVATE)
        // WARTOŚĆ: DATA_INSTALACJI_LUB_KLIKNIĘCIA
        val installTime = sharedPrefs.getLong("support_click_date", 0L)
        // WARTOŚĆ: AKTUALNY_CZAS_SYSTEMOWY
        val currentTime = System.currentTimeMillis()
        // WARTOŚĆ: LIMIT_CZASU_DWUDZIESTU_DNI
        val limitTime = 20L * 24 * 60 * 60 * 1000

        // WARUNEK: WERYFIKACJA_OKRESU_AKTYWNOŚCI
        if (installTime != 0L && (currentTime - installTime < limitTime)) {
            // DZIAŁANIE: WYŚWIETLENIE_POWIADOMIENIA
            showNotification()
            // STATUS: SUKCES_ZADANIA
            return Result.success()
        }
        // STATUS: PORAŻKA_LUB_ZAKOŃCZENIE_CYKLU
        return Result.failure()
    }

    // FUNKCJA: KONFIGURACJA_I_WYSYŁKA_POWIADOMIENIA
    private fun showNotification() {
        // IDENTYFIKATOR: KANAŁ_POWIADOMIEŃ
        val channelId = "DailyReminder"

        // WARUNEK: WERYFIKACJA_WERSJI_SYSTEMU_ANDROID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // OBIEKT: MENEDŻER_POWIADOMIEŃ
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            // OBIEKT: KANAŁ_SYSTEMOWY
            val channel = NotificationChannel(channelId, "Daily Reminder", NotificationManager.IMPORTANCE_DEFAULT)
            // DZIAŁANIE: UTWORZENIE_KANAŁU
            manager.createNotificationChannel(channel)
        }

        // OBIEKT: KONSTRUKTOR_POWIADOMIENIA
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // IKONA: POWIADOMIENIE
            .setContentTitle("Rescue The Ball") // TYTUŁ: WIADOMOŚĆ
            .setContentText("Hello, maybe time to play?") // TREŚĆ: ZACHĘTA
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // PRIORYTET: STANDARDOWY
            .setAutoCancel(true) // STATUS: AUTOMATYCZNE_USUWANIE

        // DZIAŁANIE: DOSTARCZENIE_POWIADOMIENIA
        with(NotificationManagerCompat.from(applicationContext)) {
            notify(1, builder.build())
        }
    }
}