package com.example.weathervision.ui.home

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin
import kotlin.math.cos

class AnimatedSkyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgPaint   = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var phase     = 0f
    private var isDaytime = true

    // Sky colors
    private val dayTop   = Color.parseColor("#2980b9")
    private val dayBot   = Color.parseColor("#6dd5fa")
    private val nightTop = Color.parseColor("#0a0a1a")
    private val nightBot = Color.parseColor("#1a1a3e")

    // Stars
    data class Star(val xPct: Float, val yPct: Float, val r: Float, val offset: Float)
    private val stars = mutableListOf<Star>()

    // 3 clouds only: xPct, yPct, scale, speed, phaseOffset
    private val clouds = listOf(
        floatArrayOf(0.15f, 0.15f, 1.1f, 0.90f, 0.0f),
        floatArrayOf(0.55f, 0.07f, 1.4f, 0.40f, 1.5f),
        floatArrayOf(0.78f, 0.20f, 0.85f, 0.50f, 3.0f)
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        stars.clear()
        repeat(60) {
            stars.add(Star(
                xPct   = Math.random().toFloat(),
                yPct   = (Math.random() * 0.7f).toFloat(),
                r      = (Math.random() * 1.8f + 0.4f).toFloat(),
                offset = (Math.random() * 10f).toFloat()
            ))
        }
    }

    fun setDaytime(day: Boolean) {
        isDaytime = day
        invalidate()
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, scale: Float) {
        val s = scale * 55f


        val puffs = listOf(
            floatArrayOf(-s * 1.05f,  s * 0.18f, s * 0.58f),
            floatArrayOf(-s * 0.50f, -s * 0.28f, s * 0.68f),
            floatArrayOf( s * 0.08f, -s * 0.52f, s * 0.82f),
            floatArrayOf( s * 0.70f, -s * 0.32f, s * 0.72f),
            floatArrayOf( s * 1.10f,  s * 0.10f, s * 0.55f)
        )

        puffs.forEach { (dx, dy, r) ->
            val px = cx + dx
            val py = cy + dy

            // Soft shadow below each puff
            val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            shadowPaint.shader = RadialGradient(
                px, py + r * 0.25f, r,
                intArrayOf(Color.argb(if (isDaytime) 50 else 20, 100, 120, 160), Color.TRANSPARENT),
                floatArrayOf(0.4f, 1.0f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(px, py + r * 0.25f, r, shadowPaint)

            // Main puff — white center fading to transparent at edge
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            bodyPaint.shader = RadialGradient(
                px, py - r * 0.15f, r,
                intArrayOf(
                    Color.argb(if (isDaytime) 240 else 65, 255, 255, 255),
                    Color.argb(if (isDaytime) 170 else 35, 240, 245, 255),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0.3f, 0.65f, 1.0f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(px, py, r, bodyPaint)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return


        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            if (isDaytime) dayTop else nightTop,
            if (isDaytime) dayBot else nightBot,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        bgPaint.shader = null

        if (!isDaytime) {
            stars.forEach { star ->
                val alpha = ((sin(phase * 1.8f + star.offset) * 0.45f + 0.55f) * 255).toInt()
                starPaint.color = Color.argb(alpha, 255, 255, 255)
                canvas.drawCircle(star.xPct * width, star.yPct * height, star.r, starPaint)
            }
        }

        clouds.forEach { c ->
            val cx = c[0] * width  + sin(phase * c[3] + c[4]) * 22f
            val cy = c[1] * height + cos(phase * c[3] * 0.6f + c[4]) * 4f
            drawCloud(canvas, cx, cy, c[2])
        }

        phase += 0.018f
        postInvalidateDelayed(28)
    }
}