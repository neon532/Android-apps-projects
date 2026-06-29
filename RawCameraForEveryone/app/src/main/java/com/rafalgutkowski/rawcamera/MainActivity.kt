package com.rafalgutkowski.rawcamera

import android.content.Context
import android.content.Intent
import android.graphics.SurfaceTexture
import android.net.Uri
import android.os.Bundle
import android.view.TextureView
import android.widget.Button
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.enums.*
import com.rafalgutkowski.rawcamera.camera.managers.*
import com.rafalgutkowski.rawcamera.camera.ui.MainUiBinder
import com.rafalgutkowski.rawcamera.ui.PhotoParametersOverlay
import com.rafalgutkowski.rawcamera.ui.controls.*
import com.rafalgutkowski.rawcamera.util.*

/**
 * Klasa: Główna aktywność aplikacji
 * Zawartość: Inicjalizacja kamery, UI, menedżerów trybów oraz overlay parametrów zdjęcia
 */
class MainActivity : AppCompatActivity() {

    // --- Obiekt: Kontroler kamery i UI ---
    private lateinit var cameraController: CameraController
    private lateinit var uiBinder: MainUiBinder
    private lateinit var textureView: TextureView

    // --- Obiekt: Preferencje aplikacji ---
    private lateinit var prefsManager: AppPrefsManager

    // --- Obiekt: Dialog ustawień ---
    private lateinit var settingsDialogManager: SettingsDialogManager

    // --- Obiekt: Renderowanie zoomu ---
    private lateinit var zoomRenderer: ZoomViewRenderer

    // --- Wartości: Zoom / ogniskowe ---
    private var currentZoom: Double = 1.0
    private var nativeFocal: Double = 26.0

    // --- Obiekt: Ostatnie zdjęcie i launcher ---
    private var photoUri: Uri? = null
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>
    private lateinit var currentCameraId: String

    // --- Obiekty: Menedżery trybów ---
    private lateinit var isoManager: IsoModeManager
    private lateinit var focusManager: FocusModeManager
    private lateinit var focusAreaManager: FocusAreaModeManager
    private lateinit var whiteBalanceManager: WhiteBalanceManager
    private lateinit var meteringModeManager: MeteringModeManager
    private lateinit var photoModeManager: PhotoModeManager
    private lateinit var bitDepthManager: BitDepthManager
    private lateinit var exposureManager: ExposureCompensationManager
    private lateinit var rawPlusModeManager: RawPlusModeManager
    private lateinit var flashManager: FlashModeManager
    private lateinit var imageFormatManager: ImageFormatManager
    private lateinit var apertureManager: ApertureManager
    private lateinit var shutterSpeedManager: ShutterSpeedManager

    // --- Obiekt: Kontroler zależności trybów ---
    private lateinit var modeDependencyController: ModeDependencyController

    // --- Obiekt: Overlay parametrów zdjęcia ---
    private lateinit var photoParametersOverlay: PhotoParametersOverlay

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- Inicjalizacja: Preferencje i język ---
        prefsManager = AppPrefsManager(this)
        prefsManager.applyLanguage()

        // --- Inicjalizacja: Layout główny ---
        setContentView(R.layout.activity_main)

        // --- Inicjalizacja: Widok podglądu tekstury ---
        textureView = findViewById(R.id.textureView)

        // --- Inicjalizacja: Kontroler kamery ---
        cameraController = CameraController(this, textureView)

        // --- Inicjalizacja: Wiązanie UI z kontrolerem kamery ---
        uiBinder = MainUiBinder(this, cameraController)
        uiBinder.bindUI()

        // --- Inicjalizacja: Charakterystyka kamery i zapamiętywanie wartości ---
        initCameraCharacteristics()

        // --- Inicjalizacja: Menedżery trybów ---
        initModeManagers()

        // --- Inicjalizacja: Kontroler zależności trybów (po menedżerach) ---
        modeDependencyController = ModeDependencyController(
            focusModeManager = focusManager,
            focusAreaModeManager = focusAreaManager,
            whiteBalanceManager = whiteBalanceManager,
            meteringModeManager = meteringModeManager,
            flashModeManager = flashManager,
            imageFormatManager = imageFormatManager,
            rawPlusModeManager = rawPlusModeManager
        )

        // --- Przywracanie: Tryby z preferencji ---
        applySavedModes()

        // --- Inicjalizacja: Zoom / poziomy ogniskowych ---
        ZoomLevelManager.init(this)
        ZoomLevelManager.loadZooms(this)
        ZoomLevelManager.addZoomLevel(currentCameraId, nativeFocal)
        ZoomLevelManager.addZoomLevel(currentCameraId, 35.0)
        ZoomLevelManager.saveZooms(this)

