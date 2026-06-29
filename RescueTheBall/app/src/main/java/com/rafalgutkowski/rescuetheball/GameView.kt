package com.rafalgutkowski.rescuetheball

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * KOMPONENT: WIDOK_GRY
 * OBIEKT: ZARZĄDZANIE_EKRANEM_I_RENDEROWANIEM
 */
class GameView(context: Context, private val mainActivity: MainActivity) : SurfaceView(context), Runnable {

    // --- SEKCJA: STAN_WĄTKU_I_ZASOBY ---
    @Volatile private var isPlaying = false
    private var thread: Thread? = null
    private var bgBitmap: Bitmap? = null
    private var bgBitmapBnw: Bitmap? = null
    private val surfaceHolder: SurfaceHolder = holder

    // --- SEKCJA: IKONY_INTERFEJSU ---
    private var imgClockActive: Bitmap? = null
    private var imgClockInactive: Bitmap? = null

    // --- SEKCJA: OBIEKTY_GRY_I_RENDERERY ---
    lateinit var paddle: Paddle
    lateinit var engine: GameEngine
    private var ballRenderer: BallRenderer = BallRenderer()
    private val shapeDrawer = ShapeDrawer()
    var currentShapeIndex = 0

    // --- SEKCJA: STAN_STEROWANIA ---
    private var isLeft = false
    private var isRight = false
    private val leftBtnCenter = PointF()
    private val rightBtnCenter = PointF()
    var btnRadius = 130f

    // --- SEKCJA: POZYCJE_UI ---
    private val pauseBtnRect = RectF()
    private val clockPos = PointF()

    init {
        // INSTRUKCJA: INICJALIZACJA_SILNIKA
        engine = GameEngine(mainActivity) { finalScore ->
            mainActivity.gameOver(finalScore)
        }
    }

    /**
     * FUNKCJA: KONFIGURACJA_GEOMETRII_EKRANU
     */
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        paddle = Paddle(w, h)
        val centerX = w / 2f

        // PARAMETR: POZYCJE_PRZYCISKÓW_STEROWANIA
        leftBtnCenter.set(200f, h - 230f)
        rightBtnCenter.set(w - 200f, h - 230f)

        // PARAMETR: POZYCJA_ZEGARA_SLOW_MO
        clockPos.set(centerX, h - 350f)

        // PARAMETR: OBSZAR_PRZYCISKU_PAUSE
        pauseBtnRect.set(centerX - 150f, h - 160f, centerX + 150f, h - 40f)

