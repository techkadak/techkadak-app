package com.techkadak.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techkadak.app.data.CardAnim
import kotlin.math.cos
import kotlin.math.sin

/**
 * v2.13.9 KadakStore wale selectable card animations.
 * Rainbow Snake: rainbow rang ka snake card ke POORE border par ghumta hai (94% lamba,
 * chhota gap taaki ghumna saaf dikhe); scroll karne par Tk.scrollBoost se speed badhti hai.
 */
@Composable
fun Modifier.cardAnimBorder(corner: Dp, anim: CardAnim = Tk.cardAnim): Modifier {
    if (anim == CardAnim.NONE) return this
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(anim) {
        var last = 0L
        while (true) {
            withFrameMillis { frame ->
                if (last != 0L) {
                    val dt = (frame - last) / 1000f
                    // base speed + scroll boost (max ~5x), boost dheere-dheere ghata hai
                    phase = (phase + dt * 0.22f * (1f + Tk.scrollBoost.coerceIn(0f, 4f))) % 1f
                    if (Tk.scrollBoost > 0f) Tk.scrollBoost = (Tk.scrollBoost - dt * 2.2f).coerceAtLeast(0f)
                }
                last = frame
            }
        }
    }
    val accent = Tk.Lime
    return this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawWithContent
        val r = corner.toPx().coerceAtMost(minOf(w, h) / 2f)
        val inset = 1.5.dp.toPx()
        val path = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = inset, top = inset, right = w - inset, bottom = h - inset,
                    cornerRadius = CornerRadius(r, r),
                )
            )
        }
        when (anim) {
            CardAnim.RAINBOW_SNAKE -> {
                val measure = PathMeasure()
                measure.setPath(path, false)
                val len = measure.length
                if (len > 0f) {
                    val segments = 40
                    val snakeLen = 0.94f
                    for (i in 0 until segments) {
                        val t0 = i / segments.toFloat()
                        val t1 = (i + 1) / segments.toFloat()
                        val seg = Path()
                        val start = ((phase + t0 * snakeLen) % 1f) * len
                        val end = ((phase + t1 * snakeLen) % 1f) * len
                        // wrap wala hissa do tukdo me
                        if (end > start) {
                            measure.getSegment(start, end, seg, true)
                        } else {
                            measure.getSegment(start, len, seg, true)
                            val seg2 = Path()
                            measure.getSegment(0f, end, seg2, true)
                            seg.addPath(seg2)
                        }
                        val headBoost = t0 * t0
                        val color = Color.hsv((t0 * 360f + phase * 360f) % 360f, 0.85f, 1f)
                        drawPath(
                            seg, color.copy(alpha = 0.35f + 0.65f * t0),
                            style = Stroke(width = (1.6f + 2.2f * headBoost).dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    // chamakta hua sir (head)
                    val headPos = measure.getPosition(((phase + snakeLen) % 1f) * len)
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.6.dp.toPx(), center = headPos)
                    drawCircle(Color.hsv((phase * 360f) % 360f, 0.85f, 1f).copy(alpha = 0.45f), radius = 5.dp.toPx(), center = headPos)
                }
            }
            CardAnim.RAINBOW_BORDER -> {
                val colors = (0..6).map { Color.hsv(((it / 6f) + phase) % 1f * 360f, 0.85f, 1f) }
                drawPath(path, Brush.sweepGradient(colors, center = Offset(w / 2f, h / 2f)), style = Stroke(width = 2.4.dp.toPx()))
            }
            CardAnim.GRADIENT_WAVE -> {
                val x = (phase * 2f - 0.5f) * w
                drawPath(
                    path,
                    Brush.linearGradient(
                        listOf(accent, Color(0xFF35BDF5), Color(0xFFFF4FA0), accent),
                        start = Offset(x, 0f), end = Offset(x + w, h),
                    ),
                    style = Stroke(width = 2.4.dp.toPx()),
                )
            }
            CardAnim.NEON_GLOW -> {
                val pulse = 0.55f + 0.45f * sin(phase * 6.28318f)
                drawPath(path, accent.copy(alpha = 0.25f * pulse), style = Stroke(width = 6.dp.toPx()))
                drawPath(path, accent.copy(alpha = 0.9f * pulse), style = Stroke(width = 2.dp.toPx()))
            }
            CardAnim.LIGHT_SWEEP -> {
                clipPath(path) {
                    val x = (phase * 1.6f - 0.3f) * (w + h)
                    drawRect(
                        Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
                            start = Offset(x - w * 0.35f, 0f), end = Offset(x, h),
                        )
                    )
                }
                drawPath(path, accent.copy(alpha = 0.5f), style = Stroke(width = 1.4.dp.toPx()))
            }
            CardAnim.CARD_SNOW -> {
                clipPath(path) {
                    for (i in 0 until 14) {
                        val fx = ((i * 37 % 100) / 100f) * w
                        val speed = 0.12f + (i % 5) * 0.03f
                        val fy = ((phase * speed * 4f + (i * 53 % 100) / 100f) % 1f) * h
                        val sway = sin((phase * 6.28318f) + i) * 3.dp.toPx()
                        drawCircle(Color.White.copy(alpha = 0.75f), radius = (1.2f + (i % 3) * 0.7f).dp.toPx(), center = Offset(fx + sway, fy))
                    }
                }
                drawPath(path, Color.White.copy(alpha = 0.45f), style = Stroke(width = 1.4.dp.toPx()))
            }
            CardAnim.SPARKLE -> {
                for (i in 0 until 8) {
                    val fx = ((i * 41 % 100) / 100f) * w
                    val fy = ((i * 67 % 100) / 100f) * h
                    val tw = 0.3f + 0.7f * kotlin.math.abs(sin(phase * 6.28318f + i * 1.7f))
                    val s = (3f + 4f * tw).dp.toPx()
                    val c = Color(0xFFFFE082).copy(alpha = tw)
                    drawLine(c, Offset(fx - s, fy), Offset(fx + s, fy), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(c, Offset(fx, fy - s), Offset(fx, fy + s), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                }
                drawPath(path, accent.copy(alpha = 0.5f), style = Stroke(width = 1.4.dp.toPx()))
            }
            CardAnim.NONE -> Unit
        }
    }
}

/** Scroll speed ko snake ki speed me badlo — Home ki list se bulaya jaata hai. */
fun noteScrollDelta(deltaPx: Float) {
    val boost = (kotlin.math.abs(deltaPx) / 220f).coerceIn(0f, 4f)
    if (boost > Tk.scrollBoost) Tk.scrollBoost = boost
}
