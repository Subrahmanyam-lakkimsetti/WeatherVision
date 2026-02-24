package com.example.weathervision.ui.splash

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class WeatherCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        alpha = 230
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(15f, BlurMaskFilter.Blur.NORMAL)
    }

    private val gradientPaint = Paint()

    private var cloudOffset = 0f

    init {
        startCloudAnimation()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGradient()
    }

    private fun updateGradient() {
        gradientPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                Color.parseColor("#87CEEB"),
                Color.parseColor("#98D8E8"),
                Color.parseColor("#B0E0E6")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradientPaint)
        drawCloud(canvas)
        drawCloud(canvas, offsetY = 100f, scale = 0.8f)
    }

    private fun drawCloud(canvas: Canvas, offsetY: Float = 0f, scale: Float = 1f) {
        val baseY = height * 0.35f + offsetY
        val x = cloudOffset * scale

        canvas.drawCircle(x + 120, baseY, 50f * scale, cloudPaint)
        canvas.drawCircle(x + 170, baseY - 20f, 70f * scale, cloudPaint)
        canvas.drawCircle(x + 230, baseY, 60f * scale, cloudPaint)
        canvas.drawCircle(x + 280, baseY + 15f, 45f * scale, cloudPaint)
    }

    private fun startCloudAnimation() {
        ValueAnimator.ofFloat(-500f, 1500f).apply {
            duration = 15000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                cloudOffset = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }
}