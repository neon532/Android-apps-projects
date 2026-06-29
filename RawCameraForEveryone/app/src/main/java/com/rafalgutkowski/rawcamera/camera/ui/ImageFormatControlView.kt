package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.ArrayAdapter
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.ImageFormatManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.ImageFormat

/**
 * Widok kontrolny formatu obrazu
 * Funkcja: wybór formatu obrazu (JPEG, RAW, YUV, RAW+JPEG)
 */
class ImageFormatControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    // Obiekt Spinner (lista rozwijana)
    private lateinit var spinner: Spinner

    // Adapter listy
    private lateinit var adapter: ArrayAdapter<String>

    // Menedżer formatu obrazu
    private lateinit var manager: ImageFormatManager

    init {
        orientation = VERTICAL
        LayoutInflater.from(context).inflate(R.layout.view_image_format_control, this, true)

        spinner = findViewById(R.id.image_format_spinner)

        val items = ImageFormat.values().map { it.name }
        adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    /**
     * Powiązanie widoku z menedżerem
     * @param formatManager ImageFormatManager
     */
    fun bind(formatManager: ImageFormatManager) {
        this.manager = formatManager

        // Ustawienie bieżącej wartości
        val currentIndex = ImageFormat.values().indexOf(manager.getFormat())
        spinner.setSelection(currentIndex)

        // Obsługa zmiany
        spinner.setOnItemSelectedListener { _, _, position, _ ->
            val newFormat = ImageFormat.values()[position]
            manager.setFormat(newFormat)
        }
    }
}