        // CZYNNOŚĆ: ŁADOWANIE_GRAFIKI
        loadBackgrounds(w, h)
        imgClockActive = loadClockIcon("clock_slow_motion_active")
        imgClockInactive = loadClockIcon("clock_slow_motion_inactive")
    }

    /**
     * CZYNNOŚĆ: GŁÓWNA_PĘTLA_WĄTKU
     */
    override fun run() {
        while (isPlaying) {
            // WARUNEK: WERYFIKACJA_DOSTĘPNOŚCI_POWIERZCHNI
            // (ROZWIĄZANIE_PROBLEMU: ILLEGAL_STATE_EXCEPTION)
            if (!surfaceHolder.surface.isValid) continue

            val now = System.currentTimeMillis()
            if (mainActivity.gameActive) {
                if (::paddle.isInitialized) {
                    val paddleSpeed = if (engine.isSlowMotionActive) 7f else 13f
                    paddle.update(isLeft, isRight, engine.level, paddleSpeed)
                }
                engine.update(now, paddle)

                // CZYNNOŚĆ: AKTUALIZACJA_INTERFEJSU_XML
                mainActivity.runOnUiThread {
                    mainActivity.updateXML_UI(engine.score, engine.level, engine.lives)
                }
            }
            // INSTRUKCJA: WYWOŁANIE_RENDEROWANIA
            render()

            try { Thread.sleep(16) } catch (e: Exception) {}
        }
    }

    /**
     * FUNKCJA: GENEROWANIE_OBRAZU
     */
    private fun render() {
        // WARUNEK: ZABEZPIECZENIE_POWIERZCHNI
        if (!surfaceHolder.surface.isValid) return

        // OBIEKT: PŁÓTNO_GRAFICZNE
        val canvas = try { surfaceHolder.lockCanvas() } catch (e: Exception) { null }

        if (canvas != null) {
            try {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)

                // LOGIKA: WYBÓR_TŁA_I_FILTRA_KOLORÓW
                if (engine.isSlowMotionActive) {
                    bgBitmapBnw?.let { canvas.drawBitmap(it, 0f, 0f, null) } ?: canvas.drawColor(Color.BLACK)
                    val cm = ColorMatrix().apply { setSaturation(0f) }
                    paint.colorFilter = ColorMatrixColorFilter(cm)
                } else {
                    bgBitmap?.let { canvas.drawBitmap(it, 0f, 0f, null) } ?: canvas.drawColor(Color.parseColor("#0A0E14"))
                }

                // CZYNNOŚĆ: RYSOWANIE_PALETKI
                if (::paddle.isInitialized) paddle.draw(canvas, paint)

                // CZYNNOŚĆ: RYSOWANIE_KULEK
                synchronized(engine.balls) {
                    val currentTime = System.currentTimeMillis()
                    for (ball in engine.balls) ballRenderer.render(canvas, ball, currentTime, paint)
                }

                // CZYNNOŚĆ: RYSOWANIE_CZĄSTECZEK_EFEKTÓW
                engine.particleSystem.draw(canvas, paint)

                // RESET: FILTR_KOLORÓW
                paint.colorFilter = null

                // INSTRUKCJA: RYSOWANIE_WARSTW_UI
                drawControls(canvas)
                drawHUD(canvas)

            } finally {
                // CZYNNOŚĆ: ZWOLNIENIE_PŁÓTNA
                try { surfaceHolder.unlockCanvasAndPost(canvas) } catch (e: Exception) {}
            }
        }
    }

    /**
     * FUNKCJA: RYSOWANIE_STATYSTYK_I_ŻYĆ
     */
    private fun drawHUD(canvas: Canvas) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 55f
            typeface = Typeface.DEFAULT_BOLD
        }

        // OBIEKT: SYMBOL_SERCA
        val heartSymbol = if (engine.isSlowMotionActive) "🤍" else "❤️"
        val startX = width - 280f
        val startY = 180f

        // PĘTLA: GENEROWANIE_IKON_ŻYCIA
        for (i in 0 until engine.lives.coerceAtMost(9)) {
            val posX = startX + (i % 3) * 75f
            val posY = startY + (i / 3) * 70f
            canvas.drawText(heartSymbol, posX, posY, paint)
        }
        drawSlowMoIndicator(canvas)
    }

    /**
     * FUNKCJA: WSKAŹNIK_SPOWOLNIENIA
     */
    private fun drawSlowMoIndicator(canvas: Canvas) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val isReady = engine.slowMoCharge >= 1.0f

        // OBIEKT: BITMAPA_ZEGARA
        val clockBitmap = if (isReady) imgClockActive else imgClockInactive
        clockBitmap?.let {
            canvas.drawBitmap(it, clockPos.x - it.width/2f, clockPos.y - it.height/2f, null)
        }

        // WARUNEK: LICZNIK_AKTYWNEGO_TRYBU
        if (engine.isSlowMotionActive) {
            val remaining = ((8000L - (System.currentTimeMillis() - engine.slowMoTimer)) / 1000 + 1).coerceAtLeast(0)
            paint.color = Color.WHITE
            paint.textSize = 60f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("${remaining}s", clockPos.x, clockPos.y + 110f, paint)
        }

        // WARUNEK: PIERŚCIEŃ_ŁADOWANIA
        if (!isReady && !engine.isSlowMotionActive) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 10f
            paint.color = Color.CYAN
            val arcRect = RectF(clockPos.x - 85f, clockPos.y - 85f, clockPos.x + 85f, clockPos.y + 85f)
            canvas.drawArc(arcRect, -90f, engine.slowMoCharge * 360f, false, paint)
        }
    }

    /**
     * FUNKCJA: RYSOWANIE_ELEMENTÓW_STEROWANIA
     */
    private fun drawControls(canvas: Canvas) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // OBIEKT: PRZYCISK_PAUSE
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(160, 100, 100, 100)
        canvas.drawRoundRect(pauseBtnRect, 15f, 15f, paint)

        // OBIEKT: TEKST_PAUSE
        paint.color = Color.WHITE
        paint.textSize = 35f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("PAUSE", pauseBtnRect.centerX(), pauseBtnRect.centerY() + 12f, paint)

        // OBIEKT: ELEMENTY_GRAFICZNE_PRZYCISKÓW_BOCZNYCH
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f
        paint.color = mainActivity.getStrokeColor()
        shapeDrawer.drawShape(canvas, leftBtnCenter.x, leftBtnCenter.y, btnRadius, currentShapeIndex, paint)
        shapeDrawer.drawShape(canvas, rightBtnCenter.x, rightBtnCenter.y, btnRadius, currentShapeIndex, paint)
    }

    /**
     * CZYNNOŚĆ: OBSŁUGA_DOTYKU_EKRANU
     */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val action = event.actionMasked

        // PĘTLA: ANALIZA_PUNKTÓW_MULTI_TOUCH
        for (i in 0 until event.pointerCount) {
            val tx = event.getX(i)
            val ty = event.getY(i)

            when (action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    // WARUNEK: KLIKNIĘCIE_PAUSE
                    if (pauseBtnRect.contains(tx, ty)) {
                        mainActivity.playClickSound()
                        mainActivity.runOnUiThread { mainActivity.showMenu() }
                        return true
                    }

                    // WARUNEK: AKTYWACJA_SLOW_MO
                    val distToClock = sqrt((tx - clockPos.x).pow(2) + (ty - clockPos.y).pow(2))
                    if (distToClock < 110f) {
                        mainActivity.playClickSound()
                        engine.activateSlowMotion()
                        return true
                    }

                    // WARUNEK: STEROWANIE_RUCHEM
                    if (isTouchInsideBtn(tx, ty, leftBtnCenter)) {
                        mainActivity.playClickSound()
                        isLeft = true
                    }
                    if (isTouchInsideBtn(tx, ty, rightBtnCenter)) {
                        mainActivity.playClickSound()
                        isRight = true
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val upIdx = event.actionIndex
                    val ux = event.getX(upIdx)
                    val uy = event.getY(upIdx)

                    if (isTouchInsideBtn(ux, uy, leftBtnCenter)) isLeft = false
                    if (isTouchInsideBtn(ux, uy, rightBtnCenter)) isRight = false
                }
            }
        }

        // RESET: STAN_RUCHU_PRZY_ZWOLNIENIU_DOTYKU
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            isLeft = false
            isRight = false
        }
        return true
    }

    /**
     * FUNKCJA: WERYFIKACJA_OBSZARU_DOTYKU
     */
    private fun isTouchInsideBtn(x: Float, y: Float, center: PointF) =
        sqrt((x - center.x).pow(2) + (y - center.y).pow(2)) < btnRadius + 80f

    /**
     * CZYNNOŚĆ: ŁADOWANIE_IKONY_ZEGARA
     */
    private fun loadClockIcon(name: String): Bitmap? {
        val id = resources.getIdentifier(name, "drawable", context.packageName)
        return if (id != 0) Bitmap.createScaledBitmap(BitmapFactory.decodeResource(resources, id), 130, 130, true) else null
    }

    /**
     * CZYNNOŚĆ: ŁADOWANIE_TEKSTUR_TŁA
     */
    private fun loadBackgrounds(w: Int, h: Int) {
        try {
            val resId = resources.getIdentifier("background", "drawable", context.packageName)
            if (resId != 0) bgBitmap = Bitmap.createScaledBitmap(BitmapFactory.decodeResource(resources, resId), w, h, true)
            val resIdBnw = resources.getIdentifier("background_bnw", "drawable", context.packageName)
            if (resIdBnw != 0) bgBitmapBnw = Bitmap.createScaledBitmap(BitmapFactory.decodeResource(resources, resIdBnw), w, h, true)
        } catch (e: Exception) {}
    }

    /**
     * CZYNNOŚĆ: WZNOWIENIE_WĄTKU_GRY
     */
    fun resume() { isPlaying = true; thread = Thread(this); thread?.start() }

    /**
     * CZYNNOŚĆ: ZATRZYMANIE_WĄTKU_GRY
     */
    fun pause() {
        isPlaying = false
        try { thread?.join() } catch (e: Exception) {}
    }

    /**
     * FUNKCJA: AKTUALIZACJA_POZYCJI_PALETKI
     */
    fun updatePaddleHeight(progress: Int) {
        if (!::paddle.isInitialized) return
        val minY = height * 0.45f
        val maxY = height - 250f
        paddle.y = maxY - (progress / 100f * (maxY - minY))
    }
}