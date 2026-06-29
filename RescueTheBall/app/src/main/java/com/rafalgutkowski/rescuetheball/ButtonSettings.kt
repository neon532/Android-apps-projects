package com.rafalgutkowski.rescuetheball

import android.graphics.Color

data class ButtonSettings(
    var radius: Float = 130f,
    var strokeColor: Int = Color.WHITE,
    var isCircle: Boolean = true // Jeśli false, rysujemy zaokrąglony prostokąt
)