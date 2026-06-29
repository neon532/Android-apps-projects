package com.rafalgutkowski.rescuetheball

import android.content.Context
import android.graphics.*
import android.util.Log

class ImageGenerator(private val context: Context) {

    /**
     * Standardowy obrazek do udostępniania (używany poniżej 100 poziomu)
     */
    fun createShareImage(score: Int): Bitmap {
        return try {
            // Ładowanie tła (logo_game)
            val options = BitmapFactory.Options().apply { inMutable = true }
            val background = BitmapFactory.decodeResource(context.resources, R.drawable.logo_game, options)
                ?: return createFallbackBitmap(score, "RESCUE THE BALL")

            val result = background.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(result)

            val paint = Paint().apply {
                color = Color.WHITE
                textSize = result.width * 0.08f
                typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                setShadowLayer(15f, 0f, 5f, Color.BLACK)
            }

            // Rysujemy wynik (nieco wyżej, aby zrobić miejsce na podpis)
            canvas.drawText("SCORE: $score", result.width / 2f, result.height * 0.82f, paint)

            // DODANO: Podpis dewelopera na dole
            paint.apply {
                textSize = result.width * 0.045f
                alpha = 220 // Lekka przezroczystość dla elegancji
                setShadowLayer(5f, 0f, 2f, Color.BLACK)
            }
            canvas.drawText("Gutkowski Game", result.width / 2f, result.height * 0.94f, paint)

            result
        } catch (e: Exception) {
            Log.e("ImageGenerator", "Błąd tworzenia obrazu: ${e.message}")
            createFallbackBitmap(score, "RESCUE THE BALL")
        }
    }

    /**
     * Punkt 8: Specjalna grafika za osiągnięcie 100 Poziomu
     * Wykorzystuje logo: logo_game_final
     */
    fun createLegendaryShareImage(score: Int): Bitmap {
        return try {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // 1. Ładowanie Twojego logo jako tła (logo_game_final)
            val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_game_final)
            if (logo != null) {
                val scaledLogo = Bitmap.createScaledBitmap(logo, width, height, true)
                canvas.drawBitmap(scaledLogo, 0f, 0f, null)
            } else {
                canvas.drawColor(Color.parseColor("#1A1A1A")) // Ciemne tło jako fallback
            }

            // 2. Konfiguracja pędzla dla "Legendy"
            val paint = Paint().apply {
                color = Color.YELLOW
                textSize = 90f
                typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                setShadowLayer(20f, 0f, 0f, Color.BLACK)
            }

            // Rysujemy napisy górne
            canvas.drawText("ULTIMATE MASTER", width / 2f, 400f, paint)

            paint.textSize = 70f
            paint.color = Color.WHITE
            canvas.drawText("LEVEL 100 REACHED", width / 2f, 520f, paint)

            // Rysujemy wynik
            paint.textSize = 120f
            paint.color = Color.YELLOW
            canvas.drawText("SCORE: $score", width / 2f, 750f, paint)

            // DODANO: Złoty podpis dewelopera na samym dole
            paint.apply {
                textSize = 55f
                color = Color.parseColor("#FFD700") // Kolor złoty
                alpha = 255
                setShadowLayer(10f, 0f, 2f, Color.BLACK)
            }
            canvas.drawText("Gutkowski Game", width / 2f, height - 120f, paint)

            bitmap
        } catch (e: Exception) {
            Log.e("ImageGenerator", "Błąd tworzenia obrazu legendy: ${e.message}")
            createFallbackBitmap(score, "ULTIMATE MASTER")
        }
    }

    /**
     * Zapasowa metoda z podpisem
     */
    private fun createFallbackBitmap(score: Int, title: String): Bitmap {
        val bitmap = Bitmap.createBitmap(500, 500, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.DKGRAY)
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 35f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(title, 250f, 150f, paint)
        canvas.drawText("SCORE: $score", 250f, 250f, paint)

        paint.textSize = 25f
        paint.color = Color.LTGRAY
        canvas.drawText("Developed by Gutkowski Game", 250f, 450f, paint)

        return bitmap
    }
}