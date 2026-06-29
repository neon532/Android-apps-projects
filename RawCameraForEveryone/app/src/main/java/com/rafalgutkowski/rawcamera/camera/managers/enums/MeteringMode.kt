// MeteringMode.kt
// Pakiet enumeracji trybów pomiaru światła
package com.rafalgutkowski.rawcamera.enums

// Enumeracja trybów pomiaru światła
enum class MeteringMode {
    // Tryb punktowy – pomiar w centrum pola
    SPOT,

    // Tryb matrycowy – pomiar uśredniony
    MATRIX,

    // Tryb centralnie ważony – pomiar z przewagą środka
    CENTER
}
