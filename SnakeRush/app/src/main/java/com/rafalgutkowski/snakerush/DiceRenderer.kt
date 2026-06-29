package com.rafalgutkowski.snakerush

import android.graphics.*

class DiceRenderer {

    private val cubePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
    }

    fun draw(canvas: Canvas, d: DiceEntity, size: Float) {
        drawShadow(canvas, d, size)

        canvas.save()
        canvas.translate(d.x, d.y)
        canvas.rotate(d.rotZ)

        drawCube(canvas, size, d)

        canvas.restore()
    }

    private fun drawShadow(canvas: Canvas, d: DiceEntity, size: Float) {
        val scale = (1f - d.z / 600f).coerceIn(0.4f, 1f)
        shadowPaint.alpha = (120 * scale).toInt()

        canvas.save()
        canvas.translate(d.x + size / 2, d.y + size + 20)
        canvas.scale(scale, scale)
        canvas.drawOval(
            -size / 2,
            -size / 6,
            size / 2,
            size / 6,
            shadowPaint
        )
        canvas.restore()
    }

    private fun drawCube(canvas: Canvas, size: Float, d: DiceEntity) {
        cubePaint.color = Color.WHITE
        canvas.drawRoundRect(
            0f, 0f,
            size, size,
            28f, 28f,
            cubePaint
        )
    }
}
