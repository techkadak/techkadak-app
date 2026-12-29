package com.techkadak.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techkadak.app.R
import com.techkadak.app.data.CardStyle
import com.techkadak.app.data.ThemeMode
import com.techkadak.app.data.UserSettings

/** v1.8: 30 look theme — colours palette ke 7 slots me (bg, surface, surface2, line, text, muted, dim). */
private fun look(mode: ThemeMode, accent: Color, bg: Long, surface: Long, surface2: Long, line: Long, text: Long, muted: Long, dim: Long) =
    Palette(mode, accent, Color(bg.toInt()), Color(surface.toInt()), Color(surface2.toInt()), Color(line.toInt()), Color(text.toInt()), Color(muted.toInt()), Color(dim.toInt()))

/** v1.10: premium theme jiska apna design language hai (RETRO / Y2K). */
private fun lookDesign(mode: ThemeMode, accent: Color, design: DesignKind, bg: Long, surface: Long, surface2: Long, line: Long, text: Long, muted: Long, dim: Long) =
    Palette(mode, accent, Color(bg.toInt()), Color(surface.toInt()), Color(surface2.toInt()), Color(line.toInt()), Color(text.toInt()), Color(muted.toInt()), Color(dim.toInt()), design)

/** v1.10: premium design languages — sirf color nahi, poora look (shapes, feel, animations). */
enum class DesignKind { CLASSIC, RETRO, Y2K, SPOTIFY, YOUTUBE, APP_STORE, NETFLIX, STOREFRONT, EDITORIAL }

/** Brand ka default: LIME + BLACK + WHITE. User Settings me theme / colour badal sakta hai. */
data class Palette(
    val mode: ThemeMode,
    val accent: Color,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val dim: Color,
    val design: DesignKind = DesignKind.CLASSIC,
) {
    val isLight get() = mode.isLightLook
    val isGlass get() = mode == ThemeMode.IOS_GLASS
    val isRetro get() = design == DesignKind.RETRO
    val isY2K get() = design == DesignKind.Y2K
    /** Light theme me bahut halka accent padhne me nahi aata — thoda gehra kar dete hain. */
    val ink: Color = if (isLight && accent.luminance() > 0.35f) lerp(accent, Color.Black, 0.38f) else accent
    val onAccent: Color = if (ink.luminance() > 0.4f) Color(0xFF0A0A0A) else Color.White

    companion object {
        val LIME = Color(0xFF9BFF2E)
        val SKY = Color(0xFF35BDF5)
        val ORANGE = Color(0xFFFF7628)
        /** Har theme ka apna default accent (user ne custom nahi chuna to). */
        fun defaultAccentFor(mode: ThemeMode): Color = when (mode) {
            ThemeMode.APP_STORE_LIGHT -> Color(0xFF007AFF)
            ThemeMode.NETFLIX_DARK -> Color(0xFFE50914)
            ThemeMode.PLAY_STORE_CLEAN -> Color(0xFF01875F)
            ThemeMode.IOS_GLASS -> Color(0xFF0A84FF)
            ThemeMode.SPOTIFY_BLACK_GREEN -> Color(0xFF1ED760)
            ThemeMode.YOUTUBE_DARK -> Color(0xFFFF0033)
            ThemeMode.PRIME_VIDEO -> Color(0xFF00A8E1)
            ThemeMode.DISNEY_HOTSTAR -> Color(0xFF2D8CFF)
            ThemeMode.APPLE_MUSIC -> Color(0xFFFA2C55)
            ThemeMode.MATERIAL_YOU -> Color(0xFF6750A4)
        }
        fun of(mode: ThemeMode, accent: Color): Palette = when (mode) {
            // App Store Light: safed, badi Today card, iOS greys, neela GET pill
            ThemeMode.APP_STORE_LIGHT -> lookDesign(mode, accent, DesignKind.APP_STORE, 0xFFFFFFFF, 0xFFF7F7F9, 0xFFF2F2F7, 0xFFE5E5EA, 0xFF000000, 0xFF6E6E73, 0xFFAEAEB2)
            // Netflix Dark: kala, laal hero, poster rows
            ThemeMode.NETFLIX_DARK -> lookDesign(mode, accent, DesignKind.NETFLIX, 0xFF141414, 0xFF1F1F1F, 0xFF2A2A2A, 0xFF333333, 0xFFFFFFFF, 0xFFA8A8A8, 0xFF6D6D6D)
            // Play Store Clean: safed, search pill, chips, hara accent
            ThemeMode.PLAY_STORE_CLEAN -> lookDesign(mode, accent, DesignKind.STOREFRONT, 0xFFFFFFFF, 0xFFF8F9FA, 0xFFE8F0FE, 0xFFDADCE0, 0xFF202124, 0xFF5F6368, 0xFF9AA0A6)
            // iOS Glass: background transparent (peeche animated wallpaper), frosted surfaces
            ThemeMode.IOS_GLASS -> Palette(mode, accent, Color.Transparent, Color(0x1FFFFFFF), Color(0x2BFFFFFF), Color(0x3DFFFFFF), Color.White, Color(0xD9FFFFFF), Color(0x99FFFFFF))
            // Spotify Black-Green: kala, square cards, hara Install
            ThemeMode.SPOTIFY_BLACK_GREEN -> lookDesign(mode, accent, DesignKind.SPOTIFY, 0xFF121212, 0xFF181818, 0xFF242424, 0xFF333333, 0xFFFFFFFF, 0xFFB3B3B3, 0xFF7A7A7A)
            // YouTube Dark: bade thumbnail cards, chips
            ThemeMode.YOUTUBE_DARK -> lookDesign(mode, accent, DesignKind.YOUTUBE, 0xFF0F0F0F, 0xFF181818, 0xFF272727, 0xFF3F3F3F, 0xFFF1F1F1, 0xFFAAAAAA, 0xFF717171)
            // Prime Video: navy, hero carousel, landscape rows
            ThemeMode.PRIME_VIDEO -> look(mode, accent, 0xFF0F171E, 0xFF1A242F, 0xFF232F3E, 0xFF37475A, 0xFFFFFFFF, 0xFFA9B7C6, 0xFF6B7A8A)
            // Disney Hotstar: deep navy gradient feel, portrait poster rows
            ThemeMode.DISNEY_HOTSTAR -> look(mode, accent, 0xFF0C111B, 0xFF161E2E, 0xFF1F2A44, 0xFF2E3A56, 0xFFFFFFFF, 0xFF9FB3D9, 0xFF64769C)
            // Apple Music: safed, laal accent, badi typography
            ThemeMode.APPLE_MUSIC -> lookDesign(mode, accent, DesignKind.APP_STORE, 0xFFFFFFFF, 0xFFF7F7F9, 0xFFF2F2F7, 0xFFE5E5EA, 0xFF000000, 0xFF6E6E73, 0xFFAEAEB2)
            // Material You: pastel lavender, gol tonal cards
            ThemeMode.MATERIAL_YOU -> lookDesign(mode, accent, DesignKind.STOREFRONT, 0xFFF6F0FA, 0xFFFFFFFF, 0xFFEADDFF, 0xFFCAC4D0, 0xFF1D1B20, 0xFF49454F, 0xFF79747E)
        }
    }
}

