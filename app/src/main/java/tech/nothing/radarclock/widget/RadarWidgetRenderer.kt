package tech.nothing.radarclock.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

object RadarWidgetRenderer {

    private const val GREEN = 0xFF22C55E.toInt()
    private const val BLIP_TEXT = 0xFF0A0A0A.toInt()

    /**
     * Renders the two clock blips on a transparent square bitmap.
     * [sweepFraction] in [0,1) is the current sweep position around the dial
     * (0 = arm at 12 o'clock, 0.25 = at 3, etc). Used to brighten a blip when
     * the sweep arm is passing over it.
     */
    fun renderBlips(
        size: Int,
        time: LocalTime = LocalTime.now(),
        sweepFraction: Float = 0f,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f

        val hour = time.hour % 12
        val minute = time.minute

        val minuteAngle = (minute / 60f) * 360f - 90f
        val hourAngle = ((hour + minute / 60f) / 12f) * 360f - 90f
        val sweepAngle = sweepFraction * 360f - 90f

        drawBlip(
            canvas, cx, cy, radius,
            angleDeg = minuteAngle,
            sweepAngleDeg = sweepAngle,
            distFrac = 0.68f,
            label = minute.toString().padStart(2, '0'),
        )
        drawBlip(
            canvas, cx, cy, radius,
            angleDeg = hourAngle,
            sweepAngleDeg = sweepAngle,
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
        sweepAngleDeg: Float,
        distFrac: Float,
        label: String,
    ) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val x = cx + (cos(rad) * radius * distFrac).toFloat()
        val y = cy + (sin(rad) * radius * distFrac).toFloat()
        val blipR = radius * 0.13f

        // Afterglow: blip lights up only after the sweep arm has passed it (CW),
        // then fades out over GLOW_WINDOW degrees. Before the sweep arrives, the
        // blip stays at its dim baseline.
        val past = ((sweepAngleDeg - angleDeg) % 360f + 360f) % 360f
        val glowWindow = 90f
        val glow = if (past <= glowWindow) 1f - past / glowWindow else 0f

        if (glow > 0f) {
            val haloR = blipR * (3f + glow * 2.5f)
            val centerAlpha = (0xFF * glow).toInt().coerceIn(0, 0xFF)
            val midAlpha = (0x99 * glow).toInt().coerceIn(0, 0xFF)
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    x, y, haloR,
                    intArrayOf(
                        (centerAlpha shl 24) or 0x22C55E,
                        (midAlpha shl 24) or 0x22C55E,
                        0x0022C55E,
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawCircle(x, y, haloR, haloPaint)
        }

        val baseAlpha = 0x55
        val blipAlpha = (baseAlpha + ((0xFF - baseAlpha) * glow).toInt()).coerceAtMost(0xFF)
        val blipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (blipAlpha shl 24) or (GREEN and 0x00FFFFFF)
        }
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
