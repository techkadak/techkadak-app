package com.techkadak.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techkadak.app.data.ThemeMode

/* ─────────────────────────── v1.10 PREMIUM THEMES ─────────────────────────── */

/** Active design ke hisaab se card/surface shape. */
val premiumSurfaceShape: Shape
    get() = when (Tk.palette.design) {
        DesignKind.RETRO -> RoundedCornerShape(4.dp)
        DesignKind.Y2K -> RoundedCornerShape(22.dp)
        DesignKind.CLASSIC -> RoundedCornerShape(16.dp)
    }

/** v1.10: Retro CRT scanline + pixel flicker overlay (sirf RETRO_PIXEL_ART). */
@Composable
fun ScanlinesOverlay(modifier: Modifier = Modifier) {
    if (!Tk.palette.isRetro) return
    val transition = rememberInfiniteTransition(label = "crt")
    val flicker by transition.animateFloat(
        initialValue = 0.92f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "flicker",
    )
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val step = size.height / 90f
            var y = 0f
            while (y < size.height) {
                drawRect(
                    Color.Black.copy(alpha = 0.045f),
                    topLeft = Offset(0f, y),
                    size = androidx.compose.ui.geometry.Size(size.width, 1f),
                )
                y += step
            }
            // halka focus vignette
            drawCircle(
                Color.Black.copy(alpha = 0.06f),
                radius = size.minDimension * 0.9f,
                center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                style = Stroke(width = size.minDimension * 0.35f),
            )
        }
        Modifier.graphicsLayer { alpha = flicker }
    }
}

/** v1.10: Y2K glossi gradient heading text. */
@Composable
fun GlossyTitle(text: String, style: TextStyle, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    val brush = Brush.linearGradient(
        colors = listOf(Color(0xFF35BDF5), Color(0xFF884CFF), Color(0xFFFF49C8), Color(0xFFC9FF38)),
    )
    androidx.compose.material3.Text(
        text, modifier = modifier, color = Color.Unspecified,
        style = style.copy(brush = brush), textAlign = align,
    )
}

/** v1.10: Retro pixel hard-border chip/button modifier (8-bit look). */
fun Modifier.pixelHardBorder(borderColor: Color = Tk.Lime, inner: Color = Tk.OnLime, width: Int = 3): Modifier =
    this.then(
        Modifier
            .background(Tk.Surface)
            .border(1.dp, borderColor)
            .padding(2.dp)
            .background(inner)
            .border((width - 1).dp, borderColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )

/** v1.10: Retro blinking cursor — Search input me. */
@Composable
fun BlinkCaret(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "caret")
    val on by transition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "on",
    )
    if (on > 0.5f) Box(modifier.background(Tk.Lime).padding(horizontal = 1.dp)) {}
}

/** v1.10: Y2K glass input/card surface — translucent + gloss highlight. */
fun Modifier.glassSurface(shape: Shape = premiumSurfaceShape, alpha: Float = 0.10f): Modifier =
    this.then(
        Modifier.background(Color.White.copy(alpha = alpha), shape).border(1.dp, Color.White.copy(alpha = 0.25f), shape)
    )
