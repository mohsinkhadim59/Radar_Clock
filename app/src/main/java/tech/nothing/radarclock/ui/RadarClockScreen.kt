package tech.nothing.radarclock.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

private val FrameBg = Color(0xFF101010)
private val RadarGreen = Color(0xFF22C55E)
private val RadarGridStrong = Color(0xFF22C55E)
private val RadarGridFaint = Color(0x4022C55E)
private val BlipText = Color(0xFF0A0A0A)

@Composable
fun RadarClockScreen() {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1000)
        }
    }

    val infinite = rememberInfiniteTransition(label = "sweep")
    val sweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing)
        ),
        label = "sweep-angle",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(FrameBg),
            contentAlignment = Alignment.Center,
        ) {
            RadarFace(
                hour = now.hour % 12,
                minute = now.minute,
                sweepAngle = sweep,
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .aspectRatio(1f),
            )
        }
    }
}

@Composable
private fun RadarFace(
    hour: Int,
    minute: Int,
    sweepAngle: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val radius = size.minDimension / 2f

        drawRangeRings(center, radius)
        drawCrosshair(center, radius)
        drawSweep(center, radius, sweepAngle)

        val minuteAngle = (minute / 60f) * 360f - 90f
        val hourAngle = ((hour + minute / 60f) / 12f) * 360f - 90f

        drawBlip(
            center = center,
            radius = radius,
            angleDeg = minuteAngle,
            distanceFrac = 0.68f,
            label = minute.toString().padStart(2, '0'),
        )
        drawBlip(
            center = center,
            radius = radius,
            angleDeg = hourAngle,
            distanceFrac = 0.38f,
            label = if (hour == 0) "12" else hour.toString(),
        )
    }
}

private fun DrawScope.drawRangeRings(center: Offset, radius: Float) {
    val strokePx = 1.dp.toPx()
    for (i in 1..4) {
        drawCircle(
            color = if (i == 4) RadarGridStrong else RadarGridFaint,
            radius = radius * (i / 4f),
            center = center,
            style = Stroke(width = strokePx),
        )
    }
}

private fun DrawScope.drawCrosshair(center: Offset, radius: Float) {
    val strokePx = 1.dp.toPx()
    drawLine(
        color = RadarGridFaint,
        start = Offset(center.x - radius, center.y),
        end = Offset(center.x + radius, center.y),
        strokeWidth = strokePx,
    )
    drawLine(
        color = RadarGridFaint,
        start = Offset(center.x, center.y - radius),
        end = Offset(center.x, center.y + radius),
        strokeWidth = strokePx,
    )
}

private fun DrawScope.drawSweep(center: Offset, radius: Float, angleDeg: Float) {
    rotate(degrees = angleDeg - 90f, pivot = center) {
        drawLine(
            color = RadarGreen,
            start = center,
            end = Offset(center.x, center.y - radius),
            strokeWidth = 2.dp.toPx(),
        )
    }
}

private fun DrawScope.drawBlip(
    center: Offset,
    radius: Float,
    angleDeg: Float,
    distanceFrac: Float,
    label: String,
) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val cx = center.x + (cos(rad) * radius * distanceFrac).toFloat()
    val cy = center.y + (sin(rad) * radius * distanceFrac).toFloat()
    val blipRadius = radius * 0.13f

    drawCircle(color = RadarGreen, radius = blipRadius, center = Offset(cx, cy))

    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = BlipText.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = blipRadius * 1.15f
            isAntiAlias = true
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.BOLD,
            )
        }
        val metrics = paint.fontMetrics
        val baseline = cy - (metrics.ascent + metrics.descent) / 2f
        drawText(label, cx, baseline, paint)
    }
}
