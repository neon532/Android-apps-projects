package com.rafalgutkowski.rawcamera.camera.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.os.Bundle
import android.view.*
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.rafalgutkowski.rawcamera.R
import com.rafalgutkowski.rawcamera.camera.CameraController
import com.rafalgutkowski.rawcamera.camera.ManualSettingsManager
import com.rafalgutkowski.rawcamera.camera.managers.*
import com.rafalgutkowski.rawcamera.util.ShutterEffect
import kotlinx.coroutines.launch

/**
 * Plik: CameraFragment.kt
 * Opis: Fragment odpowiedzialny za ekran aparatu — inicjalizacja menedżerów, widoków i logiki kamery.
 */

class CameraFragment : Fragment() {

    // Pole: Kontroler kamery
    private lateinit var cameraController: CameraController

    // Pole: Menedżer ustawień manualnych
    private lateinit var manualSettingsManager: ManualSettingsManager

    // Pole: Efekt migawki (animacja)
    private lateinit var shutterEffect: ShutterEffect

    // Pole: Kontroler zależności trybów
    private lateinit var modeDependencyController: ModeDependencyController

    // Pole: Obsługa touch-focus
    private lateinit var focusHandler: TouchFocusHandler

    // Pole: Widok TextureView (podgląd)
    private lateinit var textureView: TextureView

    // Pole: Widok PreviewView (opcjonalne użycie touch)
    private lateinit var previewView: PreviewView

    // Pole: Suwak ISO (manual)
    private lateinit var isoSeekBar: SeekBar

    // Pole: Przycisk spustu migawki
    private lateinit var shutterButton: View

    // Pole: Overlay czarny dla symulacji migawki
    private lateinit var blackOverlay: View

    // Pole: Flaga trybu manualnego
    private var isManual: Boolean = true // Ustawienie: możliwość zmiany według preferencji

    // Pole: Menedżer wyświetlania popupów ustawień
    private lateinit var settingsOverlayManager: SettingsOverlayManager

    // Pole: Menedżer trybu ostrości (pole klasowe, dostępne dla innych widoków)
    private lateinit var focusModeManager: FocusModeManager

    // Pole: Menedżer apertury
    private lateinit var apertureManager: ApertureManager

    // Pole: Menedżer czasu migawki
    private lateinit var shutterSpeedManager: ShutterSpeedManager

    // Pole: Widok kontrolki apertury (nullable — inicjalizacja opóźniona)
    private var apertureView: ApertureControlView? = null

    // Pole: Widok kontrolki czasu migawki (nullable — inicjalizacja opóźniona)
    private var shutterSpeedView: ShutterSpeedControlView? = null

