package com.rafalgutkowski.scrabblehelper

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Klasa odpowiedzialna za proces migracji danych z plików tekstowych do bazy Room
class WordImporter(private val context: Context) {

    // Metoda importująca zasoby słownikowe na podstawie nazwy pliku i identyfikatora języka
    suspend fun importIfNeeded(fileName: String, lang: String) = withContext(Dispatchers.IO) {
        // Instancja bazy danych SQLite
        val db = AppDatabase.getDatabase(context)
        // Obiekt dostępu do danych (DAO)
        val dao = db.wordDao()

        // Weryfikacja obecności rekordów dla konkretnego języka w celu uniknięcia duplikacji
        if (dao.getCount(lang) > 0) return@withContext

        // Otwarcie strumienia danych ze wskazanego pliku w folderze assets
        val inputStream = context.assets.open(fileName)
        // Inicjalizacja czytnika buforowanego treści pliku
        val reader = inputStream.bufferedReader()
        // Kolekcja tymczasowa do gromadzenia obiektów przed zapisem grupowym
        val batch = mutableListOf<WordEntity>()

        // Proces sekwencyjnego odczytu linii pliku tekstowego
        reader.useLines { lines ->
            lines.forEach { line ->
                // Normalizacja tekstu i usunięcie znaków niedrukowalnych
                val word = line.trim().uppercase()
                // Warunek minimalnej długości słowa (3 znaki)
                if (word.length >= 3) {
                    // Generowanie klucza wyszukiwania poprzez sortowanie znaków wyrazu
                    val sortedKey = word.toCharArray().sortedArray().joinToString("")
                    // Tworzenie obiektu encji bazy danych z przypisaniem języka
                    batch.add(WordEntity(
                        word = word,
                        search_key = sortedKey,
                        length = word.length,
                        lang = lang
                    ))
                }

                // Grupowe wstawianie rekordów po osiągnięciu limitu wielkości paczki
                if (batch.size >= 5000) {
                    // Realizacja zapisu w ramach transakcji obsługującej koprocedury
                    db.withTransaction {
                        dao.insertAll(batch)
                    }
                    // Resetowanie kolekcji tymczasowej po udanym zapisie
                    batch.clear()
                }
            }
        }

        // Finalizacja zapisu ostatnich rekordów pozostałych w liście
        if (batch.isNotEmpty()) {
            // Wykonanie końcowej transakcji koproceduralnej
            db.withTransaction {
                dao.insertAll(batch)
            }
        }
    }
}