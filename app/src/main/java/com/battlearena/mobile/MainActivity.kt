package com.battlearena.mobile

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import com.battlearena.mobile.game.ArenaView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 24, 34)
        window.navigationBarColor = Color.rgb(11, 24, 34)
        setContentView(ArenaView(this))
    }
}