    // Pole: Kontrolka wskaźnika ostrości (touch indicator)
    private lateinit var focusIndicator: FocusIndicatorView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Obiekt: Inflacja layoutu fragmentu
        return inflater.inflate(R.layout.fragment_camera, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Obiekt: Kontekst fragmentu
        val context = requireContext()

        // Obiekt: Inicjalizacja podstawowych widoków
        textureView = view.findViewById(R.id.textureView)
        previewView = view.findViewById(R.id.preview_view)
        isoSeekBar = view.findViewById(R.id.isoSeekBar)
        shutterButton = view.findViewById(R.id.btn_take_photo)
        blackOverlay = view.findViewById(R.id.blackOverlay) ?: View(context)
        focusIndicator = view.findViewById(R.id.focus_indicator)

        // Obiekt: Inicjalizacja pomocniczych menedżerów
        shutterEffect = ShutterEffect(blackOverlay)
        manualSettingsManager = ManualSettingsManager()

        // Obiekt: Inicjalizacja kontenera popupów ustawień
        val settingsContainer: FrameLayout? = view.findViewById(R.id.settingsPopupContainer)
        settingsOverlayManager = SettingsOverlayManager(requireContext(), settingsContainer ?: FrameLayout(context))

        // Obiekt: Inicjalizacja menedżerów trybów i ustawień
        val rawPlusManager = RawPlusModeManager(context)
        focusModeManager = FocusModeManager(context)
        val whiteBalanceManager = WhiteBalanceManager(context)
        val meteringManager = MeteringModeManager(context)
        val flashManager = FlashModeManager(context)
        val imageFormatManager = ImageFormatManager(context)
        val focusAreaManager = FocusAreaModeManager(context)
        val photoModeManager = PhotoModeManager(context)
        val exposureCompensationManager = ExposureCompensationManager(context)
        val isoManager = IsoManager(context)
        val faceDetectionManager = FaceDetectionManager(context)
        val bitDepthManager = BitDepthManager(context)

        // Obiekt: Inicjalizacja menedżerów apertury i czasu migawki
        apertureManager = ApertureManager(context)
        shutterSpeedManager = ShutterSpeedManager(context)

        // Obiekt: Inicjalizacja kontrolera zależności (przekazanie menedżerów)
        modeDependencyController = ModeDependencyController(
            focusAreaManager = focusAreaManager,
            whiteBalanceManager = whiteBalanceManager,
            meteringManager = meteringManager,
            flashManager = flashManager,
            imageFormatManager = imageFormatManager
        )

        // Obiekt: Inicjalizacja i powiązanie widoków sterujących z menedżerami
        view.findViewById<PhotoModeControlView>(R.id.photoModeControlView)
            ?.bindManager(photoModeManager)

        view.findViewById<FocusModeControlView>(R.id.focusModeControlView)
            ?.init(focusModeManager, modeDependencyController)

        view.findViewById<FocusAreaControlView>(R.id.focusAreaControlView)
            ?.bindManager(focusAreaManager)

        view.findViewById<ExposureCompensationView>(R.id.exposureCompensationView)
            ?.bindManager(exposureCompensationManager)

        view.findViewById<IsoControlView>(R.id.isoControlView)
            ?.bindManager(isoManager)

        view.findViewById<MeteringModeControlView>(R.id.meteringModeControlView)
            ?.bindManager(meteringManager)

        // Obiekt: Integracja Flash Mode z SettingsOverlayManager
        view.findViewById<FlashModeControlView>(R.id.flashModeControlView)
            ?.init(flashManager, settingsOverlayManager)

        view.findViewById<WhiteBalanceControlView>(R.id.whiteBalanceControlView)
            ?.bindManager(whiteBalanceManager)

        view.findViewById<FaceDetectionControlView>(R.id.faceDetectionControlView)
            ?.bindManager(faceDetectionManager)

        view.findViewById<ImageFormatControlView>(R.id.imageFormatControlView)
            ?.bindManager(imageFormatManager)

        view.findViewById<RawPlusToggleView>(R.id.rawPlusToggleView)
            ?.init(rawPlusManager, modeDependencyController)

        view.findViewById<BitDepthControlView>(R.id.bitDepthControlView)
            ?.bindManager(bitDepthManager)

        // Obiekt: Pobranie widoków dla apertury i czasu migawki (inicjalizacja widoków po otwarciu kamery)
        apertureView = view.findViewById(R.id.aperture_control_view)
        shutterSpeedView = view.findViewById(R.id.shutter_speed_control_view)

        // Obiekt: Inicjalizacja kontrolera kamery z callbackiem onCameraReady
        cameraController = CameraController(
            context = context,
            textureView = textureView,
            isManualMode = isManual,
            onCameraReady = { session ->
                // Akcja: Podłączenie sesji manualnych ustawień
                manualSettingsManager.attachSession(session)

                // Akcja: Inicjalizacja widoków apertury i czasu migawki po uruchomieniu kamery
                // (wywołanie initialize musi odbyć się po utworzeniu CameraController,
                //  ponieważ widoki mogą potrzebować dostępu do kontrolera)
                apertureView?.initialize(apertureManager, cameraController)
                shutterSpeedView?.initialize(shutterSpeedManager, cameraController)

                // Miejsce: Aktualizacja dostępnych wartości (apertury / shutter speeds)
                // UWAGA: Jeżeli dostępne są CameraCharacteristics — wywołać tutaj:
                // apertureManager.updateAvailableApertures(characteristics)
                // shutterSpeedManager.updateFromCharacteristics(characteristics)
                // (Komentarz: W tym miejscu należy dopiąć wywołanie po stronie CameraController,
                //            które udostępnia CameraCharacteristics — zależne od implementacji projektu.)
            }
        )

        // Warunek: Otwarcie kamery jeśli TextureView dostępne
        if (textureView.isAvailable) {
            tryOpenCamera()
        } else {
            // Obiekt: Nasłuchiwacz SurfaceTexture
            textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                    tryOpenCamera()
                }

                override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                    // Zdarzenie: Zmiana rozmiaru powierzchni (brak akcji)
                }

                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                    // Zdarzenie: Niszczenie powierzchni (zwolnienie zasobów)
                    return true
                }

                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                    // Zdarzenie: Aktualizacja powierzchni (brak akcji)
                }
            }
        }

        // Obiekt: Konfiguracja manualnych suwaków (ISO)
        if (isManual) {
            isoSeekBar.visibility = View.VISIBLE
            isoSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        // Obiekt: Obliczenie wartości ISO i przekazanie do menedżera
                        val iso = 100 + (progress * 100)
                        manualSettingsManager.updateISO(iso)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    // Zdarzenie: Początek zmiany suwaka (brak akcji)
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    // Zdarzenie: Zakończenie zmiany suwaka (brak akcji)
                }
            })
        } else {
            isoSeekBar.visibility = View.GONE
        }

        // Akcja: Obsługa przycisku spustu migawki
        shutterButton.setOnClickListener {
            shutterEffect.simulate {
                cameraController.captureImage()
            }
        }

        // Obiekt: Inicjalizacja obsługi dotykowego focusu
        focusHandler = TouchFocusHandler(cameraController)

        // Akcja: Touch listener na PreviewView dla touch-focus
        previewView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                focusIndicator.showAt(event.x, event.y)
                focusHandler.handleTouch(event.x, event.y, previewView.width, previewView.height)
            }
            true
        }

        // Obserwacja: Stanów zależności trybów i aktualizacja UI
        observeModeDependencies(view)
    }

    /**
     * Metoda: Obserwacja StateFlow z kontrolera zależności trybów
     * Cel: Aktualizacja stanów UI (enable/disable) dla kontrolek zależnych od trybów
     */
    private fun observeModeDependencies(rootView: View) {
        // Coroutine: Nasłuchiwanie zmian w uiState kontrolera zależności
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                modeDependencyController.uiState.collect { state ->
                    // Akcja: Aktualizacja widoków UI zgodnie ze stanem
                    rootView.findViewById<WhiteBalanceControlView>(R.id.whiteBalanceControlView)
                        ?.isEnabled = state.whiteBalanceEnabled
                    rootView.findViewById<MeteringModeControlView>(R.id.meteringModeControlView)
                        ?.isEnabled = state.meteringEnabled
                    rootView.findViewById<FlashModeControlView>(R.id.flashModeControlView)
                        ?.isEnabled = state.flashEnabled
                    rootView.findViewById<ImageFormatControlView>(R.id.imageFormatControlView)
                        ?.isEnabled = state.imageFormatEnabled
                    rootView.findViewById<FocusAreaControlView>(R.id.focusAreaControlView)
                        ?.isEnabled = state.focusAreaEnabled
                }
            } catch (e: Exception) {
                // Logowanie: Błąd podczas nasłuchiwania stanu (bez zatrzymania aplikacji)
                e.printStackTrace()
            }
        }
    }

    /**
     * Metoda: Próba otwarcia kamery (sprawdzenie uprawnień)
     * Cel: Wywołanie CameraController.openCamera() przy przyznanym uprawnieniu
     */
    private fun tryOpenCamera() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            cameraController.openCamera()
        } else {
            // Opcja: Obsługa braku uprawnień (można dodać requestPermissions)
        }
    }

    override fun onDestroyView() {
        // Akcja: Zwolnienie zasobów kamery
        try {
            cameraController.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        super.onDestroyView()
    }
}

