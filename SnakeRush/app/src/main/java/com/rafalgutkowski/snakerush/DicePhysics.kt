package com.rafalgutkowski.snakerush

import kotlin.math.abs

class DicePhysics(
    private val screenW: Float,
    private val screenH: Float
) {
    private val gravity = 3800f
    private val friction = 0.94f
    private val bounceLoss = 0.35f

    fun update(d: DiceEntity, dt: Float) {
        d.vz -= gravity * dt
        d.x += d.vx * dt
        d.y += d.vy * dt
        d.z += d.vz * dt

        // PODŁOŻE
        if (d.z <= 0f) {
            d.z = 0f
            d.vz *= -bounceLoss
            d.vx *= friction
            d.vy *= friction
        }

        // ŚCIANY EKRANU
        if (d.x <= 0 || d.x >= screenW) {
            d.vx *= -0.7f
        }
        if (d.y <= 0 || d.y >= screenH) {
            d.vy *= -0.7f
        }

        // OBRÓT ZALEŻNY OD RUCHU
        d.rotZ += d.vx * 0.35f * dt
        d.rotX += d.vy * 0.15f * dt
    }

    fun shouldSettle(d: DiceEntity): Boolean =
        abs(d.vz) < 180f && abs(d.vx) + abs(d.vy) < 220f
}
