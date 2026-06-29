package com.rafalgutkowski.scrabblehelper

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Definicja tabeli bazy danych przechowującej zasoby słownikowe
@Entity(
    tableName = "words",
    // Indeks złożony dla maksymalnej optymalizacji wyszukiwania w ramach wybranego języka
    indices = [Index(value = ["search_key", "lang"])]
)
data class WordEntity(
    // Unikalny identyfikator rekordu z mechanizmem automatycznej inkrementacji
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Oryginalna forma zapisu słowa
    @ColumnInfo(name = "word")
    val word: String,

    // Klucz wyszukiwania utworzony z liter posortowanych alfabetycznie
    @ColumnInfo(name = "search_key")
    val search_key: String,

    // Liczba znaków wchodzących w skład słowa
    @ColumnInfo(name = "length")
    val length: Int,

    // Kod identyfikacyjny języka dla separacji słowników (np. "pl" lub "en")
    @ColumnInfo(name = "lang")
    val lang: String
)