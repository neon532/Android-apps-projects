package com.rafalgutkowski.scrabblehelper

import com.google.gson.annotations.SerializedName

// Model danych żądania wysyłanego do Formspree
data class FormspreeRequest(
    @SerializedName("_replyto") val email: String,      // Adres email użytkownika
    @SerializedName("Wiadomość") val message: String    // Automatyczna treść wiadomości
)