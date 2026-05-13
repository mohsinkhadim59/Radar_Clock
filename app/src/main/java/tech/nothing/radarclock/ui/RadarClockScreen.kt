package tech.nothing.radarclock.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import tech.nothing.radarclock.ui.theme.RadarGreen
import tech.nothing.radarclock.ui.theme.RadarGreenDim
import tech.nothing.radarclock.ui.theme.RadarGrid
import tech.nothing.radarclock.ui.theme.RadarRed
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarClockScreen() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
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

    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE dd MMM yyyy") }
    val zuluFmt = remember { DateTimeFormatter.ofPattern("DDD'Z' HHmm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Header(zulu = now.format(zuluFmt))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            RadarDisplay(sweepAngle = sweep)
            ReadoutOverlay(time = now.format(timeFmt), date = now.format(dateFmt))
        }

        Footer(seconds = now.second)
    }
}

@Composable
private fun Header(zulu: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "RADAR CLOCK",
            color = RadarGreen,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 6.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "// TACTICAL TIMES · $zulu",
            color = RadarGreenDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 2.sp,
        )
    }
}

@Composable
private fun Footer(seconds: Int) {
    val ticks = remember(seconds) {
        buildString {
            for (i in 0 until 60) append(if (i <= seconds) "▮" else "▯")
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = ticks,
            color = RadarGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 6.sp,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "SECONDS · ${seconds.toString().padStart(2, '0')} / 60",
            color = RadarGreenDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 3.sp,
        )
    }
}

@Composable
private fun RadarDisplay(sweepAngle: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension / 2f) - 8.dp.toPx()
        val center = Offset(cx, cy)

        for (i in 1..4) {
            drawCircle(
                color = RadarGrid,
                radius = radius * (i / 4f),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        drawCircle(
            color = RadarGreen,
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )

        val tickDash = PathEffect.dashPathEffect(floatArrayOf(2f, 6f), 0f)
        drawLine(
            color = RadarGrid,
            start = Offset(cx - radius, cy),
            end = Offset(cx + radius, cy),
            strokeWidth = 1.dp.toPx(),
            pathEffect = tickDash,
        )
        drawLine(
            color = RadarGrid,
            start = Offset(cx, cy - radius),
            end = Offset(cx, cy + radius),
            strokeWidth = 1.dp.toPx(),
            pathEffect = tickDash,
        )

        for (i in 0 until 12) {
            val a = Math.toRadians((i * 30.0) - 90.0)
            val inner = radius - 12.dp.toPx()
            val outer = radius
            drawLine(
                color = RadarGreen,
                start = Offset(cx + (cos(a) * inner).toFloat(), cy + (sin(a) * inner).toFloat()),
                end = Offset(cx + (cos(a) * outer).toFloat(), cy + (sin(a) * outer).toFloat()),
                strokeWidth = 2.dp.toPx(),
            )
        }

        rotate(degrees = sweepAngle - 90f, pivot = center) {
            val brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, RadarGreen.copy(alpha = 0.55f)),
                startX = cx,
                endX = cx + radius,
            )
            drawArc(
                brush = brush,
                startAngle = -30f,
                sweepAngle = 30f,
                useCenter = true,
                topLeft = Offset(cx - radius, cy - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            )
            drawLine(
                color = RadarGreen,
                start = center,
                end = Offset(cx + radius, cy),
                strokeWidth = 2.dp.toPx(),
            )
        }

        drawCircle(color = RadarRed, radius = 4.dp.toPx(), center = center)
    }
}

@Composable
private fun ReadoutOverlay(time: String, date: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = time,
            color = RadarGreen,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 52.sp,
            letterSpacing = 4.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = date.uppercase(),
            color = RadarGreenDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            letterSpacing = 4.sp,
        )
    }
}
