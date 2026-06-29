package com.rafalgutkowski.rawcamera.util

import android.view.View

class ShutterEffect(private val blackOverlay: View) {

    private var isAnimating = false

    fun simulate(onComplete: (() -> Unit)? = null) {
        if (isAnimating) return
        isAnimating = true

        blackOverlay.alpha = 0f
        blackOverlay.visibility = View.VISIBLE
        blackOverlay.animate()
            .alpha(1f)
            .setDuration(50)
            .withEndAction {
                blackOverlay.animate()
                    .alpha(0f)
                    .setDuration(100)
                    .withEndAction {
                        blackOverlay.visibility = View.GONE
                        isAnimating = false
                        onComplete?.invoke()
                    }
            }
    }
}
