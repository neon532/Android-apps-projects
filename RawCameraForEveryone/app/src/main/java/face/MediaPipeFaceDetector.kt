package com.rafalgutkowski.rawcamera.face

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mediapipe.components.FrameProcessor
import com.google.mediapipe.framework.PacketGetter
import com.google.mediapipe.formats.proto.DetectionProto
import com.google.mediapipe.glutil.EglManager

// Klasa obsługująca detekcję twarzy przy użyciu MediaPipe
class MediaPipeFaceDetector(context: Context) {

    // Nazwa pliku graficznego grafu MediaPipe (Graph)
    private val graphName = "face_detection_front_cpu.binarypb"

    // Nazwa wejściowego strumienia obrazu
    private val inputStream = "input_video"

    // Nazwa wyjściowego strumienia detekcji
    private val outputStream = "face_detections"

    // Procesor ramki odpowiedzialny za analizę grafu MediaPipe
    private val processor: FrameProcessor

    // Funkcja zwrotna do obsługi wykrytych detekcji
    var onDetectionsReceived: (List<DetectionProto.Detection>) -> Unit = {}

    init {
        // Inicjalizacja kontekstu OpenGL (EGL)
        val eglManager = EglManager(null)

        // Inicjalizacja procesora z grafem, kontekstem EGL oraz nazwami strumieni
        processor = FrameProcessor(
            context,
            eglManager.nativeContext,
            graphName,
            inputStream,
            outputStream
        )

        // Rejestracja nasłuchiwacza pakietów danych ze strumienia wyjściowego
        processor.addPacketCallback(outputStream) { packet ->
            // Odczytanie listy detekcji ze strumienia
            val detections = PacketGetter.getProtoVector(
                packet,
                DetectionProto.Detection.parser()
            )

            // Logowanie liczby wykrytych twarzy (debug)
            Log.d("MediaPipe", "Liczba wykrytych twarzy: ${detections.size}")

            // Przekazanie listy detekcji do zewnętrznego callbacka
            onDetectionsReceived(detections)
        }
    }

    // Wysłanie bitmapy (klatki) do MediaPipe w celu przetworzenia
    fun sendBitmap(bitmap: Bitmap) {
        processor.send(bitmap)
    }
}
