package com.example.kvalik1

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import java.util.*

class SnowView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val snowflakes = mutableListOf<Snowflake>()
    private val paint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        alpha = 200
    }
    private val random = Random()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        snowflakes.clear()
        repeat(100) {
            snowflakes.add(createSnowflake(w, h))
        }
    }

    private fun createSnowflake(w: Int, h: Int): Snowflake {
        return Snowflake(
            x = random.nextFloat() * w,
            y = random.nextFloat() * h,
            radius = random.nextFloat() * 5 + 2,
            speed = random.nextFloat() * 3 + 1
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        snowflakes.forEach { flake ->
            canvas.drawCircle(flake.x, flake.y, flake.radius, paint)
            flake.y += flake.speed
            flake.x += (random.nextFloat() - 0.5f) * 1 // Легкое покачивание

            if (flake.y > height) {
                flake.y = -10f
                flake.x = random.nextFloat() * width
            }
        }
        invalidate() // Анимация
    }

    data class Snowflake(var x: Float, var y: Float, val radius: Float, val speed: Float)
}
