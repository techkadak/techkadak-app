@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.techkadak.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techkadak.app.Config
import com.techkadak.app.data.AppItem
import com.techkadak.app.data.Catalog
import com.techkadak.app.data.Dates
import com.techkadak.app.install.ApkSource
import com.techkadak.app.install.DlStatus

@Composable
fun DetailScreen(
    app: AppItem,
    all: List<AppItem>,
    isNew: (AppItem) -> Boolean,
    onBack: () -> Unit,
    onLink: (String) -> Unit,
    onShare: (AppItem) -> Unit,
    onOpen: (AppItem) -> Unit,
    isFav: Boolean = false,
    onFav: () -> Unit = {},
    onWeb: (String) -> Unit = onLink,
    install: InstallUiState? = null,
    installActions: InstallActions = InstallActions(),
    botClock: Float? = null,
    videos: List<com.techkadak.app.data.TkVideo> = emptyList(),
    onVideo: (com.techkadak.app.data.TkVideo) -> Unit = {},
    onPoster: (() -> Unit)? = null,
    user: com.techkadak.app.auth.TkUser? = null,
    onLogin: () -> Unit = {},
) {
    var shown by remember(app.slug) { mutableStateOf(false) }
    LaunchedEffect(app.slug) { shown = true }
    val links = app.downloadLinks
    val primary = links.firstOrNull()
    val storefront = Tk.palette.design == DesignKind.STOREFRONT || Tk.palette.design == DesignKind.EDITORIAL
    val similar = remember(app.slug, all) {
        all.filter { it.slug != app.slug && it.categories.any { c -> c in app.categories } }.take(12)
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Wapas", "Back"), tint = Tk.White) }
            Spacer(Modifier.weight(1f))
            if (!storefront) FavButton(isFav, onToggle = onFav)
            IconButton(onClick = { onShare(app) }) { Icon(Icons.Rounded.Share, "Share", tint = Tk.White) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            AnimatedVisibility(shown, enter = fadeIn() + slideInVertically { it / 8 }) {
                Column {
                    // Header
                    if (storefront) {
                        StorefrontAppHero(app)
                    } else {
                        Row(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(app, 92.dp, 22.dp)
                            Spacer(Modifier.width(18.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.name, style = MaterialTheme.typography.headlineMedium, color = Tk.White)
                                Spacer(Modifier.height(4.dp))
                                Text(Catalog.developer(app), color = Tk.Lime, style = MaterialTheme.typography.titleSmall)
                                Text(app.categories.joinToString(" • ") { Catalog.shortName(it) }, color = Tk.Muted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    // Stats row (Play jaisa)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Stat(app.pricing.uppercase(), tr("Price", "Price"), Modifier.weight(1f))
                        StatDivider()
                        Stat(if (Catalog.isOpenSource(app)) "OPEN" else "—", tr("Source code", "Source code"), Modifier.weight(1f))
                        StatDivider()
                        Stat(shortPlatform(app.platforms), "Platform", Modifier.weight(1f))
                        StatDivider()
                        Stat(Dates.pretty(app.added).substringBeforeLast(' ').ifEmpty { "—" }, tr("Add hua", "Added"), Modifier.weight(1f))
                    }
                    if (install != null && !storefront) {
                        InstallCard(install, installActions, Modifier.padding(horizontal = 20.dp), botClock)
                    } else if (install == null && primary != null && !storefront) {
                        LimeButton("DOWNLOAD", Modifier.padding(horizontal = 20.dp).fillMaxWidth(), Icons.Rounded.Download) { onLink(primary.url) }
                        Text(
                            "${Catalog.downloadLabel(primary)} • " + tr("official link", "official link"),
                            Modifier.fillMaxWidth().padding(top = 6.dp), textAlign = TextAlign.Center, color = Tk.Muted, style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    // chips
                    FlowRow(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoChip(Icons.Rounded.Sell, app.pricing)
                        if (Catalog.isOpenSource(app)) InfoChip(Icons.Rounded.Code, "Open-source")
                        if (app.links.any { it.label.equals("F-Droid", true) }) InfoChip(Icons.Rounded.Shield, tr("F-Droid pe", "On F-Droid"))
                        if (app.verified != null) InfoChip(Icons.Rounded.Verified, tr("Check kiya ", "Checked ") + Dates.pretty(app.verified))
                        if (isNew(app)) InfoChip(Icons.Rounded.NewReleases, tr("Naya", "New"))
                    }
                    if (install != null && links.isNotEmpty()) {
                        Text(tr("Official links", "Official links"), Modifier.padding(start = 20.dp, top = 4.dp, bottom = 8.dp), color = Tk.Muted, style = MaterialTheme.typography.labelMedium)
                        FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            links.forEach { l -> OutlineButton(l.label, icon = Icons.AutoMirrored.Rounded.OpenInNew) { onLink(l.url) } }
                        }
                    } else if (links.size > 1) {
                        Text(tr("Aur jagah se lo", "Other official sources"), Modifier.padding(start = 20.dp, top = 4.dp, bottom = 8.dp), color = Tk.Muted, style = MaterialTheme.typography.labelMedium)
                        FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            links.drop(1).forEach { l -> OutlineButton(l.label, icon = Icons.AutoMirrored.Rounded.OpenInNew) { onLink(l.url) } }
                        }
                    }
                }
            }
            ScreenshotCarousel(app.screenshots, Modifier.padding(top = 12.dp))
            HorizontalDivider(Modifier.padding(top = 20.dp), color = Tk.Line)
            ReviewsSection(app.slug, app.name, user, onLogin)
            HorizontalDivider(color = Tk.Line)
            Section(tr("Is app ke baare me", "About this app")) {
                Text(app.what, color = Tk.White, style = MaterialTheme.typography.bodyLarge)
            }
            if (app.replaces != null) {
                Section("Paid ka FREE jawab") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PAID ❌", color = Tk.Muted, style = MaterialTheme.typography.labelLarge)
                        Text("  ${app.replaces}  →  ", color = Tk.White, style = MaterialTheme.typography.bodyMedium)
                        Text("FREE ✅", color = Tk.Lime, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            if (app.description.isNotBlank()) Section(tr("Poori jaankari", "Full details")) { Text(app.description, color = Tk.White, style = MaterialTheme.typography.bodyMedium) }
            if (app.guide.isNotEmpty()) Section(tr("Kaise use karein — step by step", "How to use — step by step")) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    app.guide.forEachIndexed { i, step ->
                        Row {
                            Text("${i + 1}.", color = Tk.Lime, fontWeight = FontWeight.Black, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(8.dp))
                            Text(step, color = Tk.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            app.priceNote?.let { Section(tr("Paisa", "Pricing")) { Text(it, color = Tk.White, style = MaterialTheme.typography.bodyMedium) } }
            app.limit?.let { lim ->
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Tk.Surface2).border(1.dp, Tk.Line, RoundedCornerShape(16.dp)).padding(14.dp),
                ) {
                    Text("⚠️", fontSize = 16.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Limit", color = Tk.Lime, style = MaterialTheme.typography.labelLarge)
                        Text(lim, color = Tk.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            app.platforms?.let { Section(tr("Kahan chalega", "Platforms")) { Text(it, color = Tk.White, style = MaterialTheme.typography.bodyMedium) } }
            app.instagramPost?.let { p ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    OutlineButton(tr("Instagram post dekho", "See the Instagram post"), Modifier.fillMaxWidth(), Icons.Rounded.PlayCircle) { onLink(p.url) }
                }
            }
            DetailVideos(app, videos, onVideo)
            if (onPoster != null) {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    LimeButton(tr("Poster share karo", "Share a poster"), Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome) { onPoster() }
                }
            }
            Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                OutlineButton(tr("Website pe poori detail", "Full details on website"), Modifier.fillMaxWidth(), Icons.Rounded.Language) { onWeb(app.pageUrl(Config.SITE_BASE)) }
            }
            if (similar.isNotEmpty()) {
                SectionHeader(tr("Isi tarah ke apps", "Similar apps"))
                AppRow(similar, isNew, onOpen)
            }
            Text(
                tr("Hum APK khud host nahi karte — DOWNLOAD hamesha app ke official page pe le jaata hai. Install se pehle permissions dekh lena.", "We never host APKs — DOWNLOAD always opens the app's official page. Check permissions before installing."),
                Modifier.padding(horizontal = 24.dp, vertical = 24.dp), color = Tk.Dim, style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(24.dp))
        }
        if (storefront && (install != null || primary != null)) {
            StorefrontDetailAction(install, primary?.url, installActions, onLink, isFav, onFav)
        }
    }
}

@Composable
private fun StorefrontAppHero(app: AppItem) {
    val editorial = Tk.palette.design == DesignKind.EDITORIAL
    val heroStart = if (editorial) Tk.HeroStart else Color(0xFFE8F7EF)
    val heroEnd = if (editorial) Tk.Surface2 else Color(0xFFD4F0E2)
    val iconSurface = if (editorial) Tk.Surface else Color.White
    val iconLine = if (editorial) Tk.Line else Color(0xFFC6E5D3)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
            .border(1.dp, Tk.Line, RoundedCornerShape(28.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(104.dp).clip(RoundedCornerShape(24.dp))
                    .background(iconSurface).border(1.dp, iconLine, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) { AppIcon(app, 84.dp, 18.dp) }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(app.name, style = MaterialTheme.typography.headlineMedium, color = if (editorial) Tk.White else Color(0xFF102B22), maxLines = 3)
                Spacer(Modifier.height(6.dp))
                Text(Catalog.developer(app), color = if (editorial) Tk.Lime else Color(0xFF267453), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(app.categories.joinToString(" • ") { Catalog.shortName(it) }, color = if (editorial) Tk.Muted else Color(0xFF547365), style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("PRICE", "PRICE"), color = Tk.Muted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(8.dp))
            PriceBadge(app.pricing)
            Spacer(Modifier.weight(1f))
            Text(Catalog.shortName(app.categories.firstOrNull().orEmpty()), color = Tk.Lime, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun StorefrontDetailAction(
    install: InstallUiState?,
    fallbackUrl: String?,
    actions: InstallActions,
    onLink: (String) -> Unit,
    isFav: Boolean,
    onFav: () -> Unit,
) {
    val dl = install?.dl
    val action: () -> Unit
    val label: String
    val icon: ImageVector
    when {
        install == null -> {
            label = tr("OFFICIAL DOWNLOAD", "OFFICIAL DOWNLOAD")
            icon = Icons.Rounded.Download
            action = { fallbackUrl?.let(onLink) }
        }
        install.source.kind == ApkSource.Kind.PLAY -> {
            label = if (install.installed) tr("OPEN APP", "OPEN APP") else tr("PLAY STORE PAR KHOLO", "OPEN PLAY STORE")
            icon = if (install.installed) Icons.AutoMirrored.Rounded.OpenInNew else Icons.Rounded.Shop
            action = if (install.installed) actions.onOpen else actions.onPlay
        }
        install.source.kind == ApkSource.Kind.WEB -> {
            label = tr("OFFICIAL WEBSITE", "OFFICIAL WEBSITE")
            icon = Icons.Rounded.Language
            action = { install.source.link?.let(onLink) }
        }
        dl?.status == DlStatus.RUNNING || dl?.status == DlStatus.QUEUED || dl?.status == DlStatus.WAITING_NET -> {
            label = tr("DOWNLOAD CHAL RAHA HAI", "DOWNLOADING")
            icon = Icons.Rounded.Download
            action = actions.onDownloads
        }
        dl?.status == DlStatus.PAUSED -> {
            label = tr("DOWNLOAD JAARI RAKHO", "RESUME DOWNLOAD")
            icon = Icons.Rounded.PlayArrow
            action = actions.onResume
        }
        dl?.status == DlStatus.FAILED -> {
            label = tr("DOBARA KOSHISH", "TRY AGAIN")
            icon = Icons.Rounded.Refresh
            action = actions.onResume
        }
        dl?.status == DlStatus.DONE && (!install.installed || install.hasUpdate) -> {
            label = tr("INSTALL KARO", "INSTALL")
            icon = Icons.Rounded.InstallMobile
            action = actions.onInstall
        }
        install.installed && install.hasUpdate -> {
            label = tr("UPDATE DOWNLOAD", "DOWNLOAD UPDATE")
            icon = Icons.Rounded.SystemUpdate
            action = actions.onDownload
        }
        install.installed -> {
            label = tr("APP KHOLO", "OPEN APP")
            icon = Icons.AutoMirrored.Rounded.OpenInNew
            action = actions.onOpen
        }
        else -> {
            label = tr("INSTALL KARO", "INSTALL")
            icon = Icons.Rounded.Download
            action = actions.onDownload
        }
    }
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding()
            .background(Tk.Surface).border(width = 1.dp, color = Tk.Line)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)
                .border(1.dp, Tk.Line, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) { FavButton(isFav, onToggle = onFav) }
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(18.dp))
                .background(Tk.Lime).clickable(onClick = action)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, null, tint = Tk.OnLime, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = Tk.OnLime, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

private fun shortPlatform(p: String?): String {
    if (p == null) return "—"
    val l = p.lowercase()
    val n = listOf("android", "ios", "windows", "mac", "linux", "web").count { l.contains(it) }
    return when {
        n >= 3 -> "SAB PE"
        l.contains("android") -> "ANDROID"
        l.contains("web") -> "WEB"
        else -> p.substringBefore(',').substringBefore('/').trim().uppercase().take(8)
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Tk.White, fontFamily = Display, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(label, color = Tk.Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
    }
}

@Composable
private fun StatDivider() = Box(Modifier.width(1.dp).height(28.dp).background(Tk.Line))

@Composable
private fun InfoChip(icon: ImageVector, text: String) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(Tk.Surface2).border(1.dp, Tk.Line, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Tk.Lime, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Tk.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(title, color = Tk.White, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        content()
    }
}
