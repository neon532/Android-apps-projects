package com.rafalgutkowski.rescuetheball // IDENTYFIKATOR: PAKIET_APLIKACJI

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * INTERFEJS: KOMUNIKACJA_Z_SERWEREM_FORMSPREE
 * CEL: DEFINICJA_ZAPYTANIA_POST
 */
interface FormspreeApi {
    // METODA: WYSYŁKA_FORMULARZA_DO_API
    @POST("f/xrbkoqkb")
    suspend fun sendContactForm(@Body request: FormspreeRequest): Response<Unit>
}