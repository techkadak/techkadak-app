package com.techkadak.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import com.techkadak.app.Config
import com.techkadak.app.data.AppItem
import com.techkadak.app.data.Catalog
import com.techkadak.app.data.UserSettings
import com.techkadak.app.MainActivity
import com.techkadak.app.data.uiStudio.NavRegistry
import com.techkadak.app.data.uiStudio.UiStudioConfig
import com.techkadak.app.data.uiStudio.UiStudioPrefs
import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.uiStudio.AppearanceKind
import com.techkadak.app.data.uiStudio.CardLook
import com.techkadak.app.data.uiStudio.PalettePreset
import com.techkadak.app.firebase.TkFirebase
import android.net.Uri
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

enum class TabId(val hi: String, val en: String, val on: ImageVector, val off: ImageVector) {
    Home("Home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    Categories("Categories", "Categories", Icons.Rounded.GridView, Icons.Outlined.GridView),
    Search("Search", "Search", Icons.Rounded.Search, Icons.Outlined.Search),
    Browser("Browser", "Browser", Icons.Rounded.Public, Icons.Outlined.Public),
    Favs("Pasand", "Saved", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    Profile("Profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person),
    CalcX("CalcX", "CalcX", Icons.Rounded.Calculate, Icons.Outlined.Calculate);

    val label: String get() = tr(hi, en)
}

sealed interface Route {
    data class Detail(val slug: String) : Route
    data class Category(val name: String) : Route
    data class AllApps(val category: String? = null) : Route
    data class Web(val url: String) : Route
    data object Search : Route
    data object Settings : Route
    data object Customize : Route
    data object About : Route
    data object NewApps : Route
    data object Licenses : Route
    data object Downloads : Route
    data object Kits : Route
    data class Kit(val id: String) : Route
    data object Videos : Route
    data object Admin : Route
    data object Feedback : Route
}

val LocalUiStudio = staticCompositionLocalOf { UiStudioConfig() }


fun runUiStudioSave(vm: MainViewModel, c: UiStudioConfig) {
    // Save only — config flow updates LocalUiStudio provider and the UI recomposes live.
    vm.viewModelScope.launch { UiStudioPrefs.save(vm.getApplication<android.app.Application>(), c) }
}
private enum class Overlay { Login, Verify, Phone }

@Composable
fun BottomBar(tab: TabId, newCount: Int, favCount: Int = 0, onTab: (TabId) -> Unit) {
    // ── Premium curved floating dock: scrollable, raised circular active bubble ──
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    val progress = remember { Animatable(tab.ordinal.toFloat()) }
    val selectedOrdinal = tab.ordinal

    // Theme-aware colors per spec
    val isLight = Tk.palette.isLight
    val dockColor = when (Tk.palette.design) {
        DesignKind.STOREFRONT -> Color(0xFF10251E)
        DesignKind.EDITORIAL -> Color(0xFFFAF7EF)
        else -> if (isLight) Color.White else Color(0xFF191919)
    }
    val dockBorder = if (Tk.palette.design == DesignKind.EDITORIAL) Color(0xFFDED6C8) else if (isLight) Color(0xFFE5E5EA) else Color(0xFF303030)
    val bubbleColor = when (Tk.palette.design) {
        DesignKind.SPOTIFY -> Tk.Lime
        DesignKind.YOUTUBE, DesignKind.NETFLIX -> Tk.palette.accent
        DesignKind.APP_STORE -> Color(0xFF007AFF)
        DesignKind.STOREFRONT -> Tk.Lime
        DesignKind.EDITORIAL -> Tk.Lime
        else -> if (isLight) Color(0xFF171717) else Color.White
    }
    val bubbleIcon = when (Tk.palette.design) {
        DesignKind.SPOTIFY -> Color(0xFF071B0D)
        DesignKind.YOUTUBE, DesignKind.NETFLIX, DesignKind.APP_STORE -> Color.White
        DesignKind.STOREFRONT -> Color(0xFF10251E)
        DesignKind.EDITORIAL -> Tk.OnLime
        else -> if (isLight) Color.White else Color(0xFF111111)
    }
    val inactiveIcon = if (Tk.palette.design == DesignKind.EDITORIAL) Color(0xFF5E5A52) else if (isLight) Color(0xFF777777) else Color(0xFFA0A0A0)
    val labelColor = if (Tk.palette.design == DesignKind.EDITORIAL) Color(0xFF756F64) else if (isLight) Color(0xFF666666) else Color(0xFFB0B0B0)
    val selectedLabel = if (Tk.palette.design == DesignKind.EDITORIAL) Tk.Lime else if (isLight) Color(0xFF111111) else Color.White

    val haptics = LocalHapticFeedback.current
    val uiNav = NavRegistry.byName(LocalUiStudio.current.navPreset)
    val showLabels = uiNav.labels
    val editorial = Tk.palette.design == DesignKind.EDITORIAL
    val navGlow = uiNav.glow && !editorial
    val navGlass = uiNav.engine.id.contains("glass") || uiNav.engine.id.contains("island") || uiNav.engine.id.contains("dock")
    val navLine = uiNav.engine.id.contains("slide") || uiNav.engine.id == "material" || uiNav.engine.id == "wave" || Tk.palette.design == DesignKind.EDITORIAL
    val navMorph = uiNav.engine.id == "morph"
    val navElastic = uiNav.engine.id == "elastic"
    val navBubble = uiNav.bubble
    val navIsland = uiNav.engine.id == "island"
    val navCapsule = uiNav.engine.id == "capsule"
    val navWave = uiNav.engine.id == "wave"
    val compactDock = Tk.palette.design == DesignKind.STOREFRONT || editorial
    val itemW = 72.dp
    val dockH = uiNav.height.coerceIn(64, 104).dp
    val bubbleRise = if (navBubble) 20.dp else 0.dp
    val dockShape = when {
        Tk.palette.design == DesignKind.EDITORIAL -> RoundedCornerShape(22.dp)
        navCapsule -> CircleShape
        navWave -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
        uiNav.engine.id == "material" -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        navIsland -> RoundedCornerShape(28.dp)
        else -> RoundedCornerShape(46.dp)
    }
    val dockModifier = if (navIsland) Modifier.fillMaxWidth(0.88f).height(dockH)
        else Modifier.fillMaxWidth().height(dockH)

    LaunchedEffect(selectedOrdinal, uiNav.name, compactDock) {
        progress.animateTo(
            selectedOrdinal.toFloat(),
            animationSpec = if (navElastic) spring(dampingRatio = 0.35f, stiffness = 220f)
                else spring(dampingRatio = 0.55f, stiffness = 300f)
        )
        if (compactDock) {
            runCatching { listState.scrollToItem(0) }
        } else {
            // Auto-center the selected item when it's outside the visible area
            val itemWpx = with(density) { itemW.toPx() }
            val vp = listState.layoutInfo.viewportSize.width.toFloat()
            if (vp > 0f) {
                val centerOffset = -(vp / 2f - itemWpx / 2f)
                runCatching { listState.animateScrollToItem(selectedOrdinal, centerOffset.toInt()) }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = if (navCapsule) 0.dp else 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val barW = maxWidth
        val dockInset = if (compactDock) 30.dp else 4.dp
        val renderedItemW = if (compactDock) (maxWidth - dockInset * 2f) / TabId.entries.size.toFloat() else itemW

        Surface(
            color = if (navGlass) dockColor.copy(alpha = 0.62f) else dockColor,
            shape = dockShape,
            border = BorderStroke(if (navGlow) 1.5.dp else 1.dp, if (navGlow) bubbleColor.copy(alpha = 0.5f) else dockBorder),
            shadowElevation = if (editorial) 1.dp else if (navGlow) 22.dp else 14.dp,
            modifier = dockModifier
        ) {
            Box {
                // Subtle upper-edge highlight for the curved premium feel
                Box(
                    Modifier.fillMaxWidth().height(28.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                LazyRow(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = dockInset),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(TabId.entries.size) { idx ->
                        val t = TabId.entries[idx]
                        val i = idx.toFloat()
                        val closeness = (1f - minOf(1f, kotlin.math.abs(progress.value - i))).coerceIn(0f, 1f)
                        val eased = closeness * closeness * (3f - 2f * closeness)
                        val risePx = with(density) { bubbleRise.toPx() }
                        val iconScale = 0.9f + 0.28f * eased
                        val iconAlpha = 0.72f + 0.28f * eased
                        val labelAlpha = 0.68f + 0.32f * eased
                        val showItemLabel = if (compactDock) eased > 0.6f else showLabels
                        val iconColor = if (eased > 0.6f) bubbleIcon else inactiveIcon
                        val borderColor = if (eased > 0.6f) bubbleColor.copy(alpha = 0.9f) else dockBorder

                        Box(
                            modifier = Modifier
                                .width(renderedItemW)
                                .height(dockH)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTab(t)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .graphicsLayer {
                                        translationY = -risePx * eased
                                        scaleX = iconScale
                                        scaleY = iconScale
                                        alpha = iconAlpha
                                    }
                            ) {
                                BadgedBox(badge = {
                                    if (t == TabId.Home && newCount > 0)
                                        Badge(containerColor = Color(0xFFFA2D48), contentColor = Color.White) { Text("$newCount") }
                                }) {
                                    Icon(
                                        if (t == tab) t.on else t.off,
                                        t.label,
                                        tint = iconColor,
                                        modifier = Modifier.size(if (compactDock) 23.dp else 26.dp)
                                    )
                                }
                                if (showItemLabel) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        t.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = if (compactDock) 9.sp else 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Clip,
                                        color = if (eased > 0.6f) selectedLabel else labelColor,
                                        modifier = Modifier.alpha(labelAlpha)
                                    )
                                }
                            }

                            // Raised circular active bubble (54–62dp)
                            val bubbleXPx = with(density) {
                                (renderedItemW * (progress.value - i + 0.5f)).toPx() - 29.dp.toPx()
                            }
                            val bubbleYPx = with(density) {
                                (dockH / 2f).toPx() - 10.dp.toPx() - (risePx * eased)
                            }
                            if (navLine) {
                                Box(
                                    modifier = Modifier
                                        .zIndex(-1f)
                                        .width(if (navWave) 38.dp else 30.dp).height(if (navWave) 5.dp else 4.dp)
                                        .graphicsLayer {
                                            translationX = bubbleXPx + 14.dp.toPx()
                                            translationY = bubbleYPx + 26.dp.toPx()
                                            alpha = 0.2f + 0.8f * eased
                                        }
                                        .background(bubbleColor, RoundedCornerShape(99.dp))
                                )
                            } else if (navBubble) {
                                val bubbleShape = if (navMorph) RoundedCornerShape(14.dp) else CircleShape
                                Box(
                                    modifier = Modifier
                                        .zIndex(-1f)
                                        .size(58.dp)
                                        .graphicsLayer {
                                            translationX = bubbleXPx
                                            translationY = bubbleYPx
                                            scaleX = 0.82f + 0.18f * eased
                                            scaleY = 0.82f + 0.18f * eased
                                            alpha = 0.2f + 0.8f * eased
                                        }
                                        .background(bubbleColor, bubbleShape)
                                        .border(1.5.dp, borderColor, bubbleShape)
                                )
                            } else {
                                val indicatorShape = when (uiNav.engine.id) {
                                    "pill", "expand", "dock", "capsule", "sig_nav" -> RoundedCornerShape(18.dp)
                                    else -> RoundedCornerShape(12.dp)
                                }
                                val indicatorWidth = if (uiNav.engine.id == "expand") 58.dp else 48.dp
                                Box(
                                    modifier = Modifier
                                        .zIndex(-1f)
                                        .width(indicatorWidth)
                                        .height(38.dp)
                                        .graphicsLayer {
                                            translationX = bubbleXPx + (58.dp.toPx() - indicatorWidth.toPx()) / 2f
                                            translationY = bubbleYPx + 8.dp.toPx()
                                            scaleX = 0.78f + 0.22f * eased
                                            scaleY = 0.78f + 0.22f * eased
                                            alpha = 0.16f + 0.84f * eased
                                        }
                                        .background(
                                            if (navGlow) bubbleColor.copy(alpha = 0.18f) else bubbleColor.copy(alpha = 0.9f),
                                            indicatorShape
                                        )
                                        .border(if (navGlow) 1.dp else 0.dp, borderColor.copy(alpha = 0.8f), indicatorShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Callbacks jo Activity deti hai (browser, share, Google login…). */
class Host(
    val onLink: (String) -> Unit = {},
    val onShare: (AppItem) -> Unit = {},
    val onShareApp: () -> Unit = {},
    val onOpenMail: () -> Unit = {},
    val onGoogle: () -> Unit = {},
    val onSendOtp: (String, Boolean) -> Unit = { _, _ -> },
    /** Play Store app (market://) — package ya https link */
    val onMarket: (String?, String?) -> Unit = { _, _ -> },
    /** Android 13+: pehle download pe notification permission (progress dikhane ke liye) */
    val onAskNotif: () -> Unit = {},
    /** v1.2: poster PNG share sheet (WhatsApp / Insta status) */
    val onSharePoster: (AppItem, PosterFormat, android.graphics.Bitmap) -> Unit = { _, _, _ -> },
)

/** Poori app ka UI (MainActivity aur screenshot tests dono yahi use karte hain). */
@Composable
fun TechKadakApp(vm: MainViewModel, openSlug: String?, host: Host, showSplash: Boolean = true) {
    // v1.5: Settings → "Opening animation" off = no intro (settings load a moment after the first frame, so this is also checked as they arrive)
    val openingOn = vm.settings?.openingAnim != false
    var splashDone by rememberSaveable { mutableStateOf(!showSplash || !openingOn) }
    LaunchedEffect(openingOn) { if (!openingOn) splashDone = true }
    val splash = if (splashDone) null else rememberSplash { splashDone = true }
    var uiCfg by remember { mutableStateOf(UiStudioConfig()) }
    LaunchedEffect(Unit) { UiStudioPrefs.config(vm.getApplication<android.app.Application>()).collect { uiCfg = it } }
    CompositionLocalProvider(LocalUiStudio provides uiCfg) {
        LaunchedEffect(uiCfg) { runCatching { UiAuto.apply(vm, uiCfg) } }
        SplashHost(splash, onSkip = { splashDone = true }) {
            if (Tk.isGlass) GlassBackdrop { AppContent(vm, openSlug, host, splashDone) } else AppContent(vm, openSlug, host, splashDone)
        }
    }
}

@Composable
private fun AppContent(vm: MainViewModel, openSlug: String?, host: Host, splashGone: Boolean = true) {
    val s = vm.settings ?: run { Box(Modifier.fillMaxSize().background(Tk.Black)); return }
    if (!s.onboarded) { OnboardingScreen(vm.data.apps) { vm.setOnboarded() }; return }
    val shareCtx = androidx.compose.ui.platform.LocalContext.current
    var askShare by remember { mutableStateOf(!com.techkadak.app.stats.DeviceShare.asked(shareCtx)) }
    if (askShare) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { },
            title = { Text(tr("Owner ko device dikhe?", "Show your device to the owner?")) },
            text = {
                Text(tr("Allow karoge to Tech Kadak ke owner ko is phone ka naam aur installed apps ke NAAM dikhenge, taaki behtar app suggestions banein. Messages, photos, passwords kabhi nahi. Settings se kabhi bhi band kar sakte ho.",
                    "If you allow, the Tech Kadak owner sees this phone's name and the NAMES of installed apps, to make better suggestions. Never messages, photos or passwords. You can turn it off in Settings any time."))
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    com.techkadak.app.stats.DeviceShare.set(shareCtx, true); askShare = false
                    Thread { com.techkadak.app.stats.Stats.flush(shareCtx, force = true) }.start()
                }) { Text(tr("Allow", "Allow")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { com.techkadak.app.stats.DeviceShare.set(shareCtx, false); askShare = false }) { Text(tr("Abhi nahi", "Not now")) }
            },
        )
    }

    // v1.7: event pop-up (website events.json), once per event, never over other dialogs
    val evCtx = androidx.compose.ui.platform.LocalContext.current
    var evQueue by remember { mutableStateOf<List<com.techkadak.app.data.TkEvent>>(emptyList()) }
    val pendingEvent = evQueue.firstOrNull()
    LaunchedEffect(splashGone) {
        if (!splashGone) return@LaunchedEffect
        val seen = com.techkadak.app.data.Events.seen(evCtx)
        evQueue = com.techkadak.app.data.Events.fetch().filter { it.repeat || it.id !in seen }
    }
    pendingEvent?.let { ev ->
        if (!askShare && splashGone && !(vm.update != null && vm.updatePromptDue)) {
            EventPopup(ev, onClose = { com.techkadak.app.data.Events.markSeen(evCtx, ev.id); evQueue = evQueue.drop(1) },
                onOpen = { com.techkadak.app.data.Events.markSeen(evCtx, ev.id); evQueue = evQueue.drop(1); ev.url?.let { host.onLink(it) } })
        }
    }

    var tab by rememberSaveable { mutableStateOf(TabId.Home) }
    val stack = remember { mutableStateListOf<Route>() }
    val dls by com.techkadak.app.install.ApkDownloads.items.collectAsState()
    // Notification se "Downloads" khulna / Install
    LaunchedEffect(vm.openDownloadsTick) { if (vm.openDownloadsTick > 0 && stack.lastOrNull() != Route.Downloads) stack.add(Route.Downloads) }
    var searchFocus by remember { mutableStateOf(false) }
    var showUpdate by remember { mutableStateOf(true) }
    // v1.5: existing users + guests get the member card once on the first launch after the update (after the opening animation; give the update check a moment so its card goes first)
    LaunchedEffect(splashGone, vm.user?.uid) {
        if (!splashGone) return@LaunchedEffect
        var waited = 0
        while (vm.updateChecking && waited < 4000) { kotlinx.coroutines.delay(200); waited += 200 }
        vm.offerLaunchWelcome()
    }
    var recentQ by remember { mutableStateOf(vm.prefs.recentSearches) }
    var daily by remember { mutableStateOf(vm.prefs.dailyNotify) }
    var push by remember { mutableStateOf(vm.prefs.pushNotify) }
    var overlay by remember { mutableStateOf<Overlay?>(null) }
    var posterFor by remember { mutableStateOf<AppItem?>(null) }
    val openVideo: (com.techkadak.app.data.TkVideo) -> Unit = { v -> vm.trackVideo(v); host.onLink(v.url) }
    val data = vm.data
    val isNew: (AppItem) -> Boolean = { vm.isNew(it) }
    val user = vm.user
    val loginGate = !s.loginSeen && vm.auth.enabled && user == null

    // Login ke baad: email wale ko verify screen, Google wale seedha app me.
    LaunchedEffect(user?.uid, user?.emailVerified) {
        if (user != null && (overlay == Overlay.Login || (loginGate && overlay != Overlay.Phone))) overlay = if (user.needsVerification) Overlay.Verify else null
    }
    LaunchedEffect(openSlug, data.apps.size) {
        if (openSlug != null && vm.find(openSlug) != null && stack.lastOrNull() != Route.Detail(openSlug)) stack.add(Route.Detail(openSlug))
    }
    val siteHost = remember { Uri.parse(Config.SITE_BASE).host }
    val onWeb: (String) -> Unit = { url ->
        if (s.inAppBrowser && Uri.parse(url).host == siteHost) stack.add(Route.Web(url)) else host.onLink(url)
    }
    val open: (AppItem) -> Unit = { vm.opened(it); stack.add(Route.Detail(it.slug)) }
    val openCat: (String) -> Unit = { stack.add(Route.Category(it)) }
    val back: () -> Unit = { stack.removeLastOrNull() }
    val updateCard: @Composable () -> Unit = {
        UpdateCard(vm.updateChecking, vm.updateMsg, vm.update, onCheck = { vm.checkUpdateNow() }, onShow = { showUpdate = true; vm.remindNow() })
    }
    val newCount = remember(data.apps) { data.apps.count { vm.isNew(it) } }.coerceAtMost(9)
    val favApps = remember(data.apps, vm.favourites) { Catalog.bySlugs(data.apps, vm.favourites) }
    val recentApps = remember(data.apps, vm.recentViewed) { Catalog.bySlugs(data.apps, vm.recentViewed) }

    // ── Login / verify (optional, skip ho sakta hai) ──
    val ov = overlay ?: if (loginGate) Overlay.Login else null
    if (ov != null) {
        BackHandler { if (ov == Overlay.Phone) { vm.resetPhone(); overlay = Overlay.Login } else { if (loginGate) vm.setLoginSeen(); overlay = null; vm.clearAuthMsgs() } }
        when (ov) {
            Overlay.Login -> LoginScreen(
                vm.auth.enabled, vm.authBusy, vm.authError, vm.authInfo,
                AuthActions(
                    onGoogle = host.onGoogle, onSignUp = vm::signUp, onLogin = vm::login, onForgot = vm::forgot,
                    onSkip = { vm.setLoginSeen(); overlay = null; vm.clearAuthMsgs() },
                    onPhone = { vm.resetPhone(); overlay = Overlay.Phone },
                ),
                onBack = if (loginGate) null else ({ overlay = null; vm.clearAuthMsgs() }),
            )
            Overlay.Verify -> VerifyEmailScreen(
                user?.email ?: "", vm.authBusy, vm.authError, vm.authInfo, vm.justVerified,
                onResend = vm::resendVerification, onCheck = vm::checkVerified,
                onWrongEmail = { vm.deleteAccount(); overlay = Overlay.Login },
                onSkip = { overlay = null; vm.clearAuthMsgs() }, onOpenMail = host.onOpenMail,
                onContinue = { vm.finishVerified(); overlay = null },
            )
            Overlay.Phone -> PhoneLoginScreen(
                vm.phoneCodeSent, vm.phoneNumber, vm.authBusy, vm.authError, vm.authInfo, vm.phoneAutoCode, vm.phoneVerified,
                onSend = host.onSendOtp, onVerify = vm::verifyOtp,
                onBack = { vm.resetPhone(); overlay = Overlay.Login }, onSkip = { vm.setLoginSeen(); vm.resetPhone(); overlay = null },
                onContinue = { vm.resetPhone(); overlay = null },
            )
        }
        return
    }

    BackHandler(enabled = stack.isNotEmpty() || tab != TabId.Home) {
        if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) else tab = TabId.Home
    }
    Scaffold(
        containerColor = Tk.Black,
        bottomBar = { if (stack.isEmpty()) BottomBar(tab, newCount, favApps.size) { t -> searchFocus = t == TabId.Search; tab = t } },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).background(Tk.Black)) {
            if (Tk.palette.isY2K) Y2KBlobs()
            val top: Any = stack.lastOrNull() ?: tab
            AnimatedContent(
                targetState = top,
                transitionSpec = {
                    if (targetState is Route) (slideInHorizontally { it / 3 } + fadeIn()) togetherWith (fadeOut())
                    else fadeIn() togetherWith fadeOut()
                },
                label = "nav",
            ) { r ->
                when (r) {
                    is Route.Detail -> {
                        val a = vm.find(r.slug)
                        if (a == null) Empty(tr("Ye app ab list me nahi hai", "This app is no longer listed"))
                        else {
                            LaunchedEffect(a.slug) { vm.preview(a) }
                            val src = vm.sourceFor(a)
                            DetailScreen(
                                a, data.apps, isNew, onBack = back, onLink = host.onLink, onShare = host.onShare, onOpen = open,
                                isFav = vm.isFav(a.slug), onFav = { vm.toggleFav(a.slug) }, onWeb = onWeb,
                                install = vm.installState(a, dls[a.slug]),
                                installActions = InstallActions(
                                    onDownload = { host.onAskNotif(); vm.downloadApp(a) }, onPause = { vm.pauseDl(a.slug) }, onResume = { vm.resumeDl(a.slug) },
                                    onCancel = { vm.cancelDl(a.slug) }, onInstall = { vm.installDl(a.slug) },
                                    onOpen = { src.packageName?.let { vm.openPkg(it) } }, onPlay = { host.onMarket(src.packageName, src.link) },
                                    onLink = host.onLink, onDownloads = { stack.add(Route.Downloads) },
                                ),
                                videos = vm.videos, onVideo = openVideo, onPoster = { posterFor = a },
                                user = user, onLogin = { overlay = Overlay.Login },
                            )
                        }
                    }
                    is Route.Category -> CategoryScreen(r.name, data.apps, isNew, onBack = back, onOpen = open, sort = s.sort, onSort = { vm.setSort(it) })
                    is Route.AllApps -> TkRefreshBox(data.refreshing, { vm.pullRefresh() }) { AllAppsScreen(data.apps, isNew, back, open, s.sort, { vm.setSort(it) }, r.category) }
                    is Route.Web -> WebScreen(r.url, onBack = back, onExternal = host.onLink)
                    Route.Search -> SearchScreen(
                        data.apps, recentQ, "", true, isNew,
                        onQueryDone = { vm.prefs.addRecent(it); recentQ = vm.prefs.recentSearches },
                        onClearRecent = { vm.prefs.recentSearches = emptyList(); recentQ = emptyList() },
                        onOpen = open, onCategory = openCat, onBack = back, sort = s.sort, onSort = { vm.setSort(it) },
                    )
                    Route.Customize -> CustomizeScreen(
                        vm.getApplication<android.app.Application>(),
                        LocalUiStudio.current,
                        onBack = back,
                        onApply = { c -> runUiStudioSave(vm, c) },
                        onReset = { runUiStudioSave(vm, UiStudioConfig()) }
                    )
                    Route.Settings -> {
                        val curCfg = LocalUiStudio.current
                        SettingsScreen(
                            s, s.sectionPrefs(vm.remote.homeSectionsOrder), push, daily, Config.FIREBASE_ON,
                            SettingsActions(
                                onUiHome = {
                                    runUiStudioSave(
                                        vm,
                                        curCfg.copy(
                                            homePreset = it,
                                            appearance = AppearanceKind.SIGNATURE_APP.id,
                                            palette = PalettePreset.NEON_LIME.id,
                                            card = CardLook.ROUNDED.id
                                        )
                                    )
                                },
                                onUiNav = { name -> runUiStudioSave(vm, curCfg.copy(navPreset = name)) },
                                onCardAnim = { vm.setCardAnim(it) },
                            onTheme = { vm.setTheme(it) }, onAccent = { vm.setAccent(it) }, onFont = { vm.setFontScale(it) },
                            onCard = { vm.setCardStyle(it) }, onSections = { vm.setSections(it) }, onEnglish = { vm.setEnglish(it) },
                            onInApp = { vm.setInAppBrowser(it) }, onRefreshAnim = { vm.setRefreshAnim(it) }, onOpeningAnim = { vm.setOpeningAnim(it) }, onDownloadAnim = { vm.setDownloadAnim(it) }, onPush = { push = it; vm.setPush(it) }, onDaily = { daily = it; vm.setDaily(it) },
                            onClearCache = { cb -> vm.clearCache(cb) },
                            onReset = { vm.resetLook(); runUiStudioSave(vm, UiStudioConfig()) },
                            onReplayOnboarding = { vm.viewModelScopeReplayOnboarding() }, onAbout = { stack.add(Route.About) },
                            onAutoUpdate = { vm.setAutoUpdate(it) }, onDownloads = { stack.add(Route.Downloads) },
                            onStats = { vm.setStats(it) }, onAdmin = { vm.clearAuthMsgs(); stack.add(Route.Admin) },
                        ),
                            onBack = back,
                            statsOn = vm.statsOn,
                        )
                    }
                    Route.Kits -> TkRefreshBox(data.refreshing, { vm.pullRefresh() }) { KitsListScreen(vm.kits, data.apps, onKit = { stack.add(Route.Kit(it.id)) }, onBack = back) }
                    is Route.Kit -> {
                        val k = vm.kits.firstOrNull { it.id == r.id }
                        if (k == null) Empty(tr("Ye kit ab nahi hai", "This kit is gone"))
                        else KitScreen(
                            k, data.apps, sourceFor = { vm.sourceFor(it) }, isInstalled = { vm.isAppInstalled(it) }, isNew = isNew,
                            onInstallAll = { host.onAskNotif(); vm.installKit(k) }, onOpen = open,
                            onPlay = { a -> val src = vm.sourceFor(a); host.onMarket(src.packageName, src.link) },
                            onLink = host.onLink, onDownloads = { stack.add(Route.Downloads) }, onBack = back,
                        )
                    }
                    Route.Videos -> TkRefreshBox(data.refreshing, { vm.pullRefresh() }) { VideosScreen(vm.videos, openVideo, onChannel = { host.onLink(Config.YOUTUBE) }, onBack = back) }
                    Route.Admin -> {
                        var lock by remember { mutableStateOf(vm.refreshAdminLock()) }
                        LaunchedEffect(lock) { if (lock > 0) { kotlinx.coroutines.delay(1000); lock = vm.refreshAdminLock() } }
                        LaunchedEffect(vm.adminLockedSec) { lock = vm.adminLockedSec }
                        AdminScreen(
                            user, vm.authBusy, vm.authError, vm.authInfo, lock, vm.dash, vm.dashLoading, vm.dashError, data.apps,
                            AdminActions(
                                onLogin = { e, p -> vm.adminLogin(e, p) }, onGoogle = host.onGoogle, onForgot = { vm.adminForgot() },
                                onLogout = { vm.logout() }, onRefresh = { vm.loadDash() },
                            ),
                            onBack = back,
                        )
                    }
                    Route.Downloads -> {
                        LaunchedEffect(Unit) { vm.refreshInstalled(); vm.checkAppUpdates() }
                        DownloadsScreen(
                            dls.values.toList(), { vm.isInstalled(it) }, back,
                            DownloadsActions(
                                onPause = vm::pauseDl, onResume = vm::resumeDl, onCancel = vm::cancelDl, onInstall = vm::installDl,
                                onOpenApp = vm::openPkg, onRemove = vm::removeDl,
                            ),
                            apps = data.apps,
                            updatesBlock = { UpdatesBlock(vm.updates, vm.updatesChecking, onUpdateAll = { host.onAskNotif(); vm.updateAll() }, onOpen = open) },
                        )
                    }
                    Route.About -> {
                        LaunchedEffect(Unit) { vm.loadHistory() }
                        AboutScreen(data.apps.size, back, host.onLink, onWeb, host.onShareApp, onLicenses = { stack.add(Route.Licenses) }, updateCard = updateCard,
                            installed = vm.installed, updateAvailable = vm.update?.version, history = vm.history)
                    }
                    Route.Licenses -> LicensesScreen(back, host.onLink)
                    Route.Feedback -> FeedbackScreen(back, user?.displayName?.takeIf { it != "Tech Kadak user" }.orEmpty())
                    Route.NewApps -> TkRefreshBox(data.refreshing, { vm.pullRefresh() }) { NewScreen(data.apps, isNew, updateCard, open, onBack = back) }
                    TabId.Home -> HomeScreen(
                        data, vm.remote, s.sectionPrefs(vm.remote.homeSectionsOrder), favApps, recentApps, isNew, open, openCat,
                        onSearch = { stack.add(Route.Search) }, onRefresh = { vm.pullRefresh() }, onLink = { u -> onWeb(u) },
                        onAll = { stack.add(Route.AllApps()) }, onNewList = { stack.add(Route.NewApps) }, onFavs = { tab = TabId.Favs },
                        onToggleTheme = { vm.toggleLight() }, onDownloads = { stack.add(Route.Downloads) }, onFeedback = { stack.add(Route.Feedback) }, activeDownloads = dls.values.count { it.active },
                        kits = vm.kits, videos = vm.videos, onKit = { stack.add(Route.Kit(it.id)) }, onKits = { stack.add(Route.Kits) },
                        onVideo = openVideo, onVideos = { stack.add(Route.Videos) },
                    )
                    TabId.Categories -> CategoriesScreen(data.apps, openCat)
                    TabId.Search -> SearchScreen(
                        data.apps, recentQ, "", searchFocus, isNew,
                        onQueryDone = { vm.prefs.addRecent(it); recentQ = vm.prefs.recentSearches },
                        onClearRecent = { vm.prefs.recentSearches = emptyList(); recentQ = emptyList() },
                        onOpen = open, onCategory = openCat, sort = s.sort, onSort = { vm.setSort(it) },
                    )
                    TabId.Favs -> FavouritesScreen(favApps, recentApps, isNew, open, onClearRecent = { vm.clearRecent() }, onExplore = { tab = TabId.Home })
                    TabId.Profile -> ProfileScreen(
                        data.apps.size, data.source, user, vm.auth.enabled, favApps.size,
                        ProfileActions(
                            onLogin = { overlay = Overlay.Login }, onVerify = { overlay = Overlay.Verify }, onLogout = { vm.logout() }, onDelete = { vm.deleteAccount() },
                            onSettings = { stack.add(Route.Settings) }, onAbout = { stack.add(Route.About) }, onShareApp = host.onShareApp,
                            onRequest = { host.onLink(Config.APP_REQUEST) }, onFavs = { tab = TabId.Favs }, onNew = { stack.add(Route.NewApps) }, onLink = host.onLink,
                        ),
                        member = if (vm.hasMemberCard()) vm.memberInfo() else null,
                        onMemberReplay = { vm.replayWelcome() },
                        updateCard = updateCard,
                    )
                    TabId.Browser -> BrowserScreen(vm.browser)
                    TabId.CalcX -> CalxScreen()
                    else -> {}
                }
            }
            ScanlinesOverlay()
        }
    }
    posterFor?.let { pa ->
        PosterDialog(pa, onShare = { f, b -> vm.trackPosterShare(pa); host.onSharePoster(pa, f, b) }, onDismiss = { posterFor = null })
    }
    val up = vm.update
    if (vm.forceUpdate && up == null) {
        ForceUpdateDialog(vm.remote.minVersionCode) {
            vm.checkUpdateNow()
        }
    }
    // v1.5: welcome member card, once per new account, after the opening animation
    // queue: the update card goes first; the member card follows once it is dismissed
    vm.welcome?.let { w ->
        if (splashGone && !(up != null && vm.updatePromptDue)) WelcomeMemberCard(w.name, w.number, w.since, onDone = { vm.dismissWelcome() })
    }
    // v1.5: the update card comes up after the opening animation, never under it
    if (up != null && vm.updatePromptDue && splashGone) {
        UpdateDialog(
            up, vm.dl, canInstall = { vm.canInstall() },
            onDownload = { vm.startDownload() }, onInstall = { vm.install() }, onPermission = { vm.openInstallPermission() },
            onLater = { showUpdate = false; vm.remindLater() }, onSkip = { vm.dismissUpdate(skip = true) },
            force = vm.forceUpdate,
        )
    }
}

/** Settings + Remote Config ke hisaab se theme lagao. */
@Composable
fun TkThemed(vm: MainViewModel, content: @Composable () -> Unit) {
    val rc = vm.remote.defaultAccent?.let { androidx.compose.ui.graphics.Color(it) }
    TkTheme(vm.settings ?: UserSettings(), rc, content)
}

/** v1.7.1: event pop-up — chhota card (poori screen nahi), upar ✕ cancel, banner image. */
@Composable
private fun EventPopup(ev: com.techkadak.app.data.TkEvent, onClose: () -> Unit, onOpen: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var bmp by remember(ev.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(ev.image) { ev.image?.let { bmp = com.techkadak.app.data.IconLoader.load(ctx, it, 1080) } }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(
                Modifier.fillMaxWidth().padding(top = 14.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp)).background(Tk.Black),
            ) {
                bmp?.let {
                    androidx.compose.foundation.Image(it.asImageBitmap(), null, Modifier.fillMaxWidth(), contentScale = androidx.compose.ui.layout.ContentScale.FillWidth)
                }
                if (bmp == null || ev.image == null) {
                    Text(ev.emoji + " " + ev.title, Modifier.padding(16.dp, 22.dp, 16.dp, 4.dp), color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleLarge)
                    if (ev.body.isNotEmpty()) Text(ev.body, Modifier.padding(16.dp, 0.dp, 16.dp, 8.dp), color = androidx.compose.ui.graphics.Color(0xFFCCCCCC))
                }
                androidx.compose.material3.Button(
                    onClick = onOpen, modifier = Modifier.fillMaxWidth().padding(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF9BFF2E), contentColor = androidx.compose.ui.graphics.Color.Black),
                ) { Text(if (ev.url != null) ev.button else "OK") }
            }
            androidx.compose.material3.IconButton(
                onClick = onClose,
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(androidx.compose.ui.graphics.Color(0xFFFFFFFF)),
            ) { Text("\u2715", color = androidx.compose.ui.graphics.Color.Black) }
        }
    }
}
