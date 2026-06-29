// Pakiet: com.rafalgutkowski.rawcamera.camera
package com.rafalgutkowski.rawcamera.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.core.content.ContextCompat
import com.rafalgutkowski.rawcamera.camera.managers.enums.FocusMode

/**
 * Kontroler kamery — obsługa trybów ostrości, ISO, ekspozycji, zoomu
 */
class CameraController(
    private val context: Context,
    private val textureView: TextureView
) {

    // Obiekty Camera2
    private lateinit var cameraManager: CameraManager
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private lateinit var imageReader: ImageReader
    private lateinit var rawImageReader: ImageReader
    private val backgroundThread = HandlerThread("CameraBackground").apply { start() }
    private val backgroundHandler = Handler(backgroundThread.looper)

    // Parametry trybu manualnego
    private var isManualMode: Boolean = false
    private var currentISO: Int = 100
    private var currentExposureTime: Long = 33_000_000L
    private var currentFocusDistance: Float = 0.0f

    // Zakres ISO
    private var minISO: Int = 100
    private var maxISO: Int = 1600

    // Ogniskowa i zoom
    private var nativeFocalLengthMm: Float = 0f
    private var zoomFocalLengthMm: Float = 0f

    // Identyfikator kamery i charakterystyki
    private var currentCameraId: String = ""
    private var currentCharacteristics: CameraCharacteristics? = null

    // Builder zapytania
    private var previewRequestBuilder: CaptureRequest.Builder? = null

    // Tryb ostrości
    private var currentFocusMode: FocusMode = FocusMode.AF_S

    /**
     * Ustawienie trybu manualnego (ISO, ekspozycja, ostrość)
     */
    fun setManualMode(enabled: Boolean) {
        isManualMode = enabled
        updateCaptureRequest()
    }

    /**
     * Ustawienie trybu ostrości
     */
    fun setFocusMode(mode: FocusMode) {
        currentFocusMode = mode
        when (mode) {
            FocusMode.AF_S -> {
                isManualMode = false
            }
            FocusMode.AF_C -> {
                isManualMode = false
            }
            FocusMode.MANUAL -> {
                isManualMode = true
            }
        }
        updateCaptureRequest()
    }

    /**
     * Ustawienie odległości ostrości w trybie manualnym
     * @param distance Wartość w metrach (np. 0.0f = nieskończoność)
     */
    fun setManualFocusDistance(distance: Float) {
        currentFocusDistance = distance
        if (currentFocusMode == FocusMode.MANUAL) {
            updateCaptureRequest()
        }
    }

    /**
     * Ustawienie ISO
     */
    fun updateISO(iso: Int) {
        currentISO = iso.coerceIn(minISO, maxISO)
        updateCaptureRequest()
    }

    /**
     * Ustawienie czasu ekspozycji
     */
    fun updateExposureTime(newExposureTime: Long) {
        currentExposureTime = newExposureTime
        updateCaptureRequest()
    }

    /**
     * Otwieranie kamery
     */
    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            Log.e("CameraController", "Brak uprawnień do kamery")
            return
        }

        cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

        currentCameraId = cameraManager.cameraIdList.firstOrNull {
            val characteristics = cameraManager.getCameraCharacteristics(it)
            characteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: return

        currentCharacteristics = cameraManager.getCameraCharacteristics(currentCameraId)

        currentCharacteristics?.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)?.let {
            minISO = it.lower
            maxISO = it.upper
        }

        nativeFocalLengthMm = currentCharacteristics?.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.firstOrNull() ?: 0f
        zoomFocalLengthMm = nativeFocalLengthMm

        val supportsRaw = currentCharacteristics?.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW) == true

        cameraManager.openCamera(currentCameraId, object : CameraDevice.StateCallback() {
            override fun onOpened(device: CameraDevice) {
                cameraDevice = device
                setupImageReaders(supportsRaw)
                startPreview()
            }

            override fun onDisconnected(device: CameraDevice) {
                device.close()
                cameraDevice = null
            }

            override fun onError(device: CameraDevice, error: Int) {
                device.close()
                cameraDevice = null
                Log.e("CameraController", "Błąd kamery: $error")
            }
        }, backgroundHandler)
    }

    /**
     * Konfiguracja requestu w zależności od trybu
     */
    private fun configureRequest(builder: CaptureRequest.Builder) {
        when (currentFocusMode) {
            FocusMode.AF_S -> {
                builder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_AUTO)
            }
            FocusMode.AF_C -> {
                builder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
            }
            FocusMode.MANUAL -> {
                builder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                builder.set(CaptureRequest.LENS_FOCUS_DISTANCE, currentFocusDistance)
            }
        }

        if (isManualMode) {
            builder.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_OFF)
            builder.set(CaptureRequest.SENSOR_SENSITIVITY, currentISO)
            builder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, currentExposureTime)
        } else {
            builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO)
            builder.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON)
        }
    }

    /**
     * Aktualizacja requestu
     */
    private fun updateCaptureRequest() {
        val surfaceTexture = textureView.surfaceTexture ?: return
        val previewSurface = Surface(surfaceTexture)
        try {
            val builder = cameraDevice?.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)?.apply {
                addTarget(previewSurface)
                configureRequest(this)
            }
            captureSession?.setRepeatingRequest(builder?.build() ?: return, null, backgroundHandler)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    /**
     * Inicjalizacja ImageReaderów
     */
    private fun setupImageReaders(supportsRaw: Boolean) {
        val width = textureView.width
        val height = textureView.height
        if (width == 0 || height == 0) {
            Log.w("CameraController", "TextureView ma błędne wymiary")
            return
        }
        imageReader = ImageReader.newInstance(width, height, ImageFormat.JPEG, 1)
        if (supportsRaw) {
            rawImageReader = ImageReader.newInstance(width, height, ImageFormat.RAW_SENSOR, 1)
        }
    }

    /**
     * Uruchomienie podglądu
     */
    private fun startPreview() {
        val surfaceTexture = textureView.surfaceTexture ?: return
        surfaceTexture.setDefaultBufferSize(textureView.width, textureView.height)
        val previewSurface = Surface(surfaceTexture)
        try {
            previewRequestBuilder = cameraDevice?.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)?.apply {
                addTarget(previewSurface)
                configureRequest(this)
            }
            val surfaces = mutableListOf(previewSurface, imageReader.surface)
            if (::rawImageReader.isInitialized) surfaces.add(rawImageReader.surface)
            cameraDevice?.createCaptureSession(surfaces, object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    previewRequestBuilder?.build()?.let {
                        session.setRepeatingRequest(it, null, backgroundHandler)
                    }
                }
                override fun onConfigureFailed(session: CameraCaptureSession) {
                    Log.e("CameraController", "Błąd konfiguracji sesji")
                }
            }, backgroundHandler)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    /**
     * Zwalnianie zasobów
     */
    fun release() {
        captureSession?.close()
        cameraDevice?.close()
        if (::imageReader.isInitialized) imageReader.close()
        if (::rawImageReader.isInitialized) rawImageReader.close()
        backgroundThread.quitSafely()
    }
}

Integracja ImageFormat z CameraController
/**
 * Ustawienie formatu obrazu
 * @param format ImageFormat
 */
fun setImageFormat(format: ImageFormat) {
    when (format) {
        ImageFormat.JPEG -> {
            // Reader JPEG
            imageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.JPEG, 1)
        }
        ImageFormat.RAW -> {
            // Reader RAW
            rawImageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.RAW_SENSOR, 1)
        }
        ImageFormat.YUV -> {
            // Reader YUV
            imageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.YUV_420_888, 1)
        }
        ImageFormat.RAW_JPEG -> {
            // Reader RAW + JPEG
            imageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.JPEG, 1)
            rawImageReader = ImageReader.newInstance(width, height, android.graphics.ImageFormat.RAW_SENSOR, 1)
        }
    }
}
