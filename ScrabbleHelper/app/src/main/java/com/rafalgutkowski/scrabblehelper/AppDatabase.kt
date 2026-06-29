package com.rafalgutkowski.scrabblehelper

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Konfiguracja bazy danych Room dla encji słów
@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Metoda abstrakcyjna zwracająca interfejs dostępu do danych DAO
    abstract fun wordDao(): WordDao

    // Obiekt towarzyszący zarządający unikalną instancją bazy danych
    companion object {
        // Instancja bazy danych zabezpieczona przed optymalizacją procesora
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Funkcja dostępu do instancji bazy danych (wzorzec Singleton)
        fun getDatabase(context: Context): AppDatabase {
            // Weryfikacja istnienia instancji i blokada synchronizacyjna
            return INSTANCE ?: synchronized(this) {
                // Konstrukcja nowej bazy danych o nazwie "scrabble_db"
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scrabble_db"
                ).build()
                // Przypisanie utworzonej instancji do zmiennej statycznej
                INSTANCE = instance
                // Zwrócenie obiektu bazy danych
                instance
            }
        }
    }
}