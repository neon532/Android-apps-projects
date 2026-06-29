package com.rafalgutkowski.rawcamera.util

import android.content.Context

/**
 * Menedżer poziomów zoomu (ogniskowych cyfrowych) przypisanych do kamer.
 * Obsługa pamięci podręcznej i trwałej (SharedPreferences).
 */
object ZoomLevelManager {

    // Mapa ogniskowych: ID kamery → lista ogniskowych (mm)
    private val zoomLevels: MutableMap<String, MutableList<Double>> = mutableMapOf()

    // Menedżer preferencji aplikacji
    private lateinit var prefsManager: AppPrefsManager

    /**
     * Inicjalizacja menedżera zoomów.
     * @param context Kontekst aplikacji
     */
    fun init(context: Context) {
        prefsManager = AppPrefsManager(context) // Inicjalizacja menedżera preferencji
        loadZooms(context)                     // Wczytanie danych z pamięci trwałej
    }

    /**
     * Lista ogniskowych dla danej kamery.
     * @param cameraId ID kamery
     * @return Lista ogniskowych (mm)
     */
    fun getZoomsForCamera(cameraId: String): List<Double> {
        return zoomLevels.getOrPut(cameraId) {
            prefsManager.getSavedZoomLevels(cameraId).toMutableList()
        }
    }

    /**
     * Dodanie ogniskowej dla kamery.
     * @param cameraId ID kamery
     * @param zoomMm Ogniskowa w mm
     */
    fun addZoomLevel(cameraId: String, zoomMm: Double) {
        val zooms = getZoomsForCamera(cameraId).toMutableList()
        if (!zooms.contains(zoomMm) && zooms.size < 2) { // Limit: maks. 2 ogniskowe
            zooms.add(zoomMm)                            // Dodanie ogniskowej
            zoomLevels[cameraId] = zooms                 // Aktualizacja cache
            prefsManager.saveZoomLevels(cameraId, zooms) // Zapis do pamięci trwałej
        }
    }

    /**
     * Usunięcie ogniskowej.
     * @param cameraId ID kamery
     * @param zoomMm Ogniskowa do usunięcia
     */
    fun removeZoomLevel(cameraId: String, zoomMm: Double) {
        val zooms = getZoomsForCamera(cameraId).toMutableList()
        zooms.remove(zoomMm)                             // Usunięcie ogniskowej
        zoomLevels[cameraId] = zooms                     // Aktualizacja cache
        prefsManager.saveZoomLevels(cameraId, zooms)     // Zapis do pamięci trwałej
    }

    /**
     * Wyczyszczenie wszystkich ogniskowych danej kamery.
     * @param cameraId ID kamery
     */
    fun clearZooms(cameraId: String) {
        zoomLevels.remove(cameraId)                      // Usunięcie z cache
        prefsManager.clearZoomLevels(cameraId)           // Usunięcie z pamięci trwałej
    }

    /**
     * Sprawdzenie obecności ogniskowej.
     * @param cameraId ID kamery
     * @param zoomMm Ogniskowa
     * @return true jeśli istnieje
     */
    fun containsZoom(cameraId: String, zoomMm: Double): Boolean {
        return getZoomsForCamera(cameraId).contains(zoomMm)
    }

    /**
     * Mapa wszystkich ogniskowych.
     * @return Mapa ID kamery → lista ogniskowych
     */
    fun getAllZoomLevels(): Map<String, List<Double>> {
        return zoomLevels
    }

    /**
     * Liczba ogniskowych przypisanych do kamery.
     * @param cameraId ID kamery
     * @return Ilość ogniskowych
     */
    fun getZoomCount(cameraId: String): Int {
        return zoomLevels[cameraId]?.size ?: 0
    }

    /**
     * Zapisanie wszystkich ogniskowych do SharedPreferences.
     * @param context Kontekst aplikacji
     */
    fun saveZooms(context: Context) {
        val prefs = context.getSharedPreferences("zoom_levels", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for ((cameraId, zooms) in zoomLevels) {
            val key = "zooms_$cameraId"                       // Klucz pref.
            editor.putString(key, zooms.joinToString(","))    // Serializacja
        }
        editor.apply()
    }

    /**
     * Wczytanie ogniskowych z SharedPreferences.
     * @param context Kontekst aplikacji
     */
    fun loadZooms(context: Context) {
        val prefs = context.getSharedPreferences("zoom_levels", Context.MODE_PRIVATE)
        zoomLevels.clear()
        for (key in prefs.all.keys) {
            if (key.startsWith("zooms_")) {
                val cameraId = key.removePrefix("zooms_")             // Id kamery
                val zooms = prefs.getString(key, "")                  // Ciąg ogniskowych
                    ?.split(",")?.mapNotNull { it.toDoubleOrNull() } // Parsowanie
                    ?: emptyList()
                zoomLevels[cameraId] = zooms.toMutableList()          // Dodanie do cache
            }
        }
    }
}
