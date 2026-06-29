// Plik: app/src/main/java/com/rafalgutkowski/rawcamera/ui/controls/PhotoModeControlView.kt
package com.rafalgutkowski.rawcamera.ui.controls

import android.content.Context
import android.util.AttributeSet
import com.rafalgutkowski.rawcamera.camera.managers.PhotoModeManager
import com.rafalgutkowski.rawcamera.enums.PhotoMode
import com.rafalgutkowski.rawcamera.util.SettingsOverlayManager

class PhotoModeControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : BaseSettingControlView(context, attrs) {

    // Metoda inicjalizująca widok z menedżerem PhotoMode
    fun init(manager: PhotoModeManager) {
        setOnClickListener {
            // Wyświetlenie popupu z listą trybów zdjęć
            SettingsOverlayManager.showOptions(
                context = context,
                anchorView = this,
                values = PhotoMode.values().toList(),
                current = manager.getMode(),
                onSelected = { selected ->
                    manager.setMode(selected)
                }
            )
        }
    }
}
