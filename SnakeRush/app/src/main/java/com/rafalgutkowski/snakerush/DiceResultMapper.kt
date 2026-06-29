package com.rafalgutkowski.snakerush



import kotlin.math.abs
import kotlin.math.roundToInt

object DiceResultMapper {

    fun resultToRotation(result: Int): Pair<Float, Float> {
        return when (result) {
            1 -> 0f to 0f
            2 -> 90f to 0f
            3 -> 0f to 90f
            4 -> 0f to -90f
            5 -> -90f to 0f
            6 -> 180f to 0f
            else -> 0f to 0f
        }
    }

    fun rotationToResult(rotX: Float, rotY: Float): Int {
        val rx = normalize(rotX)
        val ry = normalize(rotY)

        return when {
            close(rx, 0f) && close(ry, 0f) -> 1
            close(rx, 90f) -> 2
            close(ry, 90f) -> 3
            close(ry, -90f) -> 4
            close(rx, -90f) -> 5
            close(rx, 180f) -> 6
            else -> 1
        }
    }

    private fun normalize(angle: Float): Float {
        var a = angle % 360f
        if (a < 0) a += 360f
        return (a / 90f).roundToInt() * 90f
    }

    private fun close(a: Float, b: Float): Boolean =
        abs(a - b) < 10f
}