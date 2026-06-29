package com.rafalgutkowski.snakerush



class ReplayRecorder {

    private val frames = mutableListOf<ReplayFrame>()
    private var currentTime = 0f
    private var recording = false

    fun start() {
        frames.clear()
        currentTime = 0f
        recording = true
    }

    fun stop() {
        recording = false
    }

    fun record(dice: DiceEntity, dt: Float) {
        if (!recording) return

        currentTime += dt

        frames.add(
            ReplayFrame(
                time = currentTime,
                x = dice.x,
                y = dice.y,
                z = dice.z,
                rotX = dice.rotX,
                rotY = dice.rotY,
                rotZ = dice.rotZ
            )
        )
    }

    fun getFrames(): List<ReplayFrame> = frames.toList()
}