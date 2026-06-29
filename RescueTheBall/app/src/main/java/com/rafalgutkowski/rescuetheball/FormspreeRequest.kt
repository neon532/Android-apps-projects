package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import com.google.gson.annotations.SerializedName

/**
 * KLASA_DANYCH: MODEL_ŻĄDANIA_JSON
 * ZADANIE: MAPOWANIE_PÓL_FORMULARZA
 */
data class FormspreeRequest(
    // POLE: ADRES_EMAIL_REPLIKACJI
    @SerializedName("_replyto") val email: String,
    // POLE: TREŚĆ_WIADOMOŚCI_TESTERA
    @SerializedName("Wiadomość") val message: String
)