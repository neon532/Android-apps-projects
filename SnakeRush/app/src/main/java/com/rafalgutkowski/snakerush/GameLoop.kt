package com.rafalgutkowski.snakerush


import android.view.Choreographer
import kotlin.math.min

class GameLoop(
    private val onUpdate: (dt: Float) -> Unit,
    private val onRender: () -> Unit
) : Choreographer.FrameCallback {

    private val choreographer = Choreographer.getInstance()

    private var running = false
    private var lastFrameTime = 0L

    private val maxDelta = 1f / 30f   // zabezpieczenie przed skokiem czasu

    fun start() {
        if (running) return
        running = true
        lastFrameTime = 0L
        choreographer.postFrameCallback(this)
    }

    fun stop() {
        running = false
        choreographer.removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return

        if (lastFrameTime == 0L) {
            lastFrameTime = frameTimeNanos
            choreographer.postFrameCallback(this)
            return
        }

        var dt = (frameTimeNanos - lastFrameTime) / 1_000_000_000f
        lastFrameTime = frameTimeNanos

        dt = min(dt, maxDelta)

        onUpdate(dt)
        onRender()

        choreographer.postFrameCallback(this)
    }
}