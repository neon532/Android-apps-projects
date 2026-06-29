package com.rafalgutkowski.rawcamera.camera.ui.overlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding
import com.rafalgutkowski.rawcamera.R

class SettingsOverlayManager(
    private val context: Context,
    private val container: ViewGroup
) {
    private var currentPopup: View? = null

    fun showOptions(
        title: String,
        options: List<String>,
        selectedOption: String?,
        onOptionSelected: (String) -> Unit
    ) {
        dismiss()

        val popupView = LayoutInflater.from(context)
            .inflate(R.layout.view_settings_popup, container, false) as FrameLayout

        val listContainer = popupView.findViewById<ViewGroup>(R.id.option_list_container)

        options.forEach { option ->
            val item = TextView(context).apply {
                text = option
                setPadding(32)
                setTextColor(context.getColor(R.color.white))
                textSize = 16f
                isSelected = option == selectedOption
                setBackgroundResource(if (isSelected) R.drawable.bg_option_selected else R.drawable.bg_option_unselected)
                setOnClickListener {
                    onOptionSelected(option)
                    dismiss()
                }
            }
            listContainer.addView(item)
        }

        popupView.setOnClickListener { dismiss() }

        container.addView(popupView)
        currentPopup = popupView
    }

    fun dismiss() {
        currentPopup?.let {
            container.removeView(it)
            currentPopup = null
        }
    }
}


SettingsOverlayManager.kt – uproszczona wersja dynamicznego popupu
Przykład obsługi showOptions(...) z dynamiczną listą:

fun showOptions(
    title: String,
    options: List<String>,
    selectedOption: String?,
    onOptionSelected: (String) -> Unit
) {
    val context = /* your context or activity reference */
    val builder = AlertDialog.Builder(context)
    builder.setTitle(title)

    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

    builder.setSingleChoiceItems(options.toTypedArray(), selectedIndex) { dialog, which ->
        onOptionSelected(options[which])
        dialog.dismiss()
    }

    builder.setNegativeButton("Cancel", null)
    builder.show()
}

Dodajemy pełną obsługę popupu do wyboru ImageFormat.
Zakładam, że w pliku masz już inne kontrolki (FocusMode, FocusAreaMode), więc wklejam cały rozszerzony kod:

package com.rafalgutkowski.rawcamera.ui.overlays

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupWindow
import android.widget.Spinner
import android.widget.ArrayAdapter
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.ImageFormatManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.ImageFormat

/**
 * Menedżer nakładek ustawień
 * Funkcja: tworzenie popupów do wyboru trybów i formatów
 */
class SettingsOverlayManager(private val context: Context) {

    // Obiekt PopupWindow dla ImageFormat
    private var imageFormatPopup: PopupWindow? = null

    /**
     * Tworzenie popupu wyboru formatu obrazu
     * @param anchor widok kotwiczący popup (np. ikona w UI)
     * @param manager menedżer formatu obrazu
     */
    fun showImageFormatPopup(anchor: View, manager: ImageFormatManager) {
        if (imageFormatPopup == null) {
            val inflater = LayoutInflater.from(context)
            val popupView = inflater.inflate(R.layout.popup_image_format, null)

            val spinner = popupView.findViewById<Spinner>(R.id.popup_image_format_spinner)

            val items = ImageFormat.values().map { it.name }
            val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter

            // Ustawienie bieżącego wyboru
            val currentIndex = ImageFormat.values().indexOf(manager.getFormat())
            spinner.setSelection(currentIndex)

            // Obsługa zmiany
            spinner.setOnItemSelectedListener { _, _, position, _ ->
                val newFormat = ImageFormat.values()[position]
                manager.setFormat(newFormat)
            }

            imageFormatPopup = PopupWindow(
                popupView,
                context.resources.getDimensionPixelSize(R.dimen.popup_width),
                context.resources.getDimensionPixelSize(R.dimen.popup_height),
                true
            )
        }

        // Wyświetlenie popupu pod kotwicą
        imageFormatPopup?.showAsDropDown(anchor)
    }

    /**
     * Ukrywanie popupu formatu obrazu
     */
    fun dismissImageFormatPopup() {
        imageFormatPopup?.dismiss()
        imageFormatPopup = null
    }
}
