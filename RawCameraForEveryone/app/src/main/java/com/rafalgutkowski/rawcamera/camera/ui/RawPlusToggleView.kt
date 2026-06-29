package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.CompoundButton
import androidx.appcompat.widget.SwitchCompat
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.RawPlusManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.RawPlusMode

class RawPlusToggleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SwitchCompat(context, attrs) {

    private lateinit var rawPlusManager: RawPlusManager
    private var isInitialized = false

    fun init(manager: RawPlusManager) {
        this.rawPlusManager = manager
        isChecked = manager.getMode() == RawPlusMode.ON

        if (!isInitialized) {
            setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
                val newMode = if (checked) RawPlusMode.ON else RawPlusMode.OFF
                rawPlusManager.setMode(newMode)
            }
            isInitialized = true
        }
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        alpha = if (enabled) 1.0f else 0.5f
    }
}
