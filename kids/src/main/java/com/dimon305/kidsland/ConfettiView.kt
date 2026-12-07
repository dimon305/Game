package com.dimon305.kidsland

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import kotlin.random.Random

class ConfettiView(context: Context) : View(context) {

    private class P(
        var x: Float, var y: Float, var vx: Float, var vy: Float,
        var size: Float, var color: Int, var rot: Float, var vr: Float
    )

    private val paint = Paint()
    private val colors = intArrayOf(
        0xFFE53935.toInt(), 0xFF1E88E5.toInt(), 0xFF43A047.toInt(),
        0xFFFDD835.toInt(), 0xFF8E24AA.toInt(), 0xFFFF7043.toInt()
    )
    private val parts = mutableListOf<P>()

    fun burst() {
        post {
            val w = width.toFloat().coerceAtLeast(1f)
            repeat(70) {
                parts.add(
                    P(
                        x = Random.nextFloat() * w,
                        y = -Random.nextFloat() * 300f,
                        vx = (Random.nextFloat() - 0.5f) * 5f,
                        vy = 7f + Random.nextFloat() * 9f,
                        size = 10f + Random.nextFloat() * 14f,
                        color = colors.random(),
                        rot = Random.nextFloat() * 360f,
                        vr = (Random.nextFloat() - 0.5f) * 14f
                    )
                )
            }
            postInvalidateOnAnimation()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val bottom = height + 60f
        val it = parts.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.25f
            p.rot += p.vr
            if (p.y > bottom) {
                it.remove()
                continue
            }
            paint.color = p.color
            canvas.save()
            canvas.translate(p.x, p.y)
            canvas.rotate(p.rot)
            canvas.drawRect(-p.size / 2, -p.size / 4, p.size / 2, p.size / 4, paint)
            canvas.restore()
        }
        if (parts.isNotEmpty()) postInvalidateOnAnimation()
        else (parent as? android.view.ViewGroup)?.removeView(this)
    }
}
