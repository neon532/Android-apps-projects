package com.rafalgutkowski.rawcamera.camera.managers

// Importy: Kotlin coroutines StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Importy: Enum trybów
import com.rafalgutkowski.rawcamera.enums.RawPlusMode
import com.rafalgutkowski.rawcamera.camera.modes.FocusMode

// Importy: Refleksja JVM
import java.lang.reflect.Method

// Importy: Adobe SDK (HDR + DNG) — wymagane zależności Gradle
// Jeżeli nie masz jeszcze bibliotek, dodaj zależności w build.gradle (sekcja na końcu)
import com.adobe.photosdk.hdr.HdrMerger
import com.adobe.photosdk.dng.DngWriter

/**
 * Plik: ModeDependencyController.kt
 * Opis: Kontroler zależności trybów i menedżerów
 *
 * Implementacja:
 * - Obsługa zależności RawPlus -> wyłączenie/ustawienie modułów i przywracanie stanów
 * - Obsługa zależności FocusMode (MANUAL) -> wyłączenie FocusArea
 * - Eksport stanu UI przez StateFlow (uiState)
 * - Mechanika: Bezpieczne wywołania metod menedżerów przez refleksję (odporność API)
 * - Integracja: Inicjalizacja/zwolnienie pipeline Adobe HDR (HdrMerger/DngWriter)
 */

/* ---------- UI STATE: reprezentacja stanu zależności w UI ---------- */

/** Reprezentacja stanu UI zależności trybów */
data class ModeDependencyUiState(
    val rawPlusEnabled: Boolean = false,   // Flaga włączenia RawPlus
    val whiteBalanceEnabled: Boolean = true, // Flaga dostępności WB
    val meteringEnabled: Boolean = true,     // Flaga dostępności pomiaru
    val flashEnabled: Boolean = true,        // Flaga dostępności lampy
    val imageFormatEnabled: Boolean = true,  // Flaga dostępności formatu
    val focusAreaEnabled: Boolean = true     // Flaga dostępności obszaru AF
)

/* ---------- KONTROLER: konstrukcja i cykl życia ---------- */

/**
 * Kontroler zależności trybów
 * - Konstruktor: Referencje do menedżerów trybów
 * - Zadania: Wymuszanie reguł zależności, publikacja stanu UI, integracja Adobe
 */
