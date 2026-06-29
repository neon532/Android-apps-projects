package com.rafalgutkowski.scrabblehelper

// Model danych reprezentujący pojedynczy wynik wyszukiwania słowa
data class WordResult(
    // Tekstowa reprezentacja wyrazu ze słownika
    val word: String,

    // Identyfikator litery pobranej z planszy (opcjonalny)
    val extraLetter: Char? = null,

    // Wartość punktowa przypisana do słowa
    val points: Int = word.length
)