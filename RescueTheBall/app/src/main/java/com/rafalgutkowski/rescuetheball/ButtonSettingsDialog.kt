package com.rafalgutkowski.rescuetheball

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment

class ButtonSettingsDialog(
    private val initialSize: Float,
    private val initialColor: Int,
    private val initialShapeIndex: Int,
    private val onSettingsChanged: (size: Float, color: Int, shapeIndex: Int) -> Unit
) : DialogFragment() {

    // Zmieniono typ na PreviewView, aby obsługiwał ShapeDrawer (Twoja uwaga pkt 7)
    private lateinit var previewView: PreviewView

    private var currentR: Int = Color.red(initialColor)
    private var currentG: Int = Color.green(initialColor)
    private var currentB: Int = Color.blue(initialColor)
    private var currentSize: Float = initialSize
    private var currentShapeIndex: Int = initialShapeIndex

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflating the XML layout (pamiętaj, że w XML View musi być zamieniony na PreviewView)
        val view = inflater.inflate(R.layout.dialog_button_settings, container, false)

        // Inicjalizacja komponentów UI
        previewView = view.findViewById(R.id.btn_preview_sample)
        val seekSize = view.findViewById<SeekBar>(R.id.seek_btn_size)
        val seekR = view.findViewById<SeekBar>(R.id.seek_btn_r)
        val seekG = view.findViewById<SeekBar>(R.id.seek_btn_g)
        val seekB = view.findViewById<SeekBar>(R.id.seek_btn_b)
        val spinnerShape = view.findViewById<Spinner>(R.id.spinner_btn_shape)
        val btnSave = view.findViewById<Button>(R.id.btn_save_settings)

        // Setup Spinner dla kształtów
        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.button_shapes_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerShape.adapter = adapter
        spinnerShape.setSelection(currentShapeIndex)

        // Ustawienie początkowych wartości suwaków
        seekSize.progress = currentSize.toInt()
        seekR.progress = currentR
        seekG.progress = currentG
        seekB.progress = currentB

        // Pierwsza aktualizacja podglądu
        updatePreview()

        // Słuchacze kolorów (RGB)
        val colorChangeListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                currentR = seekR.progress
                currentG = seekG.progress
                currentB = seekB.progress
                updatePreview()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        }

        seekR.setOnSeekBarChangeListener(colorChangeListener)
        seekG.setOnSeekBarChangeListener(colorChangeListener)
        seekB.setOnSeekBarChangeListener(colorChangeListener)

        // Słuchacz ROZMIARU
        seekSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                // Skalujemy rozmiar, aby był widoczny w PreviewView
                currentSize = p.toFloat().coerceAtLeast(40f)
                updatePreview()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        // Słuchacz KSZTAŁTU
        spinnerShape.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                currentShapeIndex = position
                updatePreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Akcja ZAPISZ
        btnSave.setOnClickListener {
            onSettingsChanged(
                currentSize,
                Color.rgb(currentR, currentG, currentB),
                currentShapeIndex
            )
            dismiss()
        }

        return view
    }

    /**
     * Zaktualizowana funkcja podglądu.
     * Korzysta z PreviewView, który rysuje kształty identycznie jak GameView.
     */
    private fun updatePreview() {
        // Przekazujemy parametry bezpośrednio do naszego PreviewView
        previewView.strokeColor = Color.rgb(currentR, currentG, currentB)
        previewView.currentShapeIndex = currentShapeIndex

        // Ustawiamy promień (rozmiar) - w PreviewView rysujemy wokół środka
        previewView.shapeRadius = currentSize * 0.5f

        // Wymuszamy ponowne narysowanie widoku (wywołanie onDraw w PreviewView)
        previewView.invalidate()
    }

    override fun onStart() {
        super.onStart()
        // Szerokość okna dialogowego
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}