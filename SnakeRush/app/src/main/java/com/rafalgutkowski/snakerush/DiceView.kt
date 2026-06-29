class DiceView(context: Context) : View(context), Choreographer.FrameCallback {

    private lateinit var dice: DiceEntity
    private val renderer = DiceRenderer()
    private lateinit var physics: DicePhysics
    private val haptics = HapticsManager(context)

    private var lastTime = 0L

    fun throwDice(power: Float) {
        dice = DiceEntity(
            x = width / 2f,
            y = height / 2f,
            z = 600f * power,
            vx = 1400f * power,
            vy = -1100f * power,
            vz = 2000f * power,
            rotX = 0f,
            rotY = 0f,
            rotZ = 0f,
            result = (1..6).random()
        )
        physics = DicePhysics(width.toFloat(), height.toFloat())
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun doFrame(time: Long) {
        if (lastTime == 0L) lastTime = time
        val dt = (time - lastTime) / 1_000_000_000f
        lastTime = time

        physics.update(dice, dt)

        if (physics.shouldSettle(dice)) {
            dice.rolling = false
        }

        invalidate()
        if (dice.rolling)
            Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDraw(canvas: Canvas) {
        renderer.draw(canvas, dice, 180f)
    }
}
