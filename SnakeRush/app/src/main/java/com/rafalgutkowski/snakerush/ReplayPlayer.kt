package com.rafalgutkowski.snakerush



import kotlin.math.min

class ReplayPlayer {

    private var frames: List<ReplayFrame> = emptyList()
    private var time = 0f
    private var playing = false
    private var index = 0

    fun load(frames: List<ReplayFrame>) {
        this.frames = frames
        time = 0f
        index = 0
    }

    fun start() {
        playing = true
        time = 0f
        index = 0
    }

    fun stop() {
        playing = false
    }

    fun update(dice: DiceEntity, dt: Float) {
        if (!playing || frames.isEmpty()) return

        time += dt

        while (index < frames.lastIndex &&
            frames[index + 1].time <= time
        ) {
            index++
        }

        val frame = frames[min(index, frames.lastIndex)]

        dice.x = frame.x
        dice.y = frame.y
        dice.z = frame.z
        dice.rotX = frame.rotX
        dice.rotY = frame.rotY
        dice.rotZ = frame.rotZ

        if (index >= frames.lastIndex) {
            playing = false
        }
    }
}