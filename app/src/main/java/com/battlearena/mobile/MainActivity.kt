package com.battlearena.mobile

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import kotlin.math.*
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 18, 35)
        window.navigationBarColor = Color.rgb(12, 18, 35)
        setContentView(ArenaView(this))
    }
}

private data class Fighter(var x: Float, var y: Float, var hp: Int = 100, val color: Int, val name: String, var cooldown: Float = 0f, var alive: Boolean = true)
private data class Shot(var x: Float, var y: Float, val vx: Float, val vy: Float, var life: Float = 1f)

private class ArenaView : View {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private val colors = intArrayOf(Color.rgb(255,91,91), Color.rgb(255,190,65), Color.rgb(76,190,255), Color.rgb(174,112,255), Color.rgb(76,220,150), Color.rgb(255,112,190), Color.rgb(240,230,100), Color.rgb(120,220,220))
    private val fighters = mutableListOf<Fighter>()
    private val shots = mutableListOf<Shot>()
    private var last = System.currentTimeMillis()
    private var running = true
    private var round = 1
    private var message = "¡QUE COMIENCE LA BATALLA!"
    private val tick = object : Runnable { override fun run() { update(); invalidate(); handler.postDelayed(this, 32) } }

    constructor(context: Context) : super(context) { reset() }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 68 && h > 100) reset()
    }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); handler.post(tick) }
    override fun onDetachedFromWindow() { handler.removeCallbacks(tick); super.onDetachedFromWindow() }

    private fun reset() {
        fighters.clear(); shots.clear(); running = true; message = "¡QUE COMIENCE LA BATALLA!"
        val w = if (width > 0) width.toFloat() else 900f
        val h = if (height > 0) height.toFloat() else 1600f
        for (i in 0 until 12) {
            val a = (2.0 * PI * i / 12.0)
            fighters.add(Fighter(w/2 + cos(a).toFloat()*w*.34f, h*.49f + sin(a).toFloat()*h*.27f, color=colors[i%colors.size], name="BOT ${i+1}"))
        }
    }

    private fun update() {
        val now = System.currentTimeMillis()
        val dt = ((now-last)/1000f).coerceIn(0f,.06f); last=now
        if (!running) return
        if (width <= 68 || height <= 100) return
        val w=width.toFloat(); val h=height.toFloat()
        val alive=fighters.filter { it.alive }
        if (alive.size <= 1) { running=false; message=if(alive.isNotEmpty()) "🏆 ${alive[0].name} ES EL CAMPEÓN" else "FIN DE LA PARTIDA"; return }
        for (f in alive) {
            val targets=alive.filter { it !== f }
            val target=targets.minByOrNull { hypot(it.x-f.x,it.y-f.y) } ?: continue
            val dx=target.x-f.x; val dy=target.y-f.y; val d=hypot(dx,dy).coerceAtLeast(1f)
            val speed=if(d>155) 105f else 32f
            f.x=(f.x+dx/d*speed*dt).coerceIn(34f,w-34f)
            f.y=(f.y+dy/d*speed*dt).coerceIn(h*.15f,h-100f)
            f.cooldown-=dt
            if(f.cooldown<=0f && d<480f) {
                val v=310f
                shots.add(Shot(f.x,f.y,dx/d*v,dy/d*v)); f.cooldown=.72f+Random.nextFloat()*.5f
            }
        }
        val it=shots.iterator()
        while(it.hasNext()) {
            val s=it.next(); s.x+=s.vx*dt; s.y+=s.vy*dt; s.life-=dt
            val hit=fighters.firstOrNull { it.alive && hypot(it.x-s.x,it.y-s.y)<23f }
            if(hit!=null) { hit.hp-=34; if(hit.hp<=0) { hit.alive=false; message="${hit.name} ELIMINADO"; }; it.remove() }
            else if(s.life<=0 || s.x<0 || s.x>w || s.y<0 || s.y>h) it.remove()
        }
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        c.drawColor(Color.rgb(12,18,35))
        paint.color=Color.rgb(20,39,55); c.drawRoundRect(RectF(18f,18f,w-18f,h-18f),28f,28f,paint)
        paint.color=Color.rgb(35,66,73); paint.style=Paint.Style.STROKE; paint.strokeWidth=5f
        c.drawCircle(w/2,h*.52f,min(w,h)*.39f,paint); paint.style=Paint.Style.FILL
        for(i in 0..7) { paint.color=Color.argb(25,255,255,255); c.drawLine(28f,h*.18f+i*h*.085f,w-28f,h*.18f+i*h*.085f,paint) }
        paint.color=Color.WHITE; paint.textAlign=Paint.Align.CENTER; paint.textSize=34f; paint.isFakeBoldText=true
        c.drawText("BATTLE ARENA",w/2,76f,paint)
        paint.textSize=20f; paint.isFakeBoldText=false; c.drawText("RONDA $round",w/2,112f,paint)
        val alive=fighters.count{it.alive}
        paint.color=Color.rgb(255,210,85); paint.textSize=25f; paint.isFakeBoldText=true
        c.drawText("SUPERVIVIENTES: $alive",w/2,155f,paint)
        for(s in shots) { paint.color=Color.rgb(255,235,120); c.drawCircle(s.x,s.y,7f,paint); }
        for(f in fighters.filter{it.alive}) {
            paint.color=Color.argb(70,0,0,0); c.drawCircle(f.x+3,f.y+5,24f,paint)
            paint.color=f.color; c.drawCircle(f.x,f.y,22f,paint)
            paint.color=Color.WHITE; c.drawCircle(f.x-7,f.y-4,4f,paint); c.drawCircle(f.x+7,f.y-4,4f,paint)
            paint.color=Color.rgb(25,30,45); c.drawCircle(f.x-7,f.y-4,2f,paint); c.drawCircle(f.x+7,f.y-4,2f,paint)
            paint.color=Color.WHITE; paint.textSize=13f; paint.textAlign=Paint.Align.CENTER; paint.isFakeBoldText=true
            c.drawText(f.name,f.x,f.y-32,paint)
            paint.color=Color.DKGRAY; c.drawRoundRect(f.x-20,f.y+27,f.x+20,f.y+33,5f,5f,paint)
            paint.color=Color.rgb(90,230,130); c.drawRoundRect(f.x-20,f.y+27,f.x-20+40*f.hp/100f,f.y+33,5f,5f,paint)
        }
        paint.textAlign=Paint.Align.CENTER; paint.color=Color.WHITE; paint.textSize=18f; paint.isFakeBoldText=false
        c.drawText(if(running) "¡Los bots están combatiendo!" else message,w/2,h-112f,paint)
        paint.color=Color.rgb(255,190,65); c.drawRoundRect(RectF(w*.23f,h-88f,w*.77f,h-28f),24f,24f,paint)
        paint.color=Color.rgb(25,30,45); paint.textSize=22f; paint.isFakeBoldText=true
        c.drawText(if(running) "REINICIAR PARTIDA" else "NUEVA PARTIDA",w/2,h-49f,paint)
    }
    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        if(event.action==android.view.MotionEvent.ACTION_UP) {
            val h=height.toFloat()
            if(event.y>h-125f) { round++; reset(); invalidate() }
        }
        return true
    }
}