Podłączenie w kodzie głównego UI (np. CameraFragment.kt)
// Obiekt menedżera formatu obrazu
private lateinit var imageFormatManager: ImageFormatManager

// Obiekt menedżera nakładek
private lateinit var settingsOverlayManager: SettingsOverlayManager

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    imageFormatManager = ImageFormatManager(requireContext())
    settingsOverlayManager = SettingsOverlayManager(requireContext())

    val buttonImageFormat = view.findViewById<ImageButton>(R.id.button_image_format)
    buttonImageFormat.setOnClickListener {
        settingsOverlayManager.showImageFormatPopup(buttonImageFormat, imageFormatManager)
    }
}

// Inicjalizacja ISO w onViewCreated
private lateinit var isoModeManager: IsoModeManager

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    isoModeManager = IsoModeManager(requireContext())

    val buttonIso = view.findViewById<ImageButton>(R.id.button_iso)
    val isoControl = IsoControlView(requireContext())
    isoControl.init(isoModeManager, cameraController, settingsOverlayManager)

    buttonIso.setOnClickListener {
        isoControl.performClick()
    }
}

Integracja w UI MeteringMode w CameraFragment.kt
W miejscu, gdzie inicjalizujesz inne kontrolki (IsoControlView, FocusControlView itd.), dodaj:
val meteringModeManager = MeteringModeManager(requireContext())
val meteringModeControl = view.findViewById<MeteringModeControlView>(R.id.metering_mode_control)
meteringModeControl.init(meteringModeManager, cameraController, settingsOverlayManager)



Integracja RawPlus z BitDepthControlView.kt

Masz już w kodzie przygotowaną obsługę RawPlusManager, wystarczy w Activity/Fragment zrobić:

val bitDepthManager = BitDepthManager(this)
val rawPlusManager = RawPlusManager(this, bitDepthManager)

findViewById<RawPlusToggleView>(R.id.raw_plus_toggle).init(rawPlusManager)
findViewById<BitDepthControlView>(R.id.bit_depth_control).apply {
    init(bitDepthManager)
    setRawPlusManager(rawPlusManager)
}

Dodaj metodę do CameraFragment.kt
private fun setupExposureControl(view: View) {
    val labelExposure: TextView = view.findViewById(R.id.labelExposure)
    val seekBarExposure: SeekBar = view.findViewById(R.id.seekBarExposure)

    val minEV = -10
    val maxEV = 10

    seekBarExposure.max = maxEV - minEV
    seekBarExposure.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            val ev = minEV + progress
            val emoji = when {
                ev < 0 -> "🌙"
                ev == 0 -> "🌞"
                else -> "🔆"
            }
            labelExposure.text = "$emoji EV: $ev"
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    })

    val startEV = 0
    seekBarExposure.progress = startEV - minEV
    labelExposure.text = "🌞 EV: $startEV"
}

Wywołaj metodę w onViewCreated
W onViewCreated(view: View, savedInstanceState: Bundle?), po inicjalizacji innych widoków (np. zaraz po isoSeekBar = ...), dopisz:
setupExposureControl(view)

Linia w CameraFragment.kt:
return inflater.inflate(R.layout.fragment_camera, container, false)
sama znajdzie plik fragment_camera.xml w res/layout/

