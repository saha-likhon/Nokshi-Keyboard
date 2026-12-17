package com.likhon.nokshikeyboard.ui

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * প্যালেস্টাইন পতাকা theme background: the Palestinian flag behind the keys — black, white
 * and green horizontal bands of equal height, with the red triangle from the hoist (left)
 * side reaching about 38% of the width. Keys are translucent white, so the flag shows
 * through the gaps and faintly through the keys.
 */
class PalestineFlagDrawable : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val triangle = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val band = b.height() / 3f
        paint.color = BLACK
        canvas.drawRect(b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), b.top + band, paint)
        paint.color = WHITE
        canvas.drawRect(b.left.toFloat(), b.top + band, b.right.toFloat(), b.top + band * 2, paint)
        paint.color = GREEN
        canvas.drawRect(b.left.toFloat(), b.top + band * 2, b.right.toFloat(), b.bottom.toFloat(), paint)
        triangle.reset()
        triangle.moveTo(b.left.toFloat(), b.top.toFloat())
        triangle.lineTo(b.left + b.width() * 0.38f, b.top + b.height() / 2f)
        triangle.lineTo(b.left.toFloat(), b.bottom.toFloat())
        triangle.close()
        paint.color = RED
        canvas.drawPath(triangle, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE

    private companion object {
        val BLACK = 0xFF000000.toInt()
        val WHITE = 0xFFFFFFFF.toInt()
        val GREEN = 0xFF007A3D.toInt()
        val RED = 0xFFCE1126.toInt()
    }
}
