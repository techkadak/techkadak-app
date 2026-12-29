package com.techkadak.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techkadak.app.data.AppItem
import com.techkadak.app.data.CatalogMeta
import com.techkadak.app.data.IconLoader
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

/** v2.13.9 KadakStore home cheezein: headline ticker, featured crown, trending crown, New Year. */

@Composable
fun HeadlineTicker(text: String) {
    val transition = rememberInfiniteTransition(label = "headline")
    val x by transition.animateFloat(
        initialValue = 1f, targetValue = -1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "headlineX",
    )
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp).height(38.dp)
            .clip(RoundedCornerShape(50)).background(Tk.Lime).border(1.dp, Tk.Lime, RoundedCornerShape(50)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            "📢  $text",
            color = Tk.OnLime, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1, softWrap = false,
            modifier = Modifier.offset { IntOffset((x * 420).toInt(), 0) }.padding(start = 16.dp),
        )
    }
}

@Composable
fun FeaturedCrownCard(meta: CatalogMeta, apps: List<AppItem>, onOpen: (AppItem) -> Unit, onLink: (String) -> Unit) {
    val f = meta.featured ?: return
    val inCatalog = apps.firstOrNull { it.slug == f.slug }
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF3A2A00), Tk.Surface), start = Offset(0f, 0f), end = Offset(900f, 600f)))
            .border(1.5.dp, Color(0xFFFFC400), shape).cardAnimBorder(26.dp)
            .clickable { if (inCatalog != null) onOpen(inCatalog) else onLink(f.link) }
            .padding(16.dp),
    ) {
        Column {
            Text("👑 FEATURED APP", color = Color(0xFFFFC400), fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (inCatalog != null) {
                    AppIcon(inCatalog, 64.dp, 18.dp)
                } else {
                    FeaturedIcon(f.iconUrl, f.name)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(f.name, color = Tk.White, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (f.tagline.isNotBlank()) Text(f.tagline, color = Tk.Muted, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text("⬇", color = Color(0xFFFFC400), fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun FeaturedIcon(url: String?, name: String) {
    val ctx = LocalContext.current
    var bmp by remember(url) { androidx.compose.runtime.mutableStateOf(url?.let { IconLoader.peek(it) }) }
    LaunchedEffect(url) { if (bmp == null && url != null) bmp = IconLoader.load(ctx, url) }
    Box(
        Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Tk.Surface2).cardAnimBorder(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        val b = bmp
        if (b != null) {
            androidx.compose.foundation.Image(b.asImageBitmap(), name, Modifier.size(64.dp), contentScale = ContentScale.Crop)
        } else {
            Text(name.take(1).uppercase(), color = Tk.Lime, fontWeight = FontWeight.Black, fontSize = 24.sp)
        }
    }
}

@Composable
fun TrendingCrownRow(meta: CatalogMeta, apps: List<AppItem>, onOpen: (AppItem) -> Unit) {
    if (meta.trendingTop3.isEmpty()) return
    val today = LocalDate.now().toString()
    Column {
        SectionHeader(
            if (meta.trendingDate == today) tr("Aaj ka trending 👑", "Today's trending 👑") else tr("Trending 👑", "Trending 👑"),
            tr("Roz badalta hai — kal ke naye raja", "Changes daily — new kings tomorrow"),
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            meta.trendingTop3.take(3).forEach { t ->
                val app = apps.firstOrNull { it.slug == t.slug }
                val crown = when (t.rank) { 1 -> "👑"; 2 -> "🥈"; else -> "🥉" }
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(Tk.Surface)
                        .border(1.dp, if (t.rank == 1) Color(0xFFFFC400) else Tk.Line, RoundedCornerShape(20.dp))
                        .cardAnimBorder(20.dp)
                        .clickable(enabled = app != null) { app?.let(onOpen) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(crown, fontSize = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    if (app != null) AppIcon(app, 52.dp, 14.dp) else Box(Modifier.size(52.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(t.name, color = Tk.White, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("#${t.rank}", color = Tk.Lime, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/** New Year countdown: 1 Dec se 1 Jan tak dikhta hai, 2 Jan se apne aap gayab. */
@Composable
fun NewYearCard() {
    val today = LocalDate.now()
    val targetYear = if (today.monthValue == 1 && today.dayOfMonth == 1) today.year else today.year + 1
    val show = (today.monthValue == 12) || (today.monthValue == 1 && today.dayOfMonth == 1)
    if (!show) return
    val target = LocalDateTime.of(targetYear, 1, 1, 0, 0)
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            nowMs = System.currentTimeMillis()
        }
    }
    val now = LocalDateTime.now()
    val left = Duration.between(now, target)
    val celebration = today.monthValue == 1 && today.dayOfMonth == 1
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF101A3A), Color(0xFF2A0A3A)), start = Offset(0f, 0f), end = Offset(900f, 600f)))
            .border(1.dp, Color(0xFF7C4DFF), shape).cardAnimBorder(26.dp)
            .padding(16.dp),
    ) {
        if (celebration) Fireworks()
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (celebration) "🎉 HAPPY NEW YEAR $targetYear 🎉" else "🎆 Naya Saal $targetYear aa raha hai!",
                color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp,
            )
            Spacer(Modifier.height(10.dp))
            if (!celebration) {
                val d = left.toDays()
                val h = left.toHours() % 24
                val m = left.toMinutes() % 60
                val s = left.seconds % 60
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountBox(d, tr("Din", "Days"))
                    CountBox(h, tr("Ghante", "Hours"))
                    CountBox(m, tr("Minute", "Mins"))
                    CountBox(s, tr("Second", "Secs"))
                }
                Spacer(Modifier.height(8.dp))
                Text(tr("⏳ Live countdown — har second ghata hai", "⏳ Live countdown"), color = Color(0xFFB39DDB), style = MaterialTheme.typography.bodySmall)
            } else {
                Text(tr("Naya saal, naye kadak apps! 🔥", "New year, new kadak apps! 🔥"), color = Color(0xFFB39DDB), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CountBox(v: Long, label: String) {
    Column(
        Modifier.width(64.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.10f)).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(v.toString().padStart(2, '0'), color = Color(0xFF9BFF2E), fontWeight = FontWeight.Black, fontSize = 20.sp)
        Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 10.sp)
    }
}

@Composable
private fun Fireworks() {
    val transition = rememberInfiniteTransition(label = "fireworks")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart), label = "fw")
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val centers = listOf(Offset(size.width * 0.2f, size.height * 0.4f), Offset(size.width * 0.55f, size.height * 0.25f), Offset(size.width * 0.85f, size.height * 0.45f))
        val colors = listOf(Color(0xFFFFD740), Color(0xFFFF4FA0), Color(0xFF40C4FF))
        centers.forEachIndexed { ci, c ->
            val local = (t + ci * 0.33f) % 1f
            for (i in 0 until 18) {
                val ang = i / 18f * 6.28318f
                val dist = local * 52.dp.toPx()
                val pos = Offset(c.x + cos(ang) * dist, c.y + sin(ang) * dist + local * local * 26.dp.toPx())
                drawCircle(colors[ci].copy(alpha = 1f - local), radius = 2.4.dp.toPx(), center = pos)
            }
        }
    }
}
