package com.rafalgutkowski.snakerush

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class PowerRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var power = 0f
        private set

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 12f
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawArc(
            20f, 20f,
            width - 20f, height - 20f,
            -90f,
            360f * power,
            false,
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> startCharge()
            MotionEvent.ACTION_UP -> release()
        }
        return true
    }

    private fun startCharge() {
        postDelayed(object : Runnable {
            override fun run() {
                power = (power + 0.015f).coerceAtMost(1f)
                invalidate()
                if (power < 1f) postDelayed(this, 16)
            }
        }, 16)
    }

    private fun release() {
        performClick()
    }

    fun consumePower(): Float {
        val p = power
        power = 0f
        invalidate()
        return p
    }
}
