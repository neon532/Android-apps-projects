package com.rafalgutkowski.snakerush

data class DiceEntity(
    var x: Float,
    var y: Float,
    var z: Float,          // wysokość (do cienia)
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var rotX: Float,
    var rotY: Float,
    var rotZ: Float,
    var result: Int,
    var rolling: Boolean = true,
    var settling: Boolean = false
)