/** Saare screens ye tokens use karte hain (purane naam rakhe: Black = background, White = text). */
object Tk {
    var palette by mutableStateOf(Palette.of(ThemeMode.APP_STORE_LIGHT, Color(0xFF007AFF)))
    var english by mutableStateOf(false)
    var cardStyle by mutableStateOf(CardStyle.GRID)
    var refreshAnim by mutableStateOf(true)
    /** v1.9: selected download animation id (DownloadAnimationType.id). */
    var downloadAnim by mutableStateOf("circular_ring")
    /** v2.13.9: KadakStore card animation + scroll speed boost (snake scroll par fast). */
    var cardAnim by mutableStateOf(com.techkadak.app.data.CardAnim.RAINBOW_SNAKE)
    var scrollBoost by mutableStateOf(0f)
    /** v1.10: active premium design language (CLASSIC / RETRO / Y2K). */
    val design get() = palette.design

    val Lime get() = palette.ink
    val LimeDeep get() = lerp(palette.ink, Color.Black, 0.22f)
    val LimeLight get() = lerp(palette.ink, Color.White, 0.25f)
    val LimeSoft get() = palette.ink.copy(alpha = if (palette.isLight) 0.14f else 0.15f)
    val LimeBorder get() = palette.ink.copy(alpha = 0.35f)
    val Glow get() = palette.ink.copy(alpha = if (palette.isLight) 0.25f else 0.40f)
    val OnLime get() = palette.onAccent
    val OnLimeMuted get() = palette.onAccent.copy(alpha = 0.7f)
    val Black get() = palette.bg
    val Surface get() = palette.surface
    val Surface2 get() = palette.surface2
    val Line get() = palette.line
    val White get() = palette.text
    val TextSoft get() = palette.text.copy(alpha = 0.82f)
    val Muted get() = palette.muted
    val Dim get() = palette.dim
    val Shimmer get() = lerp(palette.surface2, palette.text, 0.07f)
    /** Hero/featured card ka gradient start: background me thoda accent. */
    val HeroStart get() = palette.ink.copy(alpha = if (palette.isLight) 0.22f else 0.16f).compositeOver(palette.surface)
    val isLight get() = palette.isLight
    val isGlass get() = palette.isGlass
    /** Dialog / sheet ka background — glass me bhi padhne layak (almost opaque). */
    val Sheet get() = if (palette.isGlass) Color(0xF2121A14) else palette.surface
}

