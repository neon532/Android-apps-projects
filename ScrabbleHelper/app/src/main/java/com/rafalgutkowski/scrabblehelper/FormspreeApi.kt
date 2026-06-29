package com.rafalgutkowski.scrabblehelper

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Interfejs komunikacji z serwerem Formspree
interface FormspreeApi {
    // Metoda wysyłająca formularz pod konkretny identyfikator
    @POST("f/xrbkoqkb")
    suspend fun sendContactForm(@Body request: FormspreeRequest): Response<Unit>
}