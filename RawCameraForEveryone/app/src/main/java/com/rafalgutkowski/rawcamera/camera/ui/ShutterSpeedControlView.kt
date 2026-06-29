package com.rafalgutkowski.rawcamera.camera.ui.controls

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.*
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.ShutterSpeedManager
import com.rafalgutkowski.rawcamera.camera.managers.enums.ShutterSpeedMode

// Widok sterowania czasem otwarcia migawki
class ShutterSpeedControlView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private lateinit var spinner: Spinner
    private lateinit var modeSwitch: Switch
    private lateinit var shutterSpeedManager: ShutterSpeedManager
    private lateinit var cameraController: CameraController

    init {
        LayoutInflater.from(context).inflate(R.layout.view_shutter_speed_control, this, true)
        orientation = VERTICAL
        spinner = findViewById(R.id.shutter_speed_spinner)
        modeSwitch = findViewById(R.id.shutter_mode_switch)

        // Obsługa przełącznika trybu AUTO/MANUAL
        modeSwitch.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) ShutterSpeedMode.MANUAL else ShutterSpeedMode.AUTO
            shutterSpeedManager.setMode(mode)
            shutterSpeedManager.applyToCamera(cameraController)
            spinner.isEnabled = isChecked
        }

        // Obsługa wyboru z listy czasów
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val value = parent.getItemAtPosition(position) as Pair<String, Long>
                shutterSpeedManager.setShutterSpeedNs(value.second)
                shutterSpeedManager.applyToCamera(cameraController)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Inicjalizacja managera i kontrolera kamery
    fun initialize(manager: ShutterSpeedManager, controller: CameraController) {
        this.shutterSpeedManager = manager
        this.cameraController = controller

        val range = manager.getAvailableRange()
        val values = generateShutterSpeedList(range)

        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, values.map { it.first })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.isEnabled = manager.getMode() == ShutterSpeedMode.MANUAL
        modeSwitch.isChecked = manager.getMode() == ShutterSpeedMode.MANUAL
    }

    // Generowanie listy czasów w formacie tekstowym z odpowiadającą wartością w ns
    private fun generateShutterSpeedList(range: Range<Long>): List<Pair<String, Long>> {
        val commonValuesNs = listOf(
            125000L,   // 1/8000
            250000L,   // 1/4000
            500000L,   // 1/2000
            1000000L,  // 1/1000
            2000000L,  // 1/500
            4000000L,  // 1/250
            8000000L,  // 1/125
            16000000L, // 1/60
            33000000L, // 1/30
            66000000L, // 1/15
            125000000L,// 1/8
            250000000L,// 1/4
            500000000L,// 0.5s
            1000000000L // 1s
        )
        return commonValuesNs
            .filter { it in range.lower..range.upper }
            .map { ns -> formatShutterSpeed(ns) to ns }
    }

    // Formatowanie czasu do postaci tekstowej
    private fun formatShutterSpeed(ns: Long): String {
        return if (ns >= 1_000_000_000L) {
            "${ns / 1_000_000_000}s"
        } else if (ns >= 1_000_000L) {
            "%.2fs".format(ns / 1_000_000_000.0)
        } else {
            val reciprocal = 1_000_000_000.0 / ns
            "1/${reciprocal.toInt()}"
        }
    }
}
