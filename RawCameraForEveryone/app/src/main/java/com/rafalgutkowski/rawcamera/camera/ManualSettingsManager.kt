package com.rafalgutkowski.rawcamera.camera

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CaptureRequest
import android.view.Surface

class ManualSettingsManager {

    private var iso: Int = 100
    private var exposureTimeNs: Long = 33_000_000L // 1/30s domyślnie
    private var focusDistance: Float = 0.0f

    private var captureSession: CameraCaptureSession? = null
    private var cameraDevice: CameraDevice? = null
    private var previewSurface: Surface? = null

    /**
     * Metoda do budowania CaptureRequest z aktualnymi ustawieniami.
     * Nie wykonuje jeszcze wysyłania.
     */
    private fun buildManualRequest(): CaptureRequest? {
        val session = captureSession ?: return null
        val device = cameraDevice ?: return null
        val surface = previewSurface ?: return null

        return device.createCaptureRequest(CameraDevice.TEMPLATE_MANUAL).apply {
            set(CaptureRequest.CONTROL_MODE, android.hardware.camera2.CameraMetadata.CONTROL_MODE_OFF)
            set(CaptureRequest.CONTROL_AE_MODE, android.hardware.camera2.CameraMetadata.CONTROL_AE_MODE_OFF)
            set(CaptureRequest.SENSOR_SENSITIVITY, iso)
            set(CaptureRequest.SENSOR_EXPOSURE_TIME, exposureTimeNs)
            set(CaptureRequest.LENS_FOCUS_DISTANCE, focusDistance)
            addTarget(surface)
        }.build()
    }

    /**
     * Załącz sesję i konieczne obiekty, aby później łatwo wysyłać aktualizacje.
     */
    fun attachSession(session: CameraCaptureSession) {
        this.captureSession = session

        // Próbujemy wyciągnąć cameraDevice i Surface z sesji (niestety CameraCaptureSession nie ma getterów na device, więc podajemy z zewnątrz)
        // Więc wymagana aktualizacja: dostarczamy cameraDevice i Surface osobno albo inaczej (np. w konstruktorze)

        // Tutaj zróbmy setter, żeby można było ustawić z zewnątrz:
        // attachSession(session, device, surface)
    }

    /**
     * Nowa wersja attachSession z wszystkimi potrzebnymi obiektami
     */
    fun attachSession(session: CameraCaptureSession, device: CameraDevice, surface: Surface) {
        this.captureSession = session
        this.cameraDevice = device
        this.previewSurface = surface
    }

    fun updateISO(newISO: Int) {
        iso = newISO
        applySettings()
    }

    fun updateExposureTime(newExposureTimeNs: Long) {
        exposureTimeNs = newExposureTimeNs
        applySettings()
    }

    fun updateFocusDistance(newFocusDistance: Float) {
        focusDistance = newFocusDistance
        applySettings()
    }

    /**
     * Wysyła nowe ustawienia do kamery, aktualizując repeating request.
     */
    private fun applySettings() {
        val request = buildManualRequest() ?: return
        captureSession?.setRepeatingRequest(request, null, null)
    }
}
