package com.wifilens.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wifilens.app.data.wifi.SignalQuality
import com.wifilens.app.ui.theme.BrandBlue
import com.wifilens.app.ui.theme.BrandCyan
import com.wifilens.app.ui.theme.LocalGlassColors
import com.wifilens.app.ui.theme.SignalExcellent
import com.wifilens.app.ui.theme.color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Precision tick-mark circular RSSI gauge matching the approved White Frosted Liquid Glass design.
 */
@Composable
fun AnimatedSignalGauge(
    signalPercent: Int?,
    rssiDbm: Int?,
    quality: SignalQuality,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp
) {
    val g = LocalGlassColors.current
    val accent = quality.color()
    val targetSweep = ((signalPercent ?: 0) / 100f) * 260f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "signalSweep"
    )

    val pulseTransition = rememberInfiniteTransition(label = "signalPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = if (isActive) 0.16f else 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerTickR = (this.size.minDimension / 2f) - 10.dp.toPx()

            // Outer precision tick marks (37 ticks across 260 degrees)
            val tickCount = 36
            for (i in 0..tickCount) {
                val deg = 140.0 + (260.0 / tickCount) * i
                val rad = deg * PI / 180.0
                val isMajor = i % 6 == 0
                val innerR = outerTickR - if (isMajor) 9.dp.toPx() else 5.dp.toPx()
                val start = Offset(
                    x = center.x + (cos(rad) * outerTickR).toFloat(),
                    y = center.y + (sin(rad) * outerTickR).toFloat()
                )
                val end = Offset(
                    x = center.x + (cos(rad) * innerR).toFloat(),
                    y = center.y + (sin(rad) * innerR).toFloat()
                )
                drawLine(
                    color = g.textTertiary.copy(alpha = if (isMajor) 0.65f else 0.35f),
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Subtle ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = pulseAlpha), Color.Transparent)
                ),
                radius = outerTickR * 0.92f,
                center = center
            )

            // Main arc track
            val strokeWidth = 12.dp.toPx()
            val arcRadius = outerTickR - 18.dp.toPx()
            val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2, arcRadius * 2)

            drawArc(
                color = g.divider.copy(alpha = if (g.isDark) 0.3f else 0.16f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (animatedSweep > 0.5f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(SignalExcellent, BrandCyan, BrandBlue)
                    ),
                    startAngle = 140f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (rssiDbm != null) "$rssiDbm dBm" else "—",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = g.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = quality.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
        }
    }
}

/**
 * Compact 4-bar signal meter used in scanner lists and comparison rows.
 */
@Composable
fun SignalBarsIndicator(
    signalPercent: Int,
    quality: SignalQuality,
    modifier: Modifier = Modifier,
    width: Dp = 24.dp,
    height: Dp = 18.dp
) {
    val g = LocalGlassColors.current
    val activeBars = when {
        signalPercent >= 78 -> 4
        signalPercent >= 55 -> 3
        signalPercent >= 32 -> 2
        signalPercent > 5 -> 1
        else -> 0
    }
    val activeColor = quality.color()
    val inactiveColor = g.divider.copy(alpha = 0.3f)

    Canvas(modifier = modifier.size(width, height)) {
        val barCount = 4
        val gap = 2.5.dp.toPx()
        val barWidth = (this.size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val fraction = (i + 1) / barCount.toFloat()
            val barHeight = this.size.height * (0.3f + 0.7f * fraction)
            val x = i * (barWidth + gap)
            val y = this.size.height - barHeight
            drawRoundRect(
                color = if (i < activeBars) activeColor else inactiveColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
    }
}
