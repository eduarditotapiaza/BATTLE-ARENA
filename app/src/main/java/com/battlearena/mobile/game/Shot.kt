package com.battlearena.mobile.game

data class Shot(
    val ownerId: Int,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var life: Float = 1.5f
)
