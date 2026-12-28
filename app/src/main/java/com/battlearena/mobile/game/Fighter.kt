package com.battlearena.mobile.game

data class Fighter(
    val id: Int,
    val name: String,
    val color: Int,
    var x: Float,
    var y: Float,
    var hp: Float = 100f,
    var cooldown: Float = 0f,
    var alive: Boolean = true,
    var kills: Int = 0
)
