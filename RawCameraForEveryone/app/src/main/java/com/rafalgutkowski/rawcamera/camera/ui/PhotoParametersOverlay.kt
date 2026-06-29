package com.rafalgutkowski.rawcamera.ui

import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.managers.*

class PhotoParametersOverlay(private val root: View) {

    private val iso: TextView = root.findViewById(R.id.paramISO)
    private val wb: TextView = root.findViewById(R.id.paramWB)
    private val aperture: TextView = root.findViewById(R.id.paramAperture)
    private val shutter: TextView = root.findViewById(R.id.paramShutter)
    private val ev: TextView = root.findViewById(R.id.paramEV)
    private val flash: TextView = root.findViewById(R.id.paramFlash)
    private val format: TextView = root.findViewById(R.id.paramFormat)

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    private var cameraController: CameraController? = null
    private var isoManager: IsoManager? = null
    private var wbManager: WhiteBalanceManager? = null
    private var apertureManager: ApertureManager? = null
    private var shutterManager: ShutterManager? = null
    private var exposureManager: ExposureCompensationManager? = null
    private var flashManager: FlashModeManager? = null
    private var formatManager: ImageFormatManager? = null

    fun bindManagers(
        cameraController: CameraController,
        isoManager: IsoManager,
        wbManager: WhiteBalanceManager,
        apertureManager: ApertureManager,
        shutterManager: ShutterManager,
        exposureManager: ExposureCompensationManager,
        flashManager: FlashModeManager,
        formatManager: ImageFormatManager
    ) {
        this.cameraController = cameraController
        this.isoManager = isoManager
        this.wbManager = wbManager
        this.apertureManager = apertureManager
        this.shutterManager = shutterManager
        this.exposureManager = exposureManager
        this.flashManager = flashManager
        this.formatManager = formatManager
    }

    private val updater = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 200) // co 200 ms
        }
    }

    fun startAutoRefresh() {
        if (!isRunning) {
            isRunning = true
            handler.post(updater)
        }
    }

    fun stopAutoRefresh() {
        isRunning = false
        handler.removeCallbacks(updater)
    }

    fun update() {
        val cc = cameraController ?: return
        val result = cc.getCurrentCaptureResult()

        iso.text = "ISO: ${result.iso ?: isoManager?.getCurrentIso() ?: "-"}"
        wb.text = "WB: ${result.whiteBalance ?: wbManager?.getMode()?.name ?: "-"}"
        aperture.text = "F: ${result.aperture ?: apertureManager?.getCurrentAperture() ?: "-"}"
        shutter.text = "S: ${result.shutterSpeed ?: shutterManager?.getCurrentShutter() ?: "-"}"
        ev.text = "EV: ${result.exposureCompensation ?: exposureManager?.getExposureValue() ?: "-"}"
        flash.text = "Flash: ${result.flash ?: flashManager?.getMode()?.name ?: "-"}"
        format.text = "Format: ${formatManager?.getCurrentFormat()?.name ?: "-"}"
    }
}
