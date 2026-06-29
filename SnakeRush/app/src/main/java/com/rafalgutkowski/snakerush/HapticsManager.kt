package com.rafalgutkowski.snakerush

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

class HapticsManager(context: Context) {

    private val vibrator =
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun lightImpact() {
        vibrator.vibrate(
            VibrationEffect.createOneShot(
                18,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }
}
