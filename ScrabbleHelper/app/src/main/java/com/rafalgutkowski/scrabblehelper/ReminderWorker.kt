package com.rafalgutkowski.scrabblehelper

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

// Klasa wykonawcza odpowiedzialna za cykliczne powiadomienia przypominające dla testerów
class ReminderWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    // Metoda główna zadania tła
    override fun doWork(): Result {
        // Referencja do bazy preferencji systemowych testera
        val prefs = applicationContext.getSharedPreferences("tester_prefs", Context.MODE_PRIVATE)
        // Pobranie bieżącej wartości licznika dni testów
        val daysTested = prefs.getInt("days_tested", 0)

        // Weryfikacja warunku limitu dwudziestu dni testowania
        if (daysTested < 20) {
            // Inicjalizacja procedury wysyłania powiadomienia
            showNotification()
            // Aktualizacja i zapis stanu licznika dni
            prefs.edit().putInt("days_tested", daysTested + 1).apply()
        }

        // Status pomyślnego zakończenia operacji tła
        return Result.success()
    }

    // Procedura konstrukcji i emisji powiadomienia systemowego
    private fun showNotification() {
        // Identyfikator kanału dystrybucji powiadomień
        val channelId = "tester_reminders"
        // Referencja do systemowego menedżera powiadomień
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Inicjalizacja kanału powiadomień dla wersji systemu Android 8.0 i nowszych
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Definicja parametrów kanału i poziomu priorytetu
            val channel = NotificationChannel(channelId, "Testy aplikacji", NotificationManager.IMPORTANCE_HIGH)
            // Rejestracja kanału w systemie operacyjnym
            notificationManager.createNotificationChannel(channel)
        }

        // Konstrukcja wizualna i tekstowa powiadomienia
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            // Referencja do grafiki ikony powiadomienia
            .setSmallIcon(R.drawable.scrabble_helper_ico)
            // Nagłówek komunikatu przypominającego
            .setContentTitle("Scrabble Helper - Dzień Testu")
            // Treść komunikatu o konieczności sprawdzenia aplikacji
            .setContentText("Pamiętaj o codziennym sprawdzeniu aplikacji! Twój test jest kluczowy.")
            // Priorytet dostarczenia komunikatu do użytkownika
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            // Mechanizm automatycznej utylizacji powiadomienia po kliknięciu
            .setAutoCancel(true)

        // Weryfikacja stanu uprawnień do wyświetlania powiadomień w systemie Android 13+
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            // Emisja finalnego powiadomienia do paska stanu
            notificationManager.notify(1, builder.build())
        }
    }
}