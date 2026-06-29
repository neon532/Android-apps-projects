package com.rafalgutkowski.scrabblehelper

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter do zarządzania kolekcją wyników w widoku listy RecyclerView
class ResultsAdapter(private var results: List<WordResult>) :
    RecyclerView.Adapter<ResultsAdapter.WordViewHolder>() {

    // Klasa kontenera dla elementów graficznych pojedynczego wiersza listy
    class WordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Pole tekstowe dla znalezionego słowa
        val tvWord: TextView = view.findViewById(R.id.tvWord)
        // Pole tekstowe dla informacji o punktach i literze styku
        val tvPoints: TextView = view.findViewById(R.id.tvPoints)
    }

    // Metoda tworzenia instancji widoku wiersza na podstawie zasobu XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        // Proces pompowania układu graficznego dla elementu listy
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word_row, parent, false)
        return WordViewHolder(view)
    }

    // Metoda wiązania danych modelu z widokami interfejsu użytkownika
    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        // Pobranie obiektu wyniku na podstawie bieżącej pozycji
        val result = results[position]
        // Przypisanie tekstu słowa do odpowiedniego widoku
        holder.tvWord.text = result.word

        // Konstrukcja opisu tekstowego (punkty oraz oznaczenie litery z planszy)
        val info = if (result.extraLetter != null) {
            "${result.points} pkt (Plansza: ${result.extraLetter})"
        } else {
            "${result.points} pkt"
        }
        // Przypisanie przygotowanej informacji do widoku punktacji
        holder.tvPoints.text = info
    }

    // Metoda zwracająca całkowitą liczbę elementów w kolekcji danych (Naprawa błędu składni)
    override fun getItemCount(): Int = results.size

    // Metoda aktualizacji zawartości adaptera i odświeżenia komponentu listy
    fun updateData(newResults: List<WordResult>) {
        // Podmiana referencji do listy wyników
        results = newResults
        // Sygnalizacja zmiany danych dla mechanizmu odświeżania widoku
        notifyDataSetChanged()
    }
}