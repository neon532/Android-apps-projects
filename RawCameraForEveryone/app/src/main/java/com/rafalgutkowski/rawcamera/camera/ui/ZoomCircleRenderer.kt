package com.rafalgutkowski.rawcamera.camera.ui

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.*
import androidx.core.content.ContextCompat
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.util.FocalLengthUtils
import com.rafalgutkowski.rawcamera.util.ZoomLevelManager
import kotlin.math.sqrt

/**
 * Renderer okręgów ogniskowych i powiększeń dla interfejsu użytkownika.
 * Obsługa wyświetlania dostępnych ogniskowych oraz ręcznego wyboru i usuwania.
 */
class ZoomCircleRenderer(
    private val context: Context,                                              // Kontekst aplikacji
    private val container: LinearLayout,                                       // Kontener UI na bąbelki ogniskowych
    private val nativeFocal: Double,                                           // Ogniskowa natywna (np. 26mm)
    private val onZoomSelected: (zoomFactor: Double, focalLength: Double) -> Unit // Callback po wyborze zoomu
) {

    /**
     * Rysowanie bąbelków zoomu oraz ogniskowej natywnej.
     * @param cameraId identyfikator kamery
     */
    fun render(cameraId: String) {
        // 🔄 Czyszczenie kontenera
        container.removeAllViews()

        // 🧪 Inflacja głównego widoku bąbelków
        val inflater = LayoutInflater.from(context)
        val bubbleView = inflater.inflate(R.layout.camera_bubble, container, false)

        // 🎯 Główna ogniskowa natywna
        val focalCircle = bubbleView.findViewById<TextView>(R.id.focalCircle)
        focalCircle.text = "${nativeFocal.toInt()} mm"                         // Etykieta ogniskowej

        // 🔘 Kliknięcie – wybór ogniskowej natywnej
        focalCircle.setOnClickListener {
            onZoomSelected(1.0, nativeFocal)
        }

        // 🔘 Długie kliknięcie – wywołanie menu dodania ogniskowej
        focalCircle.setOnLongClickListener {
            showZoomMenu(cameraId)
            true
        }

        // 📦 Kontener na dodatkowe ogniskowe
        val zoomContainer = bubbleView.findViewById<LinearLayout>(R.id.zoomContainer)

        // 📥 Pobranie aktualnych ogniskowych dla kamery
        val zooms = ZoomLevelManager.getZoomsForCamera(cameraId)

        // 🔁 Iteracyjne tworzenie bąbelków zoomu
        for (zoom in zooms) {
            val zoomView = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(64.dp, 64.dp).apply {
                    topMargin = 8.dp
                }

                gravity = Gravity.CENTER                                       // Wyśrodkowanie tekstu
                text = "${zoom.toInt()} mm"                                    // Etykieta ogniskowej
                textSize = 12f                                                // Rozmiar czcionki
                setTextColor(Color.WHITE)                                     // Kolor czcionki
                background = ContextCompat.getDrawable(context, R.drawable.circle_background) // Tło
                setPadding(8.dp, 8.dp, 8.dp, 8.dp)                             // Padding

                // 🎯 Kliknięcie – wybór tej ogniskowej
                setOnClickListener {
                    val zoomFactor = zoom / nativeFocal
                    onZoomSelected(zoomFactor, zoom)
                }

                // 🗑️ Długie kliknięcie – usunięcie ogniskowej
                setOnLongClickListener {
                    AlertDialog.Builder(context)
                        .setTitle("Usuń ogniskową")
                        .setMessage("Usunąć ogniskową ${zoom.toInt()} mm?")
                        .setPositiveButton("Tak") { _, _ ->
                            ZoomLevelManager.removeZoomLevel(cameraId, zoom)
                            render(cameraId)                                   // Odświeżenie interfejsu
                        }
                        .setNegativeButton("Nie", null)
                        .show()
                    true
                }
            }
            zoomContainer.addView(zoomView)                                    // ➕ Dodanie do kontenera
        }

        container.addView(bubbleView)                                          // ➕ Dodanie całego widoku
    }

    /**
     * Wyświetlenie menu dodawania nowej ogniskowej (manualny zoom).
     * @param cameraId identyfikator kamery
     */
    private fun showZoomMenu(cameraId: String) {
        // 🧪 Inflacja layoutu dialogu
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_zoom_input, null)

        // 🔧 Inicjalizacja komponentów
        val slider = dialogView.findViewById<SeekBar>(R.id.zoomSeekBar)       // Suwak powiększenia
        val valueText = dialogView.findViewById<TextView>(R.id.zoomValueText) // Tekst z aktualną wartością
        val manualInput = dialogView.findViewById<EditText>(R.id.manualFocalInput) // Pole do wpisania ogniskowej

        // 📐 Pobranie ogniskowej bazowej i rozmiaru sensora
        val baseFocal = FocalLengthUtils.getBestFocalLength() ?: return
        val sensor = FocalLengthUtils.getBestSensorSize() ?: return
        val (w, h) = sensor
        val diagonal = sqrt(w * w + h * h)

        // 🔁 Konfiguracja suwaka
        slider.max = 100
        slider.progress = 50

        // 🔤 Aktualizacja tekstu na podstawie suwaka
        fun updateText(progress: Int) {
            val zoomFactor = 1.0 + (progress / 100.0)
            val focal = baseFocal * zoomFactor
            valueText.text = "Wybrana ogniskowa: %.1f mm".format(focal)
        }

        updateText(slider.progress)

        // 🎛️ Obsługa zmiany pozycji suwaka
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateText(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 📦 Budowa i pokazanie dialogu
        AlertDialog.Builder(context)
            .setTitle("Dodaj cyfrową ogniskową")
            .setView(dialogView)
            .setPositiveButton("Dodaj") { _, _ ->
                val manualText = manualInput.text.toString()
                val focalToAdd = manualText.toDoubleOrNull()
                    ?: baseFocal * (1.0 + slider.progress / 100.0)

                ZoomLevelManager.addZoomLevel(cameraId, focalToAdd)
                render(cameraId)                                              // 🔄 Odświeżenie widoku
            }
            .setNegativeButton("Anuluj", null)
            .show()
    }

    /**
     * Rozszerzenie Int – konwersja dp na px.
     */
    private val Int.dp: Int
        get() = (this * context.resources.displayMetrics.density).toInt()
}