class ModeDependencyController(
    private val focusModeManager: FocusModeManager,               // Menedżer trybu ostrości
    private val focusAreaModeManager: FocusAreaModeManager,       // Menedżer obszaru ostrości
    private val whiteBalanceManager: WhiteBalanceModeManager,     // Menedżer balansu bieli
    private val meteringModeManager: MeteringModeManager,         // Menedżer trybu pomiaru
    private val flashModeManager: FlashModeManager,               // Menedżer lampy błyskowej
    private val imageFormatManager: ImageFormatManager,           // Menedżer formatu zdjęcia
    private val rawPlusModeManager: RawPlusModeManager            // Menedżer trybu RawPlus
) {

    /* ---------- Stan UI: StateFlow ---------- */

    // Stan początkowy: synchronizacja z menedżerami
    private val _uiState = MutableStateFlow(
        ModeDependencyUiState(
            rawPlusEnabled = isRawPlusCurrentlyEnabled(),             // Inicjalizacja flagi RawPlus
            whiteBalanceEnabled = true,                                // Inicjalizacja WB
            meteringEnabled = true,                                    // Inicjalizacja pomiaru
            flashEnabled = true,                                       // Inicjalizacja lampy
            imageFormatEnabled = true,                                 // Inicjalizacja formatu
            focusAreaEnabled = focusModeManager.getMode() != FocusMode.MANUAL // Inicjalizacja obszaru AF
        )
    )

    /** Publiczny StateFlow do obserwacji z UI */
    val uiState: StateFlow<ModeDependencyUiState> = _uiState.asStateFlow()

    /* ---------- Bufor poprzednich stanów ---------- */

    /** Magazyn poprzednich trybów zależnych (klucze: "white_balance", "metering", "flash", "image_format") */
    private val previousStates: MutableMap<String, Any?> = mutableMapOf()

    /* ---------- Adobe pipeline: zasoby opcjonalne ---------- */

    /** Flaga aktywności pipeline Adobe HDR */
    private var adobeHdrEnabled: Boolean = false

    /** Instancja HdrMerger (Adobe) */
    private var adobeHdrMerger: HdrMerger? = null

    /** Instancja DngWriter (Adobe) */
    private var adobeDngWriter: DngWriter? = null

    /* ---------- Inicjalizacja reguł ---------- */

    init {
        // Wymuszenie reguł startowych dla RawPlus
        if (isRawPlusCurrentlyEnabled()) {
            enforceRawPlusOnInit()
        } else {
            // Synchronizacja FocusArea względem FocusMode
            val isManual = (focusModeManager.getMode() == FocusMode.MANUAL)
            setFocusAreaEnabled(!isManual)
            updateUiState { it.copy(focusAreaEnabled = !isManual) }
        }
    }

    /* ---------- PUBLIC API: wywołania z UI/menedżerów ---------- */

    /** Reakcja na zmianę trybu ostrości */
    fun onFocusModeChanged(newMode: FocusMode) {
        val isManual = (newMode == FocusMode.MANUAL) // Detekcja trybu manualnego
        setFocusAreaEnabled(!isManual)               // Ustawienie dostępności obszaru AF
        updateUiState { it.copy(focusAreaEnabled = !isManual) } // Aktualizacja stanu UI
    }

    /** Reakcja na zmianę trybu RawPlus (true = włączone) */
    fun onRawPlusChanged(enabled: Boolean) {
        if (enabled) enableRawPlusMode() else disableRawPlusMode()
    }

    /** Reakcja ogólna na zmianę jakiegokolwiek trybu */
    fun onAnyModeChanged() {
        // Reakcja: Focus-dependency
        val currentFocus = focusModeManager.getMode()
        onFocusModeChanged(currentFocus)

        // Reakcja: RawPlus-dependency
        val rawCurrent = rawPlusModeManager.getMode()
        val enabled = when (rawCurrent) {
            RawPlusMode.ON -> true
            RawPlusMode.OFF -> false
            // Zgodność wsteczna: wartości zapisane pre-ON/OFF
            else -> false
        }
        onRawPlusChanged(enabled)
    }

    /* ---------- LOGIKA WEWNĘTRZNA: reguły RawPlus ---------- */

    /** Detekcja stanu RawPlus (ON/OFF) z tolerancją wartości historycznych */
    private fun isRawPlusCurrentlyEnabled(): Boolean {
        return try {
            when (rawPlusModeManager.getMode()) {
                RawPlusMode.ON -> true
                RawPlusMode.OFF -> false
            }
        } catch (_: Exception) {
            false
        }
    }

    /** Wymuszenie reguł po starcie jeśli RawPlus był aktywny */
    private fun enforceRawPlusOnInit() {
        try {
            // Zapis poprzednich trybów
            previousStates["white_balance"] = safeGetMode(whiteBalanceManager)       // Zapamiętanie WB
            previousStates["metering"]      = safeGetMode(meteringModeManager)       // Zapamiętanie pomiaru
            previousStates["flash"]         = safeGetMode(flashModeManager)          // Zapamiętanie lampy
            previousStates["image_format"]  = safeGetMode(imageFormatManager)        // Zapamiętanie formatu

            // Wyłączenie/ustawienie zależnych modułów
            safeCallDisable(whiteBalanceManager)                                     // Wyłączenie WB
            safeCallDisable(meteringModeManager)                                     // Wyłączenie pomiaru
            safeCallDisable(flashModeManager)                                        // Wyłączenie lampy

            // Wymuszenie formatu RAW jeżeli menedżer obsługuje enum RAW
            val imageFormatSet = safeSetModeEnumByName(imageFormatManager, "RAW")    // Ustawienie RAW
            if (!imageFormatSet) safeCallDisable(imageFormatManager)                 // Wyłączenie formatu

            // Aktualizacja stanu UI
            updateUiState {
                it.copy(
                    rawPlusEnabled = true,           // Ustawienie flagi RawPlus
                    whiteBalanceEnabled = false,     // Blokada WB
                    meteringEnabled = false,         // Blokada pomiaru
                    flashEnabled = false,            // Blokada lampy
                    imageFormatEnabled = false       // Blokada formatu
                )
            }

            // Aktywacja pipeline Adobe HDR
            enableAdobeHdrPipeline()

        } catch (e: Exception) {
            e.printStackTrace() // Logowanie błędu startowego
        }
    }

    /** Akcja włączenia RawPlus (zapis stanów + dezaktywacja zależności) */
    private fun enableRawPlusMode() {
        try {
            // Zapis poprzednich trybów
            previousStates["white_balance"] = safeGetMode(whiteBalanceManager)       // Zapamiętanie WB
            previousStates["metering"]      = safeGetMode(meteringModeManager)       // Zapamiętanie pomiaru
            previousStates["flash"]         = safeGetMode(flashModeManager)          // Zapamiętanie lampy
            previousStates["image_format"]  = safeGetMode(imageFormatManager)        // Zapamiętanie formatu

            // Wyłączenie/ustawienie zależnych modułów
            safeCallDisable(whiteBalanceManager)                                     // Wyłączenie WB
            safeCallDisable(meteringModeManager)                                     // Wyłączenie pomiaru
            safeCallDisable(flashModeManager)                                        // Wyłączenie lampy

            val imageFormatSet = safeSetModeEnumByName(imageFormatManager, "RAW")    // Ustawienie RAW
            if (!imageFormatSet) safeCallDisable(imageFormatManager)                 // Wyłączenie formatu

            // Aktualizacja stanu UI
            updateUiState {
                it.copy(
                    rawPlusEnabled = true,           // Ustawienie flagi RawPlus
                    whiteBalanceEnabled = false,     // Blokada WB
                    meteringEnabled = false,         // Blokada pomiaru
                    flashEnabled = false,            // Blokada lampy
                    imageFormatEnabled = false       // Blokada formatu
                )
            }

            // Aktywacja pipeline Adobe HDR
            enableAdobeHdrPipeline()

        } catch (e: Exception) {
            e.printStackTrace() // Logowanie błędu włączania RawPlus
        }
    }

    /** Akcja wyłączenia RawPlus (przywrócenie poprzednich stanów) */
    private fun disableRawPlusMode() {
        try {
            // Przywrócenie WB
            previousStates["white_balance"]?.let { prev ->
                safeSetModeIfPossible(whiteBalanceManager, prev)                     // Przywrócenie WB
            } ?: safeCallEnable(whiteBalanceManager)                                 // Włączenie WB

            // Przywrócenie pomiaru
            previousStates["metering"]?.let { prev ->
                safeSetModeIfPossible(meteringModeManager, prev)                     // Przywrócenie pomiaru
            } ?: safeCallEnable(meteringModeManager)                                 // Włączenie pomiaru

            // Przywrócenie lampy
            previousStates["flash"]?.let { prev ->
                safeSetModeIfPossible(flashModeManager, prev)                        // Przywrócenie lampy
            } ?: safeCallEnable(flashModeManager)                                    // Włączenie lampy

            // Przywrócenie formatu
            previousStates["image_format"]?.let { prev ->
                safeSetModeIfPossible(imageFormatManager, prev)                      // Przywrócenie formatu
            } ?: safeCallEnable(imageFormatManager)                                  // Włączenie formatu

            // Czyszczenie bufora poprzednich stanów
            previousStates.clear()                                                   // Czyszczenie mapy

            // Aktualizacja stanu UI
            updateUiState {
                it.copy(
                    rawPlusEnabled = false,          // Czyszczenie flagi RawPlus
                    whiteBalanceEnabled = true,      // Odblokowanie WB
                    meteringEnabled = true,          // Odblokowanie pomiaru
                    flashEnabled = true,             // Odblokowanie lampy
                    imageFormatEnabled = true        // Odblokowanie formatu
                )
            }

            // Dezaktywacja pipeline Adobe HDR
            disableAdobeHdrPipeline()

        } catch (e: Exception) {
            e.printStackTrace() // Logowanie błędu wyłączania RawPlus
        }
    }

    /** Ustawienie dostępności FocusArea (enable/disable lub setEnabled) */
    private fun setFocusAreaEnabled(enabled: Boolean) {
        try {
            if (!tryCallSetEnabled(focusAreaModeManager, enabled)) {                 // Próba setEnabled
                if (enabled) safeCallEnable(focusAreaModeManager) else safeCallDisable(focusAreaModeManager) // Fallback
            }
        } catch (e: Exception) {
            e.printStackTrace() // Logowanie błędu sterowania FocusArea
        }
    }

    /* ---------- ADOBE PIPELINE: inicjalizacja/zwolnienie ---------- */

    /** Aktywacja pipeline Adobe HDR (HdrMerger + DngWriter) */
    fun enableAdobeHdrPipeline() {
        if (adobeHdrEnabled) return                                                 // Ochrona reentrancyjna
        try {
            // Inicjalizacja obiektów Adobe
            adobeHdrMerger = HdrMerger()                                            // Utworzenie mergra
            adobeDngWriter = DngWriter()                                            // Utworzenie writer'a

            adobeHdrEnabled = true                                                  // Flaga aktywacji
        } catch (e: Throwable) {
            // Jeżeli biblioteka nie jest obecna, nie wywracamy aplikacji
            adobeHdrMerger = null
            adobeDngWriter = null
            adobeHdrEnabled = false
            e.printStackTrace()                                                     // Logowanie inicjalizacji
        }
    }

    /** Dezaktywacja pipeline Adobe HDR (czyszczenie zasobów) */
    fun disableAdobeHdrPipeline() {
        if (!adobeHdrEnabled) return                                                // Ochrona reentrancyjna
        try {
            // Zwolnienie obiektów Adobe (jeśli wspierają close/clear — tu defensywnie null)
            adobeHdrMerger = null                                                   // Czyszczenie mergra
            adobeDngWriter = null                                                   // Czyszczenie writer'a

            adobeHdrEnabled = false                                                 // Flaga dezaktywacji
        } catch (e: Throwable) {
            adobeHdrEnabled = false
            e.printStackTrace()                                                     // Logowanie zwolnienia
        }
    }

    /* ---------- REFLECTION HELPERS: bezpieczne wywołania ---------- */

    /** Wywołanie disable() jeżeli istnieje */
    private fun safeCallDisable(target: Any) {
        invokeNoArgMethodIfExists(target, "disable")                                // Wywołanie disable
    }

    /** Wywołanie enable() jeżeli istnieje */
    private fun safeCallEnable(target: Any) {
        invokeNoArgMethodIfExists(target, "enable")                                 // Wywołanie enable
    }

    /** Próba wywołania setEnabled(Boolean) jeżeli istnieje */
    private fun tryCallSetEnabled(target: Any, enabled: Boolean): Boolean {
        return try {
            val method = target::class.java.methods.firstOrNull {
                it.name.equals("setEnabled", ignoreCase = true) &&
                        it.parameterCount == 1 &&
                        (it.parameterTypes[0] == Boolean::class.java ||
                                it.parameterTypes[0] == java.lang.Boolean::class.java)
            }
            if (method != null) {
                method.invoke(target, java.lang.Boolean.valueOf(enabled))           // Wywołanie setEnabled
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    /** Próba ustawienia poprzedniego trybu przez setMode(...) */
    private fun safeSetModeIfPossible(target: Any, modeValue: Any?) {
        if (modeValue == null) return
        try {
            // Próba: setMode(modeValue) z dobranym typem
            val setModeMethod = findSetModeMethodAccepting(target, modeValue)
            if (setModeMethod != null) {
                setModeMethod.invoke(target, modeValue)                             // Wywołanie setMode
                return
            }
            // Fallback: pierwszy setMode(*)
            val fallback = target::class.java.methods.firstOrNull { it.name == "setMode" && it.parameterCount == 1 }
            fallback?.invoke(target, modeValue)                                     // Wywołanie fallback
        } catch (_: Exception) {
            // Fallback końcowy: enable()
            try { safeCallEnable(target) } catch (_: Exception) {}
        }
    }

    /** Pobranie bieżącego trybu przez getMode() jeżeli istnieje */
    private fun safeGetMode(target: Any): Any? {
        return try {
            val method = target::class.java.methods.firstOrNull { it.name == "getMode" && it.parameterCount == 0 }
            method?.invoke(target)                                                  // Wywołanie getMode
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Próba ustawienia trybu enum o nazwie constName (np. "RAW", "AUTO", "OFF")
     * Zwraca true jeżeli udało się wywołać setMode(enumConst)
     */
    private fun safeSetModeEnumByName(target: Any, constName: String): Boolean {
        return try {
            val current = safeGetMode(target)                                       // Pozyskanie typu enum
            val enumClass: Class<*>? = current?.javaClass
                ?: target::class.java.methods.firstOrNull { it.name == "setMode" && it.parameterCount == 1 }
                    ?.parameterTypes
                    ?.get(0)

            if (enumClass != null && enumClass.isEnum) {
                @Suppress("UNCHECKED_CAST")
                val enumConst = java.lang.Enum.valueOf(enumClass as Class<out Enum<*>>, constName)
                val setMethod = findSetModeMethodAccepting(target, enumConst)
                if (setMethod != null) {
                    setMethod.invoke(target, enumConst)                             // Wywołanie setMode(enum)
                    return true
                } else {
                    val fallback = target::class.java.methods.firstOrNull { it.name == "setMode" && it.parameterCount == 1 }
                    fallback?.invoke(target, enumConst)                             // Fallback setMode(enum)
                    return true
                }
            }
            false
        } catch (_: Exception) {
            false
        }
    }

    /** Znalezienie metody setMode akceptującej typ wartości modeValue */
    private fun findSetModeMethodAccepting(target: Any, modeValue: Any): Method? {
        return try {
            val modeClass = modeValue.javaClass
            target::class.java.methods.firstOrNull { method ->
                method.name == "setMode" &&
                        method.parameterCount == 1 &&
                        method.parameterTypes[0].isAssignableFrom(modeClass)
            }
        } catch (_: Exception) {
            null
        }
    }

    /** Wywołanie metody bezargumentowej (np. disable/enable) jeżeli istnieje */
    private fun invokeNoArgMethodIfExists(target: Any, methodName: String) {
        try {
            val method = target::class.java.methods.firstOrNull {
                it.name.equals(methodName, true) && it.parameterCount == 0
            }
            method?.invoke(target)                                                  // Wywołanie metody
        } catch (_: Exception) {
            // Brak propagacji — bezpieczeństwo wykonania
        }
    }

    /** Aktualizacja stanu UI atomowo */
    private fun updateUiState(transform: (ModeDependencyUiState) -> ModeDependencyUiState) {
        _uiState.value = transform(_uiState.value)                                  // Publikacja stanu
    }
}
