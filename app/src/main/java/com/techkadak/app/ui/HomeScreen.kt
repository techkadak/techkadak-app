package com.techkadak.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.EmojiObjects
import androidx.compose.ui.platform.testTag
import com.techkadak.app.Config
import com.techkadak.app.R
import com.techkadak.app.data.AppItem
import com.techkadak.app.data.CardStyle
import com.techkadak.app.data.Catalog
import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.HomeSection
import com.techkadak.app.data.RemoteUi
import com.techkadak.app.data.SectionPref
import kotlin.math.absoluteValue

@Composable
fun TopBar(onSearch: () -> Unit, onToggleTheme: (() -> Unit)? = null, onDownloads: (() -> Unit)? = null, activeDownloads: Int = 0, onFeedback: (() -> Unit)? = null) {
    if (Tk.palette.design == DesignKind.EDITORIAL) {
        EditorialTopBar(onSearch, onToggleTheme, onDownloads, activeDownloads, onFeedback)
        return
    }
    val searchShape = when (Tk.palette.design) {
        DesignKind.YOUTUBE, DesignKind.NETFLIX -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(50)
    }
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).height(50.dp).clip(searchShape).background(Tk.Surface2).clickable(onClick = onSearch).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, null, tint = Tk.Muted)
            Spacer(Modifier.width(12.dp))
            Text(tr("Apps search karo…", "Search apps…"), color = Tk.Muted, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        if (onDownloads != null) {
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(44.dp).clip(CircleShape).background(Tk.Surface2).clickable(onClick = onDownloads), contentAlignment = Alignment.Center) {
                Icon(androidx.compose.material.icons.Icons.Rounded.Download, tr("Downloads", "Downloads"), tint = if (activeDownloads > 0) Tk.Lime else Tk.White)
                if (activeDownloads > 0) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(14.dp).clip(CircleShape).background(Tk.Lime), contentAlignment = Alignment.Center) {
                    Text("$activeDownloads", color = Tk.OnLime, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        if (onFeedback != null) {
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(44.dp).clip(CircleShape).background(Tk.Surface2).clickable(onClick = onFeedback).testTag("topbar_feedback"), contentAlignment = Alignment.Center) {
                Icon(androidx.compose.material.icons.Icons.Rounded.EmojiObjects, tr("Suggestion", "Suggestion"), tint = Tk.Lime)
            }
        }
        if (onToggleTheme != null) {
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(44.dp).clip(CircleShape).background(Tk.Surface2).clickable(onClick = onToggleTheme), contentAlignment = Alignment.Center) {
                Icon(if (Tk.isLight) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, tr("Light / Dark", "Light / Dark"), tint = Tk.White)
            }
        }
        Spacer(Modifier.width(6.dp))
        Image(painterResource(R.drawable.tk_logo), "Tech Kadak", Modifier.size(44.dp).clip(CircleShape).border(2.dp, Tk.Lime, CircleShape), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun EditorialTopBar(
    onSearch: () -> Unit,
    onToggleTheme: (() -> Unit)?,
    onDownloads: (() -> Unit)?,
    activeDownloads: Int,
    onFeedback: (() -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.tk_logo),
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(CircleShape).border(1.dp, Tk.Line, CircleShape),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text("TECH KADAK", color = Tk.White, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
            Text("THE APP JOURNAL", color = Tk.Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, maxLines = 1)
        }
        IconButton(onClick = onSearch, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Rounded.Search, tr("Search", "Search"), tint = Tk.White)
        }
        if (onDownloads != null) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(onClick = onDownloads, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Download, tr("Downloads", "Downloads"), tint = Tk.White)
                }
                if (activeDownloads > 0) Badge(Modifier.align(Alignment.TopEnd), containerColor = Tk.Lime) { Text("$activeDownloads") }
            }
        }
        if (onFeedback != null) {
            IconButton(onClick = onFeedback, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Rounded.EmojiObjects, tr("Suggestion", "Suggestion"), tint = Tk.Lime)
            }
        }
        if (onToggleTheme != null) {
            IconButton(onClick = onToggleTheme, modifier = Modifier.size(40.dp)) {
                Icon(if (Tk.isLight) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, tr("Light / Dark", "Light / Dark"), tint = Tk.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    data: UiData,
    remote: RemoteUi,
    sections: List<SectionPref>,
    favs: List<AppItem>,
    recent: List<AppItem>,
    isNew: (AppItem) -> Boolean,
    onOpen: (AppItem) -> Unit,
    onCategory: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onLink: (String) -> Unit,
    onAll: () -> Unit = {},
    onNewList: () -> Unit = {},
    onFavs: () -> Unit = {},
    onToggleTheme: (() -> Unit)? = null,
    onDownloads: (() -> Unit)? = null,
    onFeedback: (() -> Unit)? = null,
    activeDownloads: Int = 0,
    kits: List<com.techkadak.app.data.Kit> = emptyList(),
    videos: List<com.techkadak.app.data.TkVideo> = emptyList(),
    onKit: (com.techkadak.app.data.Kit) -> Unit = {},
    onKits: () -> Unit = {},
    onVideo: (com.techkadak.app.data.TkVideo) -> Unit = {},
    onVideos: () -> Unit = {},
) {
    val apps = data.apps
    Column(Modifier.fillMaxSize()) {
        TopBar(onSearch, onToggleTheme, onDownloads, activeDownloads, onFeedback)
        TkRefreshBox(refreshing = data.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            if (data.loading && apps.isEmpty()) {
                HomeSkeleton()
                return@TkRefreshBox
            }
            val cats = remember(apps) { Catalog.categories(apps, Config.CATEGORIES) }
            val featured = remember(apps, remote.featuredSlug) {
                val f = Catalog.featured(apps, remote.featuredSlug)
                listOfNotNull(f) + apps.filter { it != f }.take(4)
            }
            val top = remember(apps) { Catalog.topPicks(apps) }
            val uiHome = HomeRegistry.byName(LocalUiStudio.current.homePreset)
            val homeGrid = uiHome.grid
            val homeGlass = uiHome.glassOverlay
            val homeCore = uiHome.core.id
            val homeList = !uiHome.grid && uiHome.dense
            val homeListState = androidx.compose.foundation.lazy.rememberLazyListState()
            LaunchedEffect(homeListState) {
                var lastIndex = 0
                var lastOffset = 0
                androidx.compose.runtime.snapshotFlow { homeListState.firstVisibleItemIndex to homeListState.firstVisibleItemScrollOffset }
                    .collect { (idx, off) ->
                        if (idx == lastIndex) noteScrollDelta((off - lastOffset).toFloat())
                        else noteScrollDelta(900f)
                        lastIndex = idx; lastOffset = off
                    }
            }
            LazyColumn(Modifier.fillMaxSize(), state = homeListState, contentPadding = PaddingValues(bottom = 24.dp)) {
                if (homeGlass) {
                    item(key = "glassstrip") {
                        Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).height(8.dp)
                            .clip(RoundedCornerShape(999.dp)).background(Tk.White.copy(alpha = 0.08f)))
                    }
                }
                if (homeCore == "dashboard") {
                    item(key = "dash_metrics") {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("${apps.size} apps", "Free", "Verified").forEach { m0 ->
                                Surface(color = Tk.Surface2, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                                    Text(m0, color = Tk.Lime, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 12.dp), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
                if (homeCore == "magazine") {
                    item(key = "magazine_masthead") {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
                            Text(
                                "TECH KADAK  /  APP JOURNAL",
                                color = Tk.Lime,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                tr("Technology, thoughtfully picked.", "Technology, thoughtfully picked."),
                                color = Tk.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(Modifier.height(7.dp))
                            Text(tr("Naye apps aur digital tools ki curated guide", "A curated guide to new apps and digital tools"), color = Tk.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (homeCore == "cyber") {
                    item(key = "cyber_masthead") {
                        Surface(
                            color = Tk.Surface2,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Tk.Lime.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("RADAR // DISCOVERY FEED", color = Tk.Lime, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                                Text("✦", color = Tk.Lime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                if (uiHome.chips) {
                    item {
                        if (Tk.palette.design == DesignKind.STOREFRONT) {
                            StoreCategoryRail(cats, onAll, onCategory)
                        } else {
                            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item { Chip(tr("Sab apps", "All apps"), true) { onAll() } }
                                items(cats, key = { it.first }) { (c, _) -> Chip(Catalog.shortName(c), false) { onCategory(c) } }
                            }
                        }
                    }
                }
                remote.maintenanceMessage?.let { m -> item { MaintenanceStrip(m) } }
                if (data.offlineNote) item { OfflineStrip() }
                if (remote.hasAnnouncement) item { AnnouncementStrip(remote.announcementText, remote.announcementUrl, onLink) }
                // v2.13.9 KadakStore cheezein: headline, featured crown, New Year, trending crown
                data.meta.headline?.let { hl -> item(key = "kadak_headline") { HeadlineTicker(hl.text) } }
                if (data.meta.featured != null) item(key = "kadak_featured") { FeaturedCrownCard(data.meta, apps, onOpen, onLink) }
                item(key = "kadak_newyear") { NewYearCard() }
                if (data.meta.trendingTop3.isNotEmpty()) item(key = "kadak_trending") { TrendingCrownRow(data.meta, apps, onOpen) }
                sections.filter { it.visible }.forEach { sp ->
                    when (sp.section) {
                        HomeSection.FEATURED -> if (uiHome.hero != "hidden") item(key = "featured") { FeaturedPager(featured, onOpen) }
                        HomeSection.DISCOVERIES -> {
                            val days = Catalog.byDay(apps)
                            val today = days.firstOrNull { it.first == java.time.LocalDate.now().toString() }
                            val todayApps = today?.second ?: emptyList()
                            if (todayApps.isNotEmpty()) {
                                item(key = "h_disc") { SectionHeader(tr("Aaj ki Discoveries 🔥", "Today's Discoveries 🔥"), tr("Roz 10–15 verified apps — bot se", "10–15 verified apps daily — by bot")) }
                                if (homeGrid) item(key = "r_disc_grid") {
                                    NewGridRow(
                                        todayApps.take(6), { true }, onOpen,
                                        bigFirst = homeCore == "bento" || homeCore == "dashboard",
                                        cornerDp = uiHome.corner,
                                        spacing = uiHome.spacing,
                                        glow = uiHome.glow,
                                        largeTitles = uiHome.bigType
                                    )
                                }
                                else if (homeList) item(key = "r_disc_list") { AppRow(todayApps.take(14), { true }, onOpen, style = CardStyle.LIST) }
                                else item(key = "r_disc") { AppRow(todayApps.take(12), { true }, onOpen) }
                            }
                        }
                        HomeSection.NEW -> {
                            item(key = "h_new") { SectionHeader(tr("Naye Apps 🔥", "New apps 🔥"), tr("Roz 10–15 verified apps", "10–15 verified apps daily")) { onNewList() } }
                            if (homeGrid) item(key = "r_new_grid") {
                                NewGridRow(
                                    apps.take(8), isNew, onOpen,
                                    bigFirst = homeCore == "bento" || homeCore == "dashboard",
                                    cornerDp = uiHome.corner,
                                    spacing = uiHome.spacing,
                                    glow = uiHome.glow,
                                    largeTitles = uiHome.bigType
                                )
                            }
                            else if (homeList) item(key = "r_new_list") { AppRow(apps.take(14), isNew, onOpen, style = CardStyle.LIST) }
                            else item(key = "r_new") { AppRow(apps.take(12), isNew, onOpen) }
                        }
                        HomeSection.KITS -> if (kits.isNotEmpty()) {
                            item(key = "h_kits") { SectionHeader(tr("Kits 🎒", "Kits 🎒"), tr("Ek tap me poora set install", "Install a whole set in one tap")) { onKits() } }
                            item(key = "r_kits") { KitsRow(kits, apps, onKit) }
                        }
                        HomeSection.VIDEOS -> if (videos.isNotEmpty()) {
                            item(key = "h_vid") { SectionHeader(tr("Tech Kadak Videos ▶️", "Tech Kadak Videos ▶️"), tr("Rohit ke naye tutorials", "Rohit's latest tutorials")) { onVideos() } }
                            item(key = "r_vid") { VideosRow(videos, onVideo) }
                        }
                        HomeSection.FAVOURITES -> if (favs.isNotEmpty()) {
                            item(key = "h_fav") { SectionHeader(tr("Meri Pasand ❤️", "My favourites ❤️"), tr("${favs.size} apps saved", "${favs.size} saved apps")) { onFavs() } }
                            item(key = "r_fav") { AppRow(favs.take(15), isNew, onOpen) }
                        }
                        HomeSection.RECENT -> if (recent.isNotEmpty()) {
                            item(key = "h_rec") { SectionHeader(tr("Haal me dekhe", "Recently viewed")) }
                            item(key = "r_rec") { AppRow(recent.take(15), isNew, onOpen) }
                        }
                        HomeSection.TOP -> {
                            item(key = "h_top") { SectionHeader(tr("Top picks", "Top picks"), tr("Tech Kadak ki pasand", "Tech Kadak's picks")) }
                            item(key = "r_top") {
                                if (Tk.palette.design == DesignKind.STOREFRONT || Tk.palette.design == DesignKind.EDITORIAL) StoreTopPicks(top.take(8), isNew, onOpen)
                                else TopPicksGrid(top.take(6), isNew, onOpen)
                            }
                        }
                        HomeSection.CATEGORIES -> cats.forEach { (c, n) ->
                            item(key = "h_$c") { SectionHeader(Catalog.shortName(c), "${Catalog.tagline(c)} • $n apps") { onCategory(c) } }
                            item(key = "r_$c") { AppRow(Catalog.inCategory(apps, c).take(15), isNew, onOpen) }
                        }
                        HomeSection.CHART -> {
                            item(key = "h_chart") { SectionHeader(tr("Sabse zyada kaam ke", "Most useful"), "Top chart") }
                            itemsIndexed(top.drop(6).take(8), key = { _, a -> "chart_" + a.slug }) { i, a ->
                                AppListItem(a, rank = i + 1, isNew = isNew(a)) { onOpen(a) }
                            }
                        }
                    }
                }
                item { FooterNote() }
            }
        }
    }
}

@Composable
private fun StoreCategoryRail(
    categories: List<Pair<String, Int>>,
    onAll: () -> Unit,
    onCategory: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(
                Modifier.width(68.dp).clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF123D30)).clickable(onClick = onAll)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Rounded.Apps, null, tint = Color.White, modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(5.dp))
                Text(tr("Sab apps", "All apps"), color = Color.White, fontSize = 10.sp, maxLines = 1, softWrap = false)
            }
        }
        items(categories, key = { it.first }) { (category, _) ->
            Column(
                Modifier.width(68.dp).clip(RoundedCornerShape(18.dp))
                    .clickable { onCategory(category) }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(categoryIcon(category), null, tint = Color(0xFF173B2E), modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(5.dp))
                Text(Catalog.shortName(category), color = Tk.Muted, fontSize = 10.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun StoreTopPicks(apps: List<AppItem>, isNew: (AppItem) -> Boolean, onOpen: (AppItem) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(apps, key = { it.slug }) { app ->
            Column(
                Modifier.width(176.dp).clip(RoundedCornerShape(24.dp))
                    .background(Tk.Surface).clickable { onOpen(app) }
                    .padding(12.dp),
            ) {
                AppIcon(app, 112.dp, 22.dp)
                Spacer(Modifier.height(10.dp))
                Text(app.name, color = Tk.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(Catalog.shortName(app.categories.firstOrNull().orEmpty()), color = Tk.Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriceBadge(app.pricing)
                    Spacer(Modifier.weight(1f))
                    Text(if (isNew(app)) tr("NAYA", "NEW") else "↗", color = Tk.Lime, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun MaintenanceStrip(text: String) {
    Row(
        Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Tk.Lime).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Build, null, tint = Tk.OnLime, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Tk.OnLime, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OfflineStrip() {
    Row(
        Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Tk.Surface2).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.CloudOff, null, tint = Tk.Lime, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(tr("Net nahi hai — saved list dikha rahe hain. Neeche kheench ke refresh karo.", "Offline — showing the saved list. Pull down to refresh."), color = Tk.Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AnnouncementStrip(text: String, url: String?, onLink: (String) -> Unit) {
    Row(
        Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Tk.LimeSoft)
            .border(1.dp, Tk.Lime, RoundedCornerShape(14.dp)).clickable(enabled = url != null) { url?.let(onLink) }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Campaign, null, tint = Tk.Lime, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Tk.White, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun FeaturedPager(items: List<AppItem>, onOpen: (AppItem) -> Unit) {
    if (items.isEmpty()) return
    val state = rememberPagerState { items.size }
    Column {
        HorizontalPager(state, contentPadding = PaddingValues(horizontal = 18.dp), pageSpacing = 12.dp) { page ->
            val off = ((state.currentPage - page) + state.currentPageOffsetFraction).absoluteValue
            Box(Modifier.graphicsLayer { val s = 1f - 0.06f * off.coerceIn(0f, 1f); scaleY = s; alpha = 1f - 0.3f * off.coerceIn(0f, 1f) }) {
                FeaturedCard(items[page], if (page == 0) tr("AAJ KA APP", "APP OF THE DAY") else tr("NAYA APP", "NEW APP")) { onOpen(items[page]) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(items.size) { i ->
                val sel = state.currentPage == i
                Box(Modifier.padding(3.dp).height(6.dp).width(if (sel) 20.dp else 6.dp).clip(CircleShape).background(if (sel) Tk.Lime else Tk.Line))
            }
        }
    }
}

@Composable
fun FeaturedCard(app: AppItem, tag: String, onClick: () -> Unit) {
    val retro = Tk.palette.isRetro
    val storefront = Tk.palette.design == DesignKind.STOREFRONT
    val editorial = Tk.palette.design == DesignKind.EDITORIAL
    val shape = if (retro) RoundedCornerShape(4.dp) else RoundedCornerShape(26.dp)
    val tagShape = if (retro) RoundedCornerShape(2.dp) else RoundedCornerShape(50)
    Box(
        Modifier.fillMaxWidth().height(214.dp).clip(shape)
            .then(
                if (storefront) Modifier.background(Brush.linearGradient(listOf(Color(0xFF0B6248), Color(0xFF12392F)), start = Offset(0f, 0f), end = Offset(900f, 700f)))
                else if (editorial || retro) Modifier.background(Tk.Surface)
                else Modifier.background(Brush.linearGradient(listOf(Tk.HeroStart, Tk.Surface), start = Offset(0f, 0f), end = Offset(900f, 700f)))
            )
            .border(if (retro) 2.dp else 1.dp, Tk.Line, shape)
            .cardAnimBorder(if (retro) 4.dp else 26.dp)
            .pressable(onClick),
    ) {
        if (!editorial) Box(Modifier.size(260.dp).align(Alignment.TopEnd).graphicsLayer { translationX = 120f; translationY = -120f }
            .background(Brush.radialGradient(listOf(Tk.Glow, Color.Transparent))))
        // secondary mesh blob (BitChord-ish ambient tone)
        if (!editorial) Box(Modifier.size(220.dp).align(Alignment.BottomStart).graphicsLayer { translationX = -90f; translationY = 70f }
            .background(Brush.radialGradient(listOf(Tk.Muted.copy(alpha = 0.28f), Color.Transparent))))
        Text(
            "KADAK", Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 6.dp).alpha(0.08f),
            color = Tk.Lime, fontFamily = Display, fontWeight = FontWeight.Black, fontSize = 40.sp,
        )
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Text(
                tag, Modifier.clip(tagShape).background(if (storefront) Color.White else if (editorial) Tk.Surface2 else Tk.Lime).padding(horizontal = 10.dp, vertical = 4.dp),
                color = if (storefront) Color(0xFF0B6248) else if (editorial) Tk.Lime else Tk.OnLime, fontFamily = if (editorial) FontFamily.Serif else Display, fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app, 76.dp, 20.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.name, color = if (storefront) Color.White else Tk.White, style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PriceBadge(app.pricing)
                        Spacer(Modifier.width(8.dp))
                        Text(Catalog.shortName(app.categories.firstOrNull() ?: ""), color = if (storefront) Color.White.copy(alpha = 0.78f) else Tk.Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(app.what, color = if (storefront) Color.White.copy(alpha = 0.88f) else Tk.TextSoft, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TopPicksGrid(apps: List<AppItem>, isNew: (AppItem) -> Boolean, onOpen: (AppItem) -> Unit) {
    // Play ke "suggested" jaisa: 3 ki 2 column list, side scroll
    val cols = apps.chunked(3)
    LazyRow(contentPadding = PaddingValues(horizontal = 0.dp)) {
        items(cols, key = { col -> col.first().slug }) { col ->
            Column(Modifier.width(320.dp)) { col.forEach { a -> AppListItem(a, isNew = isNew(a)) { onOpen(a) } } }
        }
    }
}

@Composable
private fun FooterNote() {
    Text(
        tr("Tech Kadak kisi app ki APK khud host nahi karta. Har DOWNLOAD button app ke official page (F-Droid / GitHub / Play Store / website) pe le jaata hai.", "Tech Kadak never hosts APKs. Every DOWNLOAD button opens the app's official page (F-Droid / GitHub / Play Store / website)."),
        Modifier.padding(horizontal = 24.dp, vertical = 26.dp), color = Tk.Dim, style = MaterialTheme.typography.bodySmall,
    )
}


@Composable
private fun NewGridRow(
    apps: List<AppItem>,
    isNew: (AppItem) -> Boolean,
    onOpen: (AppItem) -> Unit,
    bigFirst: Boolean = false,
    cornerDp: Int = 16,
    spacing: Float = 1f,
    glow: Boolean = false,
    largeTitles: Boolean = false
) {
    val pairs = apps.chunked(2)
    val corner = cornerDp.coerceIn(6, 30).dp
    val rowGap = (10f * spacing.coerceIn(0.8f, 1.4f)).dp
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(rowGap)) {
        pairs.forEachIndexed { idx, row ->
            if (bigFirst && idx == 0) {
                row.forEach { app ->
                    Surface(
                        color = Tk.Surface2,
                        shape = RoundedCornerShape(corner),
                        border = if (glow) androidx.compose.foundation.BorderStroke(1.dp, Tk.Lime.copy(alpha = 0.45f)) else null,
                        modifier = Modifier.fillMaxWidth().height(96.dp).clickable { onOpen(app) }
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(app, 56.dp, 14.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.name, color = Tk.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(Catalog.shortName(app.categories.firstOrNull() ?: ""), color = Tk.Muted, style = MaterialTheme.typography.labelSmall)
                                if (isNew(app)) Text("NEW", color = Tk.Lime, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            } else {
            Row(horizontalArrangement = Arrangement.spacedBy(rowGap)) {
                row.forEach { app ->
                    Surface(
                        color = Tk.Surface2,
                        shape = RoundedCornerShape(corner),
                        border = if (glow) androidx.compose.foundation.BorderStroke(1.dp, Tk.Lime.copy(alpha = 0.45f)) else null,
                        modifier = Modifier.weight(1f).clickable { onOpen(app) }
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            AppIcon(app, 44.dp, 12.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(app.name, color = Tk.White, fontSize = if (largeTitles) 14.sp else 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(Catalog.shortName(app.categories.firstOrNull() ?: ""), color = Tk.Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            if (isNew(app)) {
                                Text("NEW", color = Tk.Lime, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
