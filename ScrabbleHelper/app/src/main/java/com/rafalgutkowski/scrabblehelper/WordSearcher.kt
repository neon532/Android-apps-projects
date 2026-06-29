package com.rafalgutkowski.scrabblehelper

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Klasa odpowiedzialna za algorytmy wyszukiwania i analizy strategicznej słów w bazie danych
class WordSearcher(private val context: Context) {
    // Referencja do obiektu dostępu do danych (DAO) bazy słów
    private val dao = AppDatabase.getDatabase(context).wordDao()

    // Funkcja główna: Wyszukiwanie słów na podstawie liter gracza i kodu języka
    suspend fun findPossibleWords(userLetters: String, lang: String): List<String> = withContext(Dispatchers.IO) {
        // Normalizacja znaków wejściowych i usunięcie separatorów
        val letters = userLetters.uppercase().filter { it.isLetter() }
        // Weryfikacja minimalnego progu długości ciągu znaków
        if (letters.length < 3) return@withContext emptyList<String>()

        // Przygotowanie ciągu znaków w porządku alfabetycznym
        val sortedInput = letters.toCharArray().sortedArray().joinToString("")
        // Zbiór unikalnych wyników wyszukiwania dla eliminacji powtórzeń
        val results = mutableSetOf<String>()

        // Generowanie wszystkich matematycznych kombinacji podzbiorów znaków
        val combinations = getAllCombinations(sortedInput)

        // Iteracja po wygenerowanych kluczach (Pętla for dla obsługi funkcji suspend)
        for (combo in combinations) {
            val words = dao.findAnagrams(combo, lang)
            results.addAll(words)
        }

        // Ekspedycja listy słów posegregowanej malejąco według liczby znaków
        results.toList().sortedByDescending { it.length }
    }

    // Funkcja strategiczna: Wyszukiwanie z uwzględnieniem liter własnych oraz punktów styku na planszy
    suspend fun findSmartResults(rack: String, board: String, lang: String): List<WordResult> = withContext(Dispatchers.IO) {
        // Kolekcja wynikowa przechowująca obiekty z metadanymi o pochodzeniu litery
        val finalResults = mutableListOf<WordResult>()

        // 1. Analiza słów możliwych do ułożenia wyłącznie z liter na stojaku
        val rackWords = findPossibleWords(rack, lang).map { WordResult(word = it) }
        finalResults.addAll(rackWords)

        // 2. Proces analizy liter dostępnych na planszy jako łączników strategicznych (Naprawa błędu distinct)
        val boardChars = board.uppercase().filter { it.isLetter() }.toCharArray().distinct()

        // Iteracja po unikalnych znakach planszy (Naprawa błędu Suspension functions)
        for (boardChar in boardChars) {
            // Konstrukcja zestawu kombinowanego (litery stojaka + pojedynczy znak z planszy)
            val combined = rack + boardChar
            val found = findPossibleWords(combined, lang)

            // Filtracja wyników wymagająca faktycznego wykorzystania znaku z planszy w słowie
            val filtered = found.filter { it.contains(boardChar, ignoreCase = true) }
                .map { WordResult(word = it, extraLetter = boardChar) }

            // Inkorporacja przefiltrowanych wyników do głównej listy
            finalResults.addAll(filtered)
        }

        // Zwrócenie unikalnych wyników posortowanych według długości wyrazu
        finalResults.distinctBy { it.word }.sortedByDescending { it.word.length }
    }

    // Funkcja doradcza: Kalkulacja potencjalnych korzyści wynikających z wymiany liter (Naprawa tłumaczeń)
    suspend fun getExchangeStrategy(rack: String, lang: String): String = withContext(Dispatchers.IO) {
        // Definicja zbioru liter o niskiej przydatności dla wybranego słownika
        val rare = if (lang == "pl") listOf('V', 'X', 'Q', 'Ź', 'Ć', 'Ń') else listOf('Q', 'Z', 'X', 'J', 'K')
        // Identyfikacja problematycznych znaków w zestawie gracza
        val toExchange = rack.uppercase().filter { it in rare }.take(1)

        // Konstrukcja komunikatu doradczego z wykorzystaniem zasobów językowych (Fix)
        if (toExchange.isNotEmpty()) {
            context.getString(R.string.dialog_exchange_msg_simple, toExchange[0].toString())
        } else {
            context.getString(R.string.label_balanced_letters)
        }
    }

    // Funkcja optymalizacyjna: Wyznaczanie indeksów liter sugerowanych do odrzucenia przez gracza
    suspend fun suggestLettersToExchange(userLetters: String, lang: String): List<Int> = withContext(Dispatchers.IO) {
        // Kontener na indeksy znaków wytypowanych do wymiany
        val indicesToExchange = mutableListOf<Int>()
        val letters = userLetters.uppercase().toCharArray()

        // Symulacja redukcji zestawu w celu znalezienia lepszych kombinacji anagramowych
        for (i in letters.indices) {
            val testSet = letters.toMutableList()
            testSet.removeAt(i)
            val subCombo = testSet.sorted().joinToString("")

            // Weryfikacja istnienia alternatywnych słów dla zredukowanego podzbioru
            if (dao.findAnagrams(subCombo, lang).isNotEmpty()) {
                indicesToExchange.add(i)
                if (indicesToExchange.size >= 2) break
            }
        }

        // Klasyfikacja liter rzadkich jako priorytetowych do wymiany
        val rare = if (lang == "pl") listOf('V', 'X', 'Q', 'Ź', 'Ć', 'Ń') else listOf('Q', 'Z', 'X', 'J', 'K')
        letters.forEachIndexed { index, char ->
            if (char in rare && !indicesToExchange.contains(index)) {
                indicesToExchange.add(index)
            }
        }

        // Selekcja unikalnych indeksów z ograniczeniem do trzech propozycji
        indicesToExchange.distinct().take(3)
    }

    // Funkcja pomocnicza: Matematyczne wyznaczanie wszystkich podzbiorów ciągu wejściowego (maska bitowa)
    private fun getAllCombinations(input: String): Set<String> {
        // Zbiór unikalnych kluczy wyszukiwania dla bazy danych
        val result = mutableSetOf<String>()
        val n = input.length
        // Algorytm maski bitowej do generowania kombinacji potęgowych
        for (i in 0 until (1 shl n)) {
            val combo = StringBuilder()
            for (j in 0 until n) {
                if ((i shr j) and 1 == 1) combo.append(input[j])
            }
            // Walidacja progu minimalnej długości wyrazu dopuszczalnego w grze
            if (combo.length >= 3) {
                result.add(combo.toString().toCharArray().sortedArray().joinToString(""))
            }
        }
        return result
    }
}