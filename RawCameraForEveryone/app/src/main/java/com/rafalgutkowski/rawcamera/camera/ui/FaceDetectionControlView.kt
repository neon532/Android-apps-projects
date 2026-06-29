package com.rafalgutkowski.rawcamera.camera.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ToggleButton
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.managers.FaceDetectionManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.FaceDetectionEngine

// Widok sterowania wykrywaniem twarzy
class FaceDetectionControlView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private lateinit var manager: FaceDetectionManager
    private lateinit var toggle: ToggleButton
    private lateinit var engineLabel: TextView

    init {
        inflate(context, R.layout.view_face_detection_control, this)
        toggle = findViewById(R.id.toggleFaceDetection)
        engineLabel = findViewById(R.id.textEngine)
    }

    fun init(manager: FaceDetectionManager) {
        this.manager = manager

        toggle.isChecked = manager.isEnabled
        toggle.setOnCheckedChangeListener { _, isChecked ->
            manager.setEnabled(isChecked)
        }

        updateEngineLabel()
        setOnLongClickListener {
            cycleEngine()
            true
        }
    }

    private fun cycleEngine() {
        val engines = FaceDetectionEngine.values()
        val next = engines[(manager.engine.ordinal + 1) % engines.size]
        manager.setEngine(next)
        updateEngineLabel()
    }

    private fun updateEngineLabel() {
        engineLabel.text = "Engine: ${manager.engine.name}"
    }
}
