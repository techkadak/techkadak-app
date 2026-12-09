package com.techkadak.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** v1.9: The 10 selectable download animations (Play Store style). */
enum class DownloadAnimationType(val id: String, val label: String) {
    CIRCULAR_RING("circular_ring", "Circular Ring"),
    RADAR_SWEEP("radar_sweep", "Radar Sweep"),
    ICON_FILL("icon_fill", "Icon Fill"),
    LIQUID_WAVE("liquid_wave", "Liquid Wave"),
    GRADIENT_BAR("gradient_bar", "Gradient Bar"),
    PARTICLE_TRAIL("particle_trail", "Particle Trail"),
    ORBITING_PARTICLES("orbiting_particles", "Orbiting Particles"),
    MORPH_SUCCESS("morph_success", "Morph to Success"),
    BATTERY_STYLE("battery_style", "Battery Style"),
    TILT_3D("tilt_3d", "3D Tilt");

    companion object {
        fun fromId(id: String?): DownloadAnimationType =
            entries.find { it.id == id } ?: CIRCULAR_RING
    }
}

/**
 * Renders the selected download animation. [progress] is 0..1 actual bytes.
 * When [preview] is true the progress cycles automatically (for settings UI).
 */
@Composable
fun DownloadAnimation(
    type: DownloadAnimationType,
    progress: Float,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    animatePreview: Boolean = true
) {
    val phase = if (preview && animatePreview) {
        val transition = rememberInfiniteTransition(label = "dl_anim")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Restart),
            label = "phase"
        )
        p
    } else progress.coerceIn(0f, 1f)
    val effectiveProgress = if (preview) phase else progress.coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val accent = Tk.Lime
        val accentCyan = lerp(accent, Color(0xFF35DDF2), 0.45f)
        val track = Color.White.copy(alpha = 0.14f)

        when (type) {
            DownloadAnimationType.CIRCULAR_RING -> {
                val stroke = w * 0.07f
                val r = min(w, h) / 2f - stroke
                val c = Offset(w / 2f, h / 2f)
                drawArc(track, 0f, 360f, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(accent, -90f, 360f * effectiveProgress, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(stroke, cap = StrokeCap.Round))
                val paint = Paint().apply {
                    isAntiAlias = true
                    color = Tk.White.toArgb()
                    textAlign = Paint.Align.CENTER
                    textSize = w * 0.2f
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText("${(effectiveProgress * 100).toInt()}%", c.x, c.y + w * 0.07f, paint)
            }

            DownloadAnimationType.RADAR_SWEEP -> {
                val c = Offset(w / 2f, h / 2f)
                val r = min(w, h) / 2f - 4.dp.toPx()
                for (i in 1..3) {
                    val rr = r * i / 3f
                    drawCircle(track, radius = rr, center = c, style = Stroke(1.5f.dpToPx()))
                }
                val angle = phase * 2f * Math.PI.toFloat()
                drawLine(
                    accentCyan.copy(alpha = 0.7f),
                    c,
                    Offset(c.x + cos(angle) * r, c.y + sin(angle) * r),
                    strokeWidth = 2.dp.toPx()
                )
                val sweepPath = Path().apply {
                    moveTo(c.x, c.y)
                    arcTo(
                        androidx.compose.ui.geometry.Rect(c.x - r, c.y - r, c.x + r, c.y + r),
                        angle * 180f / Math.PI.toFloat(),
                        40f,
                        false
                    )
                    close()
                }
                drawPath(sweepPath, accent.copy(alpha = 0.10f))
                val pAngle = -90f + 360f * effectiveProgress
                val b = Offset(c.x + cos(pAngle * Math.PI.toFloat() / 180f) * r, c.y + sin(pAngle * Math.PI.toFloat() / 180f) * r)
                drawCircle(accent, radius = w * 0.045f, center = b)
                drawCircle(Color.White, radius = w * 0.018f, center = b)
            }

            DownloadAnimationType.ICON_FILL -> {
                val corner = w * 0.22f
                val frame = Path().apply {
                    addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(corner, corner)))
                }
                drawPath(frame, track)
                val fillH = h * effectiveProgress
                val fillPath = Path().apply {
                    addRoundRect(RoundRect(0f, h - fillH, w, h, corner, corner))
                }
                drawPath(fillPath, Brush.verticalGradient(listOf(accent, accentCyan)))
                if (fillH > 2f) {
                    drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.12f, h - fillH + 2f), Offset(w * 0.88f, h - fillH + 2f), strokeWidth = 1.5f.dpToPx())
                }
            }

            DownloadAnimationType.LIQUID_WAVE -> {
                val r = min(w, h) / 2f - 6.dp.toPx()
                val c = Offset(w / 2f, h / 2f)
                drawCircle(track, radius = r, center = c)
                val waterY = c.y + r * (1f - 2f * effectiveProgress)
                val wavePath = Path().apply {
                    moveTo(c.x - r, waterY)
                    for (i in 0..8) {
                        val x = c.x - r + (2f * r) * i / 8f
                        val y = waterY + sin(phase * 2f * Math.PI.toFloat() + i * 0.8f) * r * 0.05f
                        lineTo(x, y)
                    }
                    lineTo(c.x + r, h)
                    lineTo(c.x - r, h)
                    close()
                }
                drawPath(wavePath, accent.copy(alpha = 0.28f))
                drawCircle(accent, radius = r * 0.08f, center = Offset(c.x, waterY))
            }

            DownloadAnimationType.GRADIENT_BAR -> {
                val barH = h * 0.32f
                val barY = (h - barH) / 2f
                val corner = barH / 2f
                val trackRect = Path().apply { addRoundRect(RoundRect(0f, barY, w, barY + barH, CornerRadius(corner, corner))) }
                drawPath(trackRect, track)
                val fw = w * effectiveProgress
                val fillRect = Path().apply { addRoundRect(RoundRect(0f, barY, fw, barY + barH, CornerRadius(corner.coerceAtMost(fw / 2f), corner))) }
                if (fw > 0.5f) {
                    drawPath(fillRect, Brush.horizontalGradient(listOf(accent, accentCyan)))
                    val sheenX = (phase * w * 1.5f) - w * 0.25f
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(sheenX, barY), Offset(sheenX + w * 0.18f, barY), strokeWidth = barH)
                }
                val paint = Paint().apply { isAntiAlias = true; color = Tk.White.toArgb(); textAlign = Paint.Align.CENTER; textSize = h * 0.3f; isFakeBoldText = true }
                drawContext.canvas.nativeCanvas.drawText("${(effectiveProgress * 100).toInt()}%", w / 2f, (h + barH) / 2f + h * 0.1f, paint)
            }

            DownloadAnimationType.PARTICLE_TRAIL -> {
                val dots = 14
                val head = w * effectiveProgress
                for (i in 0 until dots) {
                    val x = (head - i * (w / dots.toFloat())).coerceAtLeast(0f)
                    val alpha = (1f - i / dots.toFloat()).coerceIn(0.1f, 1f)
                    drawCircle(if (i % 2 == 0) accent else accentCyan, radius = w * 0.03f * (1f - i * 0.05f), center = Offset(x, h / 2f), alpha = alpha)
                }
                drawCircle(Color.White, radius = w * 0.055f, center = Offset(head, h / 2f))
                drawCircle(accent.copy(alpha = 0.25f), radius = w * 0.09f, center = Offset(head, h / 2f))
            }

            DownloadAnimationType.ORBITING_PARTICLES -> {
                val c = Offset(w / 2f, h / 2f)
                val r = min(w, h) / 2f - 6.dp.toPx()
                drawCircle(track, radius = r, center = c)
                drawArc(accent.copy(alpha = 0.5f), -90f, 360f * effectiveProgress, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
                drawCircle(accent, radius = w * 0.06f, center = c)
                drawCircle(Color.White, radius = w * 0.022f, center = c)
                repeat(6) { i ->
                    val a = phase * 2f * Math.PI.toFloat() + i * (2f * Math.PI.toFloat() / 6f)
                    val rr = r * (0.55f + 0.1f * sin(phase * 2f * Math.PI.toFloat() + i))
                    val p = Offset(c.x + cos(a) * rr, c.y + sin(a) * rr)
                    drawCircle(if (i % 2 == 0) accent else accentCyan, radius = w * 0.035f, center = p)
                }
            }

            DownloadAnimationType.MORPH_SUCCESS -> {
                val stroke = w * 0.07f
                val r = min(w, h) / 2f - stroke
                val c = Offset(w / 2f, h / 2f)
                drawArc(track, 0f, 360f, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(stroke, cap = StrokeCap.Round))
                if (effectiveProgress < 0.99f) {
                    drawArc(accent, -90f, 360f * effectiveProgress, false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(stroke, cap = StrokeCap.Round))
                } else {
                    val s = r * 1.05f
                    val path = Path().apply {
                        moveTo(c.x - s * 0.42f, c.y + s * 0.02f)
                        lineTo(c.x - s * 0.08f, c.y + s * 0.36f)
                        lineTo(c.x + s * 0.5f, c.y - s * 0.34f)
                    }
                    drawPath(path, accent, style = Stroke(stroke * 0.9f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }

            DownloadAnimationType.BATTERY_STYLE -> {
                val bw = w * 0.72f
                val bh = h * 0.4f
                val x0 = (w - bw) / 2f
                val y0 = (h - bh) / 2f
                val corner = bh * 0.22f
                val body = Path().apply { addRoundRect(RoundRect(x0, y0, x0 + bw, y0 + bh, CornerRadius(corner, corner))) }
                drawPath(body, track)
                drawRect(track, topLeft = Offset(x0 + bw + 2.dp.toPx(), y0 + bh * 0.28f), size = Size(w * 0.06f, bh * 0.44f))
                val fw = bw * effectiveProgress
                val fill = Path().apply { addRoundRect(RoundRect(x0 + 2.dp.toPx(), y0 + 2.dp.toPx(), x0 + 2.dp.toPx() + fw, y0 + bh - 2.dp.toPx(), CornerRadius((corner * 0.6f).coerceAtMost(fw / 2f), corner * 0.6f))) }
                if (fw > 1f) drawPath(fill, Brush.verticalGradient(listOf(accent, accentCyan)))
                if (effectiveProgress > 0.98f) {
                    drawCircle(accent, radius = w * 0.05f, center = Offset(x0 + bw + 3.dp.toPx(), y0 + bh / 2f))
                }
                val paint = Paint().apply { isAntiAlias = true; color = Tk.White.toArgb(); textAlign = Paint.Align.CENTER; textSize = h * 0.26f; isFakeBoldText = true }
                drawContext.canvas.nativeCanvas.drawText("${(effectiveProgress * 100).toInt()}%", w / 2f, y0 + bh + h * 0.26f, paint)
            }

            DownloadAnimationType.TILT_3D -> {
                val tilt = sin(phase * 2f * Math.PI.toFloat()) * 0.18f
                val r = min(w, h) / 2f - 6.dp.toPx()
                val c = Offset(w / 2f, h / 2f)
                drawOval(Color.Black.copy(alpha = 0.35f), topLeft = Offset(c.x - r * 0.9f, c.y + r * 0.75f), size = Size(r * 1.8f, r * 0.35f))
                val cardW = r * 1.5f
                val cardH = r * 1.35f
                val top = c.y - cardH * 0.55f
                val bottom = c.y + cardH * 0.55f
                val mid = c.x
                val left = c.x - cardW * (0.5f + tilt)
                val right = c.x + cardW * (0.5f - tilt)
                val cardPath = Path().apply {
                    moveTo(left, top)
                    lineTo(right, top)
                    lineTo(mid + r * 0.45f, bottom)
                    lineTo(mid - r * 0.45f, bottom)
                    close()
                }
                drawPath(cardPath, Brush.linearGradient(listOf(Color(0xFF101A1D), Color(0xFF162226))))
                val lineY = top + (bottom - top) * 0.75f
                drawLine(track, Offset(left, lineY), Offset(mid, lineY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(accent, Offset(left, lineY), Offset(left + (mid - left) * effectiveProgress, lineY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                val paint = Paint().apply { isAntiAlias = true; color = Tk.Lime.toArgb(); textAlign = Paint.Align.CENTER; textSize = h * 0.2f; isFakeBoldText = true }
                drawContext.canvas.nativeCanvas.drawText("${(effectiveProgress * 100).toInt()}%", c.x, h - 6.dp.toPx(), paint)
            }
        }
    }
}

private fun Float.dpToPx(): Float = this * 2.75f // approx density; fine for preview canvases