        currentZoom = prefsManager.getLastZoomLevel()
        applyZoom(currentZoom)

        // --- Inicjalizacja: Renderera zoomu z callbackiem wyboru ---
        zoomRenderer = ZoomViewRenderer(this, findViewById(R.id.zoomContainer)) { selectedZoom ->
            currentZoom = selectedZoom
            applyZoom(currentZoom)
            updateZoomText()
            prefsManager.setLastZoomLevel(selectedZoom)
            ZoomLevelManager.saveZooms(this)
        }
        zoomRenderer.render(currentCameraId, nativeFocal)
        updateZoomText()

        // --- Inicjalizacja: PhotoParametersOverlay i powiązanie menedżerów ---
        photoParametersOverlay = PhotoParametersOverlay(findViewById(R.id.photoParametersOverlay))
        photoParametersOverlay.bindManagers(
            cameraController = cameraController,
            isoManager = isoManager,
            wbManager = whiteBalanceManager,
            apertureManager = apertureManager,
            shutterManager = shutterSpeedManager,
            exposureManager = exposureManager,
            flashManager = flashManager,
            formatManager = imageFormatManager
        )

        // --- Inicjalizacja: Ustawienie callbacku capture z UIBinder ---
        uiBinder.setOnCaptureClicked { iso, shutter, focus ->
            // Akcja: Ustawienie parametrów manualnych i wykonanie zdjęcia
            cameraController.setManualParameters(iso, shutter, focus)
            cameraController.captureImage { uri ->
                photoUri = uri
                uiBinder.updateLastPhoto(uri)
            }
        }

        // --- Inicjalizacja: Przełącznik AUTO/MANUAL ---
        uiBinder.setOnManualToggle { isChecked ->
            // Akcja: Ustawienie trybu manualnego w kontrolerze i zapis preferencji
            cameraController.setManualMode(isChecked)
            prefsManager.setManualMode(isChecked)
        }

        // --- Inicjalizacja: Dialog ustawień (ISO range) ---
        settingsDialogManager = SettingsDialogManager(this)
        findViewById<Button>(R.id.settingsButton).setOnClickListener {
            val minISO = prefsManager.getMinISO()
            val maxISO = prefsManager.getMaxISO()
            settingsDialogManager.showSettingsDialog(minISO, maxISO) { newMin, newMax ->
                prefsManager.saveISORange(newMin, newMax)
                uiBinder.updateSlidersRange(newMin, newMax)
            }
        }

        // --- Inicjalizacja: Slidery manualne w UIBinder ---
        uiBinder.updateSlidersRange(prefsManager.getMinISO(), prefsManager.getMaxISO())
        uiBinder.setupManualSliders()

        // --- Inicjalizacja: Launcher dla podglądu zdjęć ---
        setupCameraLauncher()

