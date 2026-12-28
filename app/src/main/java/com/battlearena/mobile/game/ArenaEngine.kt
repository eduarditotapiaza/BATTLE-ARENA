package com.battlearena.mobile.game

import android.graphics.Color
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class ArenaEngine {
    val fighters = mutableListOf<Fighter>()
    val shots = mutableListOf<Shot>()
    val obstacles = mutableListOf<RectF>()
    var elapsed = 0f
        private set
    var paused = false
    var finished = false
        private set
    var winner: Fighter? = null
        private set
    var width = 0f
        private set
    var height = 0f
        private set
    var safeRadius = 0f
        private set
    private var zoneDamageTimer = 0f

    private val palette = intArrayOf(
        Color.rgb(255, 91, 91), Color.rgb(255, 190, 65),
        Color.rgb(76, 190, 255), Color.rgb(174, 112, 255),
        Color.rgb(76, 220, 150), Color.rgb(255, 112, 190),
        Color.rgb(240, 230, 100), Color.rgb(120, 220, 220),
        Color.rgb(255, 145, 75), Color.rgb(160, 210, 100),
        Color.rgb(120, 150, 255), Color.rgb(235, 120, 150)
    )

    fun start(w: Float, h: Float) {
        if (w <= 0f || h <= 0f) return
        width = w
        height = h
        fighters.clear()
        shots.clear()
        obstacles.clear()
        elapsed = 0f
        zoneDamageTimer = 0f
        paused = false
        finished = false
        winner = null
        safeRadius = minOf(w, h) * 0.43f

        val centerX = w / 2f
        val centerY = h * 0.52f
        val obstacleW = w * 0.12f
        val obstacleH = h * 0.045f
        obstacles.add(RectF(centerX - obstacleW * 1.8f, centerY - obstacleH * 1.5f, centerX - obstacleW * 0.8f, centerY + obstacleH * 1.5f))
        obstacles.add(RectF(centerX + obstacleW * 0.8f, centerY - obstacleH * 1.5f, centerX + obstacleW * 1.8f, centerY + obstacleH * 1.5f))
        obstacles.add(RectF(centerX - obstacleW * 0.5f, centerY - h * 0.19f, centerX + obstacleW * 0.5f, centerY - h * 0.13f))
        obstacles.add(RectF(centerX - obstacleW * 0.5f, centerY + h * 0.13f, centerX + obstacleW * 0.5f, centerY + h * 0.19f))

        val spawnRadiusX = w * 0.34f
        val spawnRadiusY = h * 0.29f
        for (i in 0 until 12) {
            val angle = 2.0 * PI * i / 12.0
            var x = centerX + cos(angle).toFloat() * spawnRadiusX
            var y = centerY + sin(angle).toFloat() * spawnRadiusY
            x = x.coerceIn(38f, w - 38f)
            y = y.coerceIn(h * 0.18f, h * 0.83f)
            fighters.add(Fighter(i, "BOT ${i + 1}", palette[i], x, y))
        }
    }

    fun update(delta: Float) {
        if (paused || finished || width <= 0f || height <= 0f) return
        val dt = delta.coerceIn(0f, 0.05f)
        elapsed += dt
        safeRadius = (minOf(width, height) * (0.43f - 0.0025f * elapsed)).coerceAtLeast(minOf(width, height) * 0.16f)

        val active = fighters.filter { it.alive }
        if (active.size <= 1) {
            finished = true
            winner = active.firstOrNull()
            return
        }

        for (fighter in active) {
            val target = active.asSequence()
                .filter { it.id != fighter.id }
                .minByOrNull { hypot(it.x - fighter.x, it.y - fighter.y) } ?: continue

            val dx = target.x - fighter.x
            val dy = target.y - fighter.y
            val distance = hypot(dx, dy).coerceAtLeast(1f)
            val directionX = dx / distance
            val directionY = dy / distance

            val moveSpeed = if (distance > 175f) 92f else 27f
            var nextX = fighter.x + directionX * moveSpeed * dt
            var nextY = fighter.y + directionY * moveSpeed * dt

            // Simple obstacle avoidance: sidestep if the next position enters cover.
            val nextPoint = RectF(nextX - 17f, nextY - 17f, nextX + 17f, nextY + 17f)
            if (obstacles.any { RectF.intersects(it, nextPoint) }) {
                nextX = fighter.x - directionY * moveSpeed * dt
                nextY = fighter.y + directionX * moveSpeed * dt
            }
            fighter.x = nextX.coerceIn(34f, width - 34f)
            fighter.y = nextY.coerceIn(height * 0.16f, height * 0.87f)

            fighter.cooldown -= dt
            if (fighter.cooldown <= 0f && distance < minOf(width, height) * 0.43f) {
                val shotSpeed = 350f
                shots.add(Shot(fighter.id, fighter.x, fighter.y, directionX * shotSpeed, directionY * shotSpeed))
                fighter.cooldown = 0.85f + Random.nextFloat() * 0.55f
            }
        }

        val shotIterator = shots.iterator()
        while (shotIterator.hasNext()) {
            val shot = shotIterator.next()
            shot.x += shot.vx * dt
            shot.y += shot.vy * dt
            shot.life -= dt
            val target = fighters.firstOrNull {
                it.alive && it.id != shot.ownerId && hypot(it.x - shot.x, it.y - shot.y) < 22f
            }
            if (target != null) {
                target.hp -= 34f
                if (target.hp <= 0f) {
                    target.hp = 0f
                    target.alive = false
                    fighters.firstOrNull { it.id == shot.ownerId }?.kills =
                        (fighters.firstOrNull { it.id == shot.ownerId }?.kills ?: 0) + 1
                }
                shotIterator.remove()
            } else if (shot.life <= 0f || shot.x < 0f || shot.x > width || shot.y < 0f || shot.y > height) {
                shotIterator.remove()
            }
        }

        // The shrinking storm pressures fighters to keep moving toward the center.
        zoneDamageTimer += dt
        if (zoneDamageTimer >= 1f) {
            zoneDamageTimer = 0f
            val cx = width / 2f
            val cy = height * 0.52f
            fighters.filter { it.alive }.forEach {
                if (hypot(it.x - cx, it.y - cy) > safeRadius) {
                    it.hp -= 8f
                    if (it.hp <= 0f) {
                        it.hp = 0f
                        it.alive = false
                    }
                }
            }
        }
    }

    fun aliveCount(): Int = fighters.count { it.alive }
}
