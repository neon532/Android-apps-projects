package com.rafalgutkowski.scrabblehelper

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Interfejs obiektu dostępu do danych dla operacji na tabeli słów
@Dao
interface WordDao {

    // Metoda wstawiania kolekcji słów do bazy danych z mechanizmem nadpisywania konfliktów
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<WordEntity>)

    // Zapytanie SQL wyszukujące anagramy na podstawie klucza liter i kodu języka
    @Query("SELECT word FROM words WHERE search_key = :key AND lang = :lang")
    suspend fun findAnagrams(key: String, lang: String): List<String>

    // Zapytanie SQL zliczające rekordy przypisane do konkretnej wersji językowej
    @Query("SELECT COUNT(*) FROM words WHERE lang = :lang")
    suspend fun getCount(lang: String): Int

    // Zapytanie SQL pobierające słowa o zadanej długości dla wybranego języka
    @Query("SELECT word FROM words WHERE length = :len AND lang = :lang")
    suspend fun getWordsByLength(len: Int, lang: String): List<String>

    // Zapytanie SQL weryfikujące obecność słowa w ramach konkretnego języka
    @Query("SELECT EXISTS(SELECT 1 FROM words WHERE word = :word AND lang = :lang LIMIT 1)")
    suspend fun isWordExists(word: String, lang: String): Boolean
}