        // --- Inicjalizacja: Listener TextureView ---
        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                cameraController.openCamera()
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean = true
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }

        // --- Inicjalizacja: Podłączenie kontrolek UI (PhotoMode, BitDepth, Exposure) ---
        // Kontrolka trybu zdjęcia
        findViewById<PhotoModeControlView>(R.id.photoModeControl).init(photoModeManager)

        // Kontrolka bitDepth
        findViewById<BitDepthControlView>(R.id.bitDepthControl).init(bitDepthManager)
        // Powiązanie RawPlusManager z kontrolką bitDepth (jeżeli potrzebne)
        findViewById<BitDepthControlView>(R.id.bitDepthControl).setRawPlusManager(RawPlusManager(this))

        // Kontrolka kompensacji ekspozycji (jeżeli w layoucie istnieje)
        findViewById<ExposureCompensationControlView?>(R.id.exposure_compensation_control)
            ?.init(exposureManager)

        // --- Inicjalizacja: RawPlus toggle i powiadomienie dependency controller ---
        rawPlusModeManager.setMode(RawPlusMode.DISABLED) // domyślnie wyłączone
        findViewById<RawPlusToggleView?>(R.id.rawPlusToggle)
            ?.init(rawPlusModeManager, modeDependencyController)

        // --- Inicjalizacja: Pozostałe powiązania menedżerów z kamerą ---
        // Zastosowanie ustawień menedżerów do kontrolera kamery
        isoManager.applyToCamera(cameraController)
        focusManager.applyToCamera(cameraController)
        whiteBalanceManager.applyToCamera(cameraController)
        meteringModeManager.applyToCamera(cameraController)
        flashManager.applyToCamera(cameraController)
        imageFormatManager.applyToCamera(cameraController)
        rawPlusModeManager.applyToCamera(cameraController)
    }

    // --- Metoda: Inicjalizacja i zapis charakterystyk kamery ---
    private fun initCameraCharacteristics() {
        val manager = getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
        currentCameraId = manager.cameraIdList.first {
            val characteristics = manager.getCameraCharacteristics(it)
            characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_FACING) ==
                    android.hardware.camera2.CameraCharacteristics.LENS_FACING_BACK
        }

        val characteristics = manager.getCameraCharacteristics(currentCameraId)

        // --- Parametr: Zakres ISO ---
        val isoRange = characteristics.get(android.hardware.camera2.CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
        if (isoRange != null) {
            prefsManager.saveISORange(isoRange.lower, isoRange.upper)
        }

        // --- Parametr: Minimalna odległość ostrości ---
        val focusDistance = characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE)
        if (focusDistance != null) {
            uiBinder.setMaxFocusDistance(focusDistance)
        }

        // --- Parametr: Natywna ogniskowa ---
        val focalLengths = characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
        if (!focalLengths.isNullOrEmpty()) {
            nativeFocal = focalLengths[0].toDouble()
        }
    }

    // --- Metoda: Inicjalizacja menedżerów trybów (konstrukcja instancji) ---
    private fun initModeManagers() {
        // Inicjalizacja: Menedżery trybów (konstrukcja)
        isoManager = IsoModeManager(this, cameraController)
        focusManager = FocusModeManager(this, cameraController)
        focusAreaManager = FocusAreaModeManager(this, cameraController)
        whiteBalanceManager = WhiteBalanceManager(this)
        meteringModeManager = MeteringModeManager(this)
        photoModeManager = PhotoModeManager(this, cameraController)
        bitDepthManager = BitDepthManager(this)
        exposureManager = ExposureCompensationManager(this)
        rawPlusModeManager = RawPlusModeManager(this)
        flashManager = FlashModeManager(this)
        imageFormatManager = ImageFormatManager(this)
        apertureManager = ApertureManager(this)
        shutterSpeedManager = ShutterSpeedManager(this)
    }

    // --- Metoda: Przywracanie stanów menedżerów z preferencji ---
    private fun applySavedModes() {
        isoManager.setMode(prefsManager.isoMode)
        focusManager.setMode(prefsManager.focusMode)
        whiteBalanceManager.setMode(prefsManager.whiteBalanceMode)
        meteringModeManager.setMode(prefsManager.meteringMode)
        photoModeManager.setMode(prefsManager.photoMode)
        bitDepthManager.setMode(prefsManager.bitDepthMode)
        exposureManager.setValue(prefsManager.exposureCompensation)
        rawPlusModeManager.setMode(prefsManager.rawPlusMode)
    }

    // --- Metoda: Reset trybów do domyślnych ---
    private fun resetAllModesToDefaults() {
        isoManager.setMode(IsoMode.AUTO)
        focusManager.setMode(FocusMode.AF_C)
        whiteBalanceManager.setMode(WhiteBalanceMode.AUTO)
        meteringModeManager.setMode(MeteringMode.MATRIX)
        photoModeManager.setMode(PhotoMode.SINGLE)
        bitDepthManager.setMode(BitDepthMode.RAW_12)
        exposureManager.setValue(0)
        rawPlusModeManager.setMode(RawPlusMode.DISABLED)
        prefsManager.resetAllModes()
    }

    // --- Metoda: Ustawienie zoomu ---
    private fun applyZoom(zoom: Double) {
        cameraController.setZoom(zoom)
    }

    // --- Metoda: Aktualizacja tekstu zoomu w UI ---
    private fun updateZoomText() {
        uiBinder.updateZoomText(currentZoom)
    }

    // --- Metoda: Ustawienie launcher dla preview zdjęć ---
    private fun setupCameraLauncher() {
        cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && photoUri != null) {
                uiBinder.updateLastPhoto(photoUri!!)
            }
        }
    }

    // --- Cykl życia: start overlay auto-refresh ---
    override fun onResume() {
        super.onResume()
        updateZoomText()
        photoParametersOverlay.startAutoRefresh()
    }

    // --- Cykl życia: stop overlay auto-refresh ---
    override fun onPause() {
        super.onPause()
        photoParametersOverlay.stopAutoRefresh()
    }

    // --- Cykl życia: zwolnienie zasobów kamery ---
    override fun onDestroy() {
        super.onDestroy()
        cameraController.release()
    }
}

Inicjalizacja RawPlus w MainActivity.kt

Żeby toggle działał, musisz go podpiąć do RawPlusManager:

val bitDepthManager = BitDepthManager(this)
val rawPlusManager = RawPlusManager(this, bitDepthManager)

findViewById<RawPlusToggleView>(R.id.raw_plus_toggle).init(rawPlusManager)
findViewById<BitDepthControlView>(R.id.bit_depth_control).apply {
    init(bitDepthManager)
    setRawPlusManager(rawPlusManager)
}
