package com.likhon.nokshikeyboard.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.sin
import kotlin.random.Random

/** Soft snowfall over the keys (winter). 28 flakes, one animator, no touch handling —
 *  keys stay fully usable underneath. Only runs while attached and visible. */
class SnowfallView(context: Context) : View(context) {
    private data class Flake(val x: Float, val speed: Float, val radius: Float, val phase: Float, val alpha: Int, val sway: Float)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val flakes = List(28) {
        // Mostly small soft flakes, a few larger nearer ones.
        val near = Random.nextFloat() < 0.25f
        Flake(
            x = Random.nextFloat(),
            speed = if (near) 0.035f + Random.nextFloat() * 0.03f else 0.018f + Random.nextFloat() * 0.025f,
            radius = if (near) 3.2f + Random.nextFloat() * 2.2f else 1.4f + Random.nextFloat() * 1.6f,
            phase = Random.nextFloat() * 6.28f,
            alpha = if (near) 70 + Random.nextInt(60) else 45 + Random.nextInt(55),
            sway = 6f + Random.nextFloat() * 12f,
        )
    }
    private var progress = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 14_000
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { progress = it.animatedValue as Float; invalidate() }
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /**
     * An overlay must never decide the keyboard's height: report 0 unless the parent fixes
     * the height, so the parent sizes to the keyboard and then stretches this view over it.
     * (Without this the input window grew and the keys floated above the bottom edge.)
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(heightMeasureSpec) else 0
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), h)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (visibility == VISIBLE) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE) { if (!animator.isStarted) animator.start() } else animator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        if (width == 0 || height == 0) return
        val density = resources.displayMetrics.density
        for (f in flakes) {
            val y = ((progress * f.speed * 14f + f.phase / 6.28f) % 1f) * (height + 24f) - 12f
            val x = f.x * width + sin(progress * 6.28f * 2f + f.phase) * f.sway * density
            val r = f.radius * density
            // Soft edge: faint halo, then a brighter core — reads as snow, not dust.
            paint.alpha = f.alpha / 3
            canvas.drawCircle(x, y, r * 2.1f, paint)
            paint.alpha = f.alpha
            canvas.drawCircle(x, y, r, paint)
        }
    }
}
