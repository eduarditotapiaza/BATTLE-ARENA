package com.battlearena.mobile.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.os.Handler
import android.os.Looper
import kotlin.math.min

class ArenaView(context: Context) : View(context) {
    private val engine = ArenaEngine()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var lastFrame = System.currentTimeMillis()
    private var initialized = false
    private val tick = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            val dt = (now - lastFrame) / 1000f
            lastFrame = now
            engine.update(dt)
            invalidate()
            handler.postDelayed(this, 32L)
        }
    }

    init {
        isFocusable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 100 && h > 200) {
            engine.start(w.toFloat(), h.toFloat())
            initialized = true
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        lastFrame = System.currentTimeMillis()
        handler.post(tick)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(Color.rgb(11, 24, 34))

        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(23, 61, 58)
        canvas.drawRoundRect(RectF(14f, 14f, w - 14f, h - 14f), 30f, 30f, paint)

        // Arena floor and subtle grid.
        paint.color = Color.rgb(36, 91, 72)
        canvas.drawRoundRect(RectF(27f, h * 0.15f, w - 27f, h * 0.89f), 24f, 24f, paint)
        paint.color = Color.argb(24, 255, 255, 255)
        paint.strokeWidth = 1.5f
        for (i in 1..7) {
            val y = h * 0.15f + (h * 0.74f * i / 8f)
            canvas.drawLine(30f, y, w - 30f, y, paint)
        }

        // Safe zone boundary.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = Color.rgb(255, 213, 91)
        canvas.drawCircle(w / 2f, h * 0.52f, engine.safeRadius, paint)
        paint.style = Paint.Style.FILL

        // Cover obstacles.
        engine.obstacles.forEachIndexed { index, rect ->
            paint.color = if (index % 2 == 0) Color.rgb(105, 73, 48) else Color.rgb(76, 105, 66)
            canvas.drawRoundRect(rect, 12f, 12f, paint)
            paint.color = Color.argb(75, 0, 0, 0)
            canvas.drawRoundRect(RectF(rect.left, rect.bottom - 8f, rect.right, rect.bottom + 3f), 8f, 8f, paint)
        }

        paint.textAlign = Paint.Align.CENTER
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = 31f
        paint.isFakeBoldText = true
        canvas.drawText("BATTLE ARENA", w / 2f, h * 0.075f, paint)
        paint.textSize = 17f
        paint.isFakeBoldText = false
        canvas.drawText("RONDA DE SUPERVIVENCIA", w / 2f, h * 0.105f, paint)

        paint.color = Color.rgb(255, 220, 120)
        paint.textSize = 22f
        paint.isFakeBoldText = true
        canvas.drawText("SUPERVIVIENTES: ${engine.aliveCount()}", w / 2f, h * 0.14f, paint)

        engine.shots.forEach {
            paint.color = Color.rgb(255, 238, 140)
            canvas.drawCircle(it.x, it.y, 6f, paint)
            paint.color = Color.argb(90, 255, 238, 140)
            canvas.drawCircle(it.x, it.y, 11f, paint)
        }

        engine.fighters.filter { it.alive }.forEach { fighter ->
            paint.color = Color.argb(65, 0, 0, 0)
            canvas.drawCircle(fighter.x + 3f, fighter.y + 5f, 23f, paint)
            paint.color = fighter.color
            canvas.drawCircle(fighter.x, fighter.y, 20f, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(fighter.x - 6f, fighter.y - 4f, 4f, paint)
            canvas.drawCircle(fighter.x + 6f, fighter.y - 4f, 4f, paint)
            paint.color = Color.rgb(20, 30, 35)
            canvas.drawCircle(fighter.x - 6f, fighter.y - 4f, 2f, paint)
            canvas.drawCircle(fighter.x + 6f, fighter.y - 4f, 2f, paint)

            paint.textSize = 12f
            paint.textAlign = Paint.Align.CENTER
            paint.color = Color.WHITE
            paint.isFakeBoldText = true
            canvas.drawText(fighter.name, fighter.x, fighter.y - 28f, paint)

            paint.color = Color.DKGRAY
            canvas.drawRoundRect(fighter.x - 18f, fighter.y + 24f, fighter.x + 18f, fighter.y + 30f, 4f, 4f, paint)
            paint.color = Color.rgb(92, 235, 130)
            canvas.drawRoundRect(fighter.x - 18f, fighter.y + 24f, fighter.x - 18f + 36f * fighter.hp / 100f, fighter.y + 30f, 4f, 4f, paint)
        }

        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 16f
        paint.isFakeBoldText = true
        paint.color = Color.WHITE
        val status = when {
            !initialized -> "PREPARANDO ARENA..."
            engine.finished -> engine.winner?.let { "CAMPEÓN: ${it.name}" } ?: "FIN DE LA PARTIDA"
            engine.paused -> "PARTIDA EN PAUSA"
            else -> "¡LOS COMBATIENTES ESTÁN LUCHANDO!"
        }
        canvas.drawText(status, w / 2f, h * 0.925f, paint)

        val buttonTop = h * 0.945f
        paint.color = Color.rgb(245, 177, 58)
        canvas.drawRoundRect(RectF(w * 0.12f, buttonTop, w * 0.55f, h * 0.99f), 16f, 16f, paint)
        paint.color = Color.rgb(25, 38, 42)
        paint.textSize = 15f
        canvas.drawText("NUEVA PARTIDA", w * 0.335f, h * 0.978f, paint)

        paint.color = Color.rgb(74, 157, 197)
        canvas.drawRoundRect(RectF(w * 0.59f, buttonTop, w * 0.88f, h * 0.99f), 16f, 16f, paint)
        paint.color = Color.WHITE
        canvas.drawText(if (engine.paused) "CONTINUAR" else "PAUSAR", w * 0.735f, h * 0.978f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val h = height.toFloat()
            if (event.y >= h * 0.94f) {
                if (event.x < width * 0.57f) {
                    engine.start(width.toFloat(), height.toFloat())
                } else if (event.x < width * 0.91f) {
                    engine.paused = !engine.paused
                }
                invalidate()
                return true
            }
        }
        return true
    }
}
