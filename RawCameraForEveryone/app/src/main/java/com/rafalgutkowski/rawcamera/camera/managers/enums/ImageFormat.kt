package com.rafalgutkowski.rawcamera.camera.managers.enums

/**
 * Enum trybu zapisu obrazu
 * Wartości: JPEG, RAW, YUV, RAW+JPEG
 */
enum class ImageFormat {
    // Kompresja stratna, mały rozmiar pliku
    JPEG,

    // Dane surowe z matrycy
    RAW,

    // Format nieskompresowany, 4:2:0
    YUV,

    // Hybryda: RAW + JPEG w jednej serii
    RAW_JPEG
}
