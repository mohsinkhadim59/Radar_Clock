package tech.nothing.radarclock.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

object RadarWidgetRenderer {

    private const val GREEN = 0xFF22C55E.toInt()
    private const val BLIP_TEXT = 0xFF0A0A0A.toInt()

    /** Renders the two clock blips on a transparent square bitmap. */
    fun renderBlips(size: Int, time: LocalTime = LocalTime.now()): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f

        val hour = time.hour % 12
        val minute = time.minute

        drawBlip(
            canvas, cx, cy, radius,
            angleDeg = (minute / 60f) * 360f - 90f,
            distFrac = 0.68f,
            label = minute.toString().padStart(2, '0'),
        )
        drawBlip(
            canvas, cx, cy, radius,
            angleDeg = ((hour + minute / 60f) / 12f) * 360f - 90f,
            distFrac = 0.38f,
            label = if (hour == 0) "12" else hour.toString(),
        )

        return bmp
    }

    private fun drawBlip(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        angleDeg: Float,
        distFrac: Float,
        label: String,
    ) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val x = cx + (cos(rad) * radius * distFrac).toFloat()
        val y = cy + (sin(rad) * radius * distFrac).toFloat()
        val blipR = radius * 0.13f

        val blipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN }
        canvas.drawCircle(x, y, blipR, blipPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = BLIP_TEXT
            textAlign = Paint.Align.CENTER
            textSize = blipR * 1.15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metrics = textPaint.fontMetrics
        val baseline = y - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(label, x, baseline, textPaint)
    }
}