/** Hinglish / English: tr("Hinglish", "English"). */
fun tr(hi: String, en: String): String = if (Tk.english) en else hi

val Display = FontFamily(Font(R.font.unbounded_900, FontWeight.Black), Font(R.font.unbounded_700, FontWeight.Bold))
val Body = FontFamily(Font(R.font.dmsans_400, FontWeight.Normal), Font(R.font.dmsans_700, FontWeight.Bold))

private val type = Typography(
    headlineLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Black, fontSize = 28.sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.Black, fontSize = 22.sp, lineHeight = 27.sp),
    headlineSmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.Black, fontSize = 18.sp, lineHeight = 23.sp),
    titleLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp),
    titleMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp),
    titleSmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = Body, fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontFamily = Body, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Body, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 11.sp),
)

val LocalSettings = staticCompositionLocalOf { UserSettings() }

/** Settings ke hisaab se poora theme: colours, font size, card style, language. */
@Composable
fun TkTheme(settings: UserSettings = UserSettings(), remoteAccent: Color? = null, content: @Composable () -> Unit) {
    val accent = settings.accent?.let { Color(it) } ?: remoteAccent ?: Palette.defaultAccentFor(settings.theme)
    val p = Palette.of(settings.theme, accent)
    Tk.palette = p
    Tk.english = settings.english
    Tk.cardStyle = settings.cardStyle
    Tk.refreshAnim = settings.refreshAnim
    Tk.downloadAnim = settings.downloadAnim
    Tk.cardAnim = settings.cardAnim
    val scheme = if (p.isGlass) darkColorScheme(
        primary = p.ink, onPrimary = p.onAccent, secondary = p.ink, onSecondary = p.onAccent,
        background = Color(0xFF0B100D), onBackground = p.text, surface = Color(0xFF111813), onSurface = p.text,
        surfaceVariant = Color(0xFF1C241E), onSurfaceVariant = p.muted,
        surfaceContainer = Color(0xF2121A14), surfaceContainerHigh = Color(0xF2172019), surfaceContainerHighest = Color(0xF21C261F),
        surfaceContainerLow = Color(0xF2101612), surfaceContainerLowest = Color(0xFF0B100D),
        outline = p.line, outlineVariant = p.line,
        secondaryContainer = Tk.LimeSoft, onSecondaryContainer = p.ink,
        primaryContainer = p.ink, onPrimaryContainer = p.onAccent, error = Color(0xFFFF5A4E),
    ) else if (p.isLight) lightColorScheme(
        primary = p.ink, onPrimary = p.onAccent, secondary = p.ink, onSecondary = p.onAccent,
        background = p.bg, onBackground = p.text, surface = p.bg, onSurface = p.text,
        surfaceVariant = p.surface2, onSurfaceVariant = p.muted,
        surfaceContainer = p.surface, surfaceContainerHigh = p.surface2, surfaceContainerHighest = p.surface2,
        surfaceContainerLow = p.surface, surfaceContainerLowest = p.bg,
        outline = p.line, outlineVariant = p.line,
        secondaryContainer = Tk.LimeSoft, onSecondaryContainer = p.ink,
        primaryContainer = p.ink, onPrimaryContainer = p.onAccent, error = Color(0xFFD93025),
    ) else darkColorScheme(
        primary = p.ink, onPrimary = p.onAccent, secondary = p.ink, onSecondary = p.onAccent,
        background = p.bg, onBackground = p.text, surface = p.bg, onSurface = p.text,
        surfaceVariant = p.surface2, onSurfaceVariant = p.muted,
        surfaceContainer = p.surface, surfaceContainerHigh = p.surface2, surfaceContainerHighest = p.surface2,
        surfaceContainerLow = p.surface, surfaceContainerLowest = p.bg,
        outline = p.line, outlineVariant = p.line,
        secondaryContainer = Tk.LimeSoft, onSecondaryContainer = p.ink,
        primaryContainer = p.ink, onPrimaryContainer = p.onAccent, error = Color(0xFFFF5A4E),
    )
    val d = LocalDensity.current
    // v1.10: premium themes ka apna shapes set — retro=sharp pixels, y2k=soft glass pills.
    val shapes = when (p.design) {
        DesignKind.RETRO -> Shapes(
            extraSmall = RoundedCornerShape(2.dp), small = RoundedCornerShape(4.dp),
            medium = RoundedCornerShape(6.dp), large = RoundedCornerShape(10.dp),
            extraLarge = RoundedCornerShape(14.dp),
        )
        DesignKind.Y2K -> Shapes(
            extraSmall = RoundedCornerShape(14.dp), small = RoundedCornerShape(18.dp),
            medium = RoundedCornerShape(22.dp), large = RoundedCornerShape(26.dp),
            extraLarge = RoundedCornerShape(30.dp),
        )
        DesignKind.SPOTIFY -> Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
        DesignKind.YOUTUBE, DesignKind.NETFLIX -> Shapes(
            extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(20.dp),
        )
        DesignKind.APP_STORE -> Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
        DesignKind.STOREFRONT -> Shapes(
            extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp),
        )
        DesignKind.EDITORIAL -> Shapes(
            extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
        else -> Shapes()
    }
    val themeTypography = when (p.design) {
        DesignKind.SPOTIFY -> type.copy(
            headlineLarge = type.headlineLarge.copy(fontSize = 32.sp, lineHeight = 38.sp),
            headlineMedium = type.headlineMedium.copy(fontSize = 25.sp, lineHeight = 31.sp),
        )
        DesignKind.YOUTUBE, DesignKind.APP_STORE -> type.copy(
            headlineLarge = type.headlineLarge.copy(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 26.sp),
            headlineMedium = type.headlineMedium.copy(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 22.sp),
            headlineSmall = type.headlineSmall.copy(fontFamily = Body, fontWeight = FontWeight.Bold),
            titleLarge = type.titleLarge.copy(fontFamily = Body, fontWeight = FontWeight.Bold),
        )
        DesignKind.NETFLIX -> type.copy(
            headlineLarge = type.headlineLarge.copy(fontSize = 34.sp, lineHeight = 39.sp),
            headlineMedium = type.headlineMedium.copy(fontSize = 26.sp, lineHeight = 31.sp),
        )
        DesignKind.STOREFRONT -> type.copy(
            headlineLarge = type.headlineLarge.copy(fontFamily = Body, fontSize = 28.sp),
            headlineMedium = type.headlineMedium.copy(fontFamily = Body, fontWeight = FontWeight.Bold, fontSize = 23.sp),
        )
        DesignKind.EDITORIAL -> type.copy(
            headlineLarge = type.headlineLarge.copy(fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 35.sp),
            headlineMedium = type.headlineMedium.copy(fontFamily = FontFamily.Serif, fontSize = 24.sp, lineHeight = 29.sp),
            headlineSmall = type.headlineSmall.copy(fontFamily = FontFamily.Serif, fontSize = 20.sp, lineHeight = 25.sp),
            titleLarge = type.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
            labelSmall = type.labelSmall.copy(letterSpacing = 1.2.sp),
        )
        else -> type
    }
    CompositionLocalProvider(
        LocalDensity provides Density(d.density, d.fontScale * settings.fontScale),
        LocalSettings provides settings,
    ) {
        MaterialTheme(colorScheme = scheme, shapes = shapes, typography = themeTypography, content = content)
    }
}

/** Accent presets — naye themes ke rang. */
val AccentPresets: List<Pair<String, Long>> = listOf(
    "App Store Blue" to 0xFF007AFF, "Netflix Red" to 0xFFE50914, "Play Green" to 0xFF01875F,
    "Spotify Green" to 0xFF1ED760, "Prime Blue" to 0xFF00A8E1, "Apple Red" to 0xFFFA2C55,
    "Material Purple" to 0xFF6750A4, "Tech Kadak Lime" to 0xFF9BFF2E,
)
