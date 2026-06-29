package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.LeaderboardsClient

// KLASA: POMOCNIK_USŁUG_GOOGLE_PLAY
class PlayGamesHelper(private val activity: MainActivity) {

    // KLIENT: OBSŁUGA_TABEL_WYNIKÓW
    private val leaderboardsClient: LeaderboardsClient by lazy {
        PlayGames.getLeaderboardsClient(activity)
    }

    // IDENTYFIKATOR: TABELA_RANKINGOWA
    private val LEADERBOARD_ID = "CgkIktnguqsLEAIQAQ"

    // REJESTRATOR: WYNIK_AKTYWNOŚCI_INTERFEJSU_GAMES
    private val gamesLauncher: ActivityResultLauncher<android.content.Intent> =
        activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            // OBSŁUGA: REAKCJA_NA_ZAMKNIĘCIE_RANKINGU
        }

    // METODA: WYSYŁKA_WYNIKU_DO_CHMURY
    fun submitScore(score: Int) {
        // DZIAŁANIE: PRZESŁANIE_NATYCHMIASTOWE_Z_NASŁUCHIWACZEM
        leaderboardsClient.submitScoreImmediate(LEADERBOARD_ID, score.toLong())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // LOG: POTWIERDZENIE_SUKCESU
                    Log.d("PlayGames", "Score submitted successfully: $score")
                } else {
                    // LOG: REJESTRACJA_BŁĘDU
                    Log.e("PlayGames", "Failed to submit score", task.exception)
                }
            }
    }

    // METODA: WYŚWIETLENIE_INTERFEJSU_RANKINGU
    fun showLeaderboard() {
        // DZIAŁANIE: POBRANIE_INTENCJI_WIDOKU
        leaderboardsClient.getLeaderboardIntent(LEADERBOARD_ID)
            .addOnSuccessListener { intent ->
                // URUCHOMIENIE: NOWOCZESNY_LAUNCHER_ZAMIAST_DEPRECATED_METHOD
                gamesLauncher.launch(intent)
            }
            .addOnFailureListener { e ->
                // LOG: BŁĄD_POBIERANIA_WIDOKU
                Log.e("PlayGames", "Could not show leaderboard", e)
            }
    }

    // METODA: WERYFIKACJA_STATUSU_UŻYTKOWNIKA
    fun checkAuthentication(onComplete: (Boolean) -> Unit) {
        // DZIAŁANIE: SPRAWDZENIE_LOGOWANIA_PLAY_GAMES
        PlayGames.getGamesSignInClient(activity).isAuthenticated.addOnCompleteListener { task ->
            // WARTOŚĆ: WYNIK_LOGICZNY_AUTENTYKACJI
            val isAuthenticated = task.isSuccessful && task.result.isAuthenticated
            onComplete(isAuthenticated)
        }
    }
}