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
    val isGlass get() = mode == ThemeMode.GLASS
    val isRetro get() = design == DesignKind.RETRO
    val isY2K get() = design == DesignKind.Y2K
    /** Light theme me bahut halka accent padhne me nahi aata — thoda gehra kar dete hain. */
    val ink: Color = if (isLight && accent.luminance() > 0.35f) lerp(accent, Color.Black, 0.38f) else accent
    val onAccent: Color = if (ink.luminance() > 0.4f) Color(0xFF0A0A0A) else Color.White

    companion object {
        val LIME = Color(0xFF9BFF2E)
        val SKY = Color(0xFF35BDF5)
        val ORANGE = Color(0xFFFF7628)
        /** Premium themes ka apna default accent (user ne custom nahi chuna to). */
        fun defaultAccentFor(mode: ThemeMode): Color = when (mode) {
            ThemeMode.RETRO_PIXEL_ART -> ORANGE
            ThemeMode.Y2K_3D -> SKY
            ThemeMode.BITCHORD -> Color.White
            ThemeMode.BITCHORD_LIGHT -> Color.Black
            // v2.12: branded + classic dev-console default accents
            ThemeMode.SPOTIFY_GREEN -> Color(0xFF1DB954)
            ThemeMode.BLOOM_PAPER -> Color(0xFFE98BB0)
            ThemeMode.BOTANICAL_JOURNAL -> Color(0xFF78977F)
            ThemeMode.ROSE_EDITORIAL -> Color(0xFFE65B91)
            ThemeMode.MINIMAL_IVORY -> Color(0xFFA69F91)
            ThemeMode.VINTAGE_NOTEBOOK -> Color(0xFF9A715B)
            ThemeMode.FOREST_JOURNAL -> Color(0xFF405F4C)
            ThemeMode.MINT_FRESH -> Color(0xFF2E9E7B)
            ThemeMode.DISCORD_DARK -> Color(0xFF5865F2)
            ThemeMode.WHATSAPP_GREEN -> Color(0xFF25D366)
            ThemeMode.NETFLIX_RED -> Color(0xFFE50914)
            ThemeMode.YOUTUBE_DARK -> Color(0xFFFF0033)
            ThemeMode.MATRIX_GREEN -> Color(0xFF00FF41)
            ThemeMode.TWITCH_PURPLE -> Color(0xFF9146FF)
            ThemeMode.INSTAGRAM_POP -> Color(0xFFE1306C)
            ThemeMode.GTA_V_STYLE -> Color(0xFFFF8C1A)
            ThemeMode.PLAYSTATION_BLUE -> Color(0xFF0D6EFD)
            ThemeMode.XBOX_GREEN -> Color(0xFF107C10)
            ThemeMode.GITHUB_DARK -> Color(0xFF58A6FF)
            ThemeMode.SOLARIZED_DARK -> Color(0xFF268BD2)
            ThemeMode.SOLARIZED_LIGHT -> Color(0xFF268BD2)
            ThemeMode.NORD_DARK -> Color(0xFF88C0D0)
            ThemeMode.GRUVBOX_DARK -> Color(0xFFB8BB26)
            ThemeMode.DRACULA -> Color(0xFFBD93F9)
            ThemeMode.WINDOWS_11 -> Color(0xFF005FB8)
            else -> LIME
        }
        fun of(mode: ThemeMode, accent: Color): Palette = when (mode) {
            ThemeMode.AMOLED -> Palette(mode, accent, Color(0xFF000000), Color(0xFF0E0E0E), Color(0xFF1A1A1A), Color(0xFF282828), Color.White, Color(0xFFA3A3A3), Color(0xFF6B6B6B))
            // BitChord (Apple Music-style frosted dark): pure #000 canvas, iOS greys, white primary
            ThemeMode.BITCHORD -> Palette(
                mode, accent,
                Color(0xFF000000), Color(0xFF0D0D0F), Color(0xFF1C1C1E),
                Color(0xFF2C2C2E), Color.White, Color(0xFF8E8E93), Color(0xFF3A3A3C)
            )
            // BitChord light: crisp off-white surfaces, iOS-style muted greys
            ThemeMode.BITCHORD_LIGHT -> Palette(
                mode, accent,
                Color(0xFFFFFFFF), Color(0xFFF7F7F9), Color(0xFFF2F2F7),
                Color(0xFFE5E5EA), Color(0xFF000000), Color(0xFF6E6E73), Color(0xFFB8B8BC)
            )
            ThemeMode.DARK -> Palette(mode, accent, Color(0xFF141614), Color(0xFF1D201D), Color(0xFF272A27), Color(0xFF353935), Color.White, Color(0xFFADB2AD), Color(0xFF7A7F7A))
            ThemeMode.LIGHT -> Palette(mode, accent, Color(0xFFF5F6F1), Color(0xFFFFFFFF), Color(0xFFEAECE4), Color(0xFFD6D9CE), Color(0xFF0A0A0A), Color(0xFF52574D), Color(0xFF878C80))
            // Liquid Glass: background transparent (peeche animated wallpaper), surfaces = frosted white tint, rim = bright line
            ThemeMode.GLASS -> Palette(mode, accent, Color.Transparent, Color(0x1FFFFFFF), Color(0x2BFFFFFF), Color(0x3DFFFFFF), Color.White, Color(0xD9FFFFFF), Color(0x99FFFFFF))
            ThemeMode.GLOSSY_DARK -> look(mode, accent, 0xFF000000, 0xFF14181D, 0xFF1E242B, 0x66C0C0C0, 0xFFFFFFFF, 0xFFC0C6CC, 0xFF7F8790)
            ThemeMode.IOS_LIGHT -> lookDesign(mode, accent, DesignKind.APP_STORE, 0xFFFFFFFF, 0xFFF7F7F7, 0xFFD3D3D3, 0xFFD3D3D3, 0xFF000000, 0xFF3C3C43, 0xFF8E8E93)
            ThemeMode.IOS_DARK -> look(mode, accent, 0xFF1C1C1E, 0xFF2C2C2E, 0xFF2C2C2E, 0xFF2C2C2E, 0xFFFFFFFF, 0xFF8E8E93, 0xFF636366)
            ThemeMode.MATTE_BLACK -> look(mode, accent, 0xFF000000, 0xFF36454F, 0xFF36454F, 0xFF36454F, 0xFFFFFFFF, 0xFFC8C8C8, 0xFF8A8A8A)
            ThemeMode.MATTE_WHITE -> look(mode, accent, 0xFFF7F7F2, 0xFFE5E5E5, 0xFFE5E5E5, 0xFFD0D0D0, 0xFF000000, 0xFF4A4A4A, 0xFF7A7A7A)
            ThemeMode.GLOSSY_PURPLE -> look(mode, accent, 0xFF4B0082, 0xFF3E006B, 0xFF5E1A8C, 0x88FF6EC7, 0xFFFFFFFF, 0xFFF5D0FF, 0xFFC9A6E0)
            ThemeMode.LIQUID_GLASS -> look(mode, accent, 0xFF0B1620, 0x1FF0F8FF, 0x33F0F8FF, 0x66F0F8FF, 0xFFFFFFFF, 0xD9F0F8FF, 0x99F0F8FF)
            ThemeMode.NEON_GLOW -> look(mode, accent, 0xFF000000, 0xFF0A0F12, 0x2600E5FF, 0x8800E5FF, 0xFFFFFFFF, 0xFF8FF3FF, 0xFFFF2BD6)
            ThemeMode.AURORA_GRADIENT -> look(mode, accent, 0xFF1A0B2E, 0xFF2A1248, 0x6600FFFF, 0x88FFC0CB, 0xFFFFFFFF, 0xFF00FFFF, 0xFFFFC0CB)
            ThemeMode.SUNSET_GRADIENT -> look(mode, accent, 0xFF3A0E0E, 0xFF5C1A12, 0x66FF4500, 0x88FFA500, 0xFFFFF4E8, 0xFFFFC0CB, 0xFFFF4D4D)
            ThemeMode.OCEAN_BLUE -> look(mode, accent, 0xFF06224A, 0xFF0B3D91, 0xFF0E4F9F, 0x6600FFFF, 0xFFFFFFFF, 0xFF9FEFFF, 0xFF00FFFF)
            ThemeMode.FOREST_GREEN -> look(mode, accent, 0xFF013220, 0xFF0C4A2E, 0xFF1F6B45, 0x9998FF98, 0xFFF5F5DC, 0xFFF5F5DC, 0xFF98FF98)
            ThemeMode.ROYAL_GOLD -> look(mode, accent, 0xFF000000, 0xFF1A1608, 0xFF2A2410, 0xFFD4AF37, 0xFFFFFDD0, 0xFFD4AF37, 0xFF9C8145)
            ThemeMode.ROSE_PASTEL -> look(mode, accent, 0xFFFFFFFF, 0xFFFFF0F5, 0xFFE6E6FA, 0xFFC8B6E2, 0xFF000000, 0xFF5B4B63, 0xFF8E7D96)
            ThemeMode.MINT_FRESH -> lookDesign(mode, accent, DesignKind.STOREFRONT, 0xFFF3FBF7, 0xFFFFFFFF, 0xFFE3F3EB, 0xFFD0E8DC, 0xFF102B22, 0xFF49665B, 0xFF789187)
            ThemeMode.PEACH_SOFT -> look(mode, accent, 0xFFFFF5EE, 0xFFFFDAB9, 0xFFFFDAB9, 0x66FF7F50, 0xFF3A1F14, 0xFF7A4A3A, 0xFFB08070)
            ThemeMode.CYBERPUNK -> look(mode, accent, 0xFF000000, 0xFF0A0A14, 0xFF1A0A1F, 0x8800F0FF, 0xFFFFFFFF, 0xFF00F0FF, 0xFFFF10F0)
            ThemeMode.RETRO_TERMINAL -> look(mode, accent, 0xFF000000, 0xFF0A120A, 0xFF0F1F0F, 0x6639FF14, 0xFF39FF14, 0xFF2BB30F, 0xFF1E7A0C)
            ThemeMode.PAPER_INK -> look(mode, accent, 0xFFFFFDF0, 0xFFF2EEDC, 0xFFEFE9D6, 0x33000000, 0xFF000000, 0xFF333333, 0xFFFF0000)
            ThemeMode.EARTHY_NATURE -> look(mode, accent, 0xFFF5F0E1, 0xFFE8DCC4, 0xFFD9CBAE, 0x998B4513, 0xFF1F3A22, 0xFF5C4A32, 0xFF8B6B4A)
            ThemeMode.CARBON_FIBER -> look(mode, accent, 0xFF0A0A0A, 0xFF2B2B2B, 0xFF333333, 0x55C0C0C0, 0xFFFFFFFF, 0xFFC0C0C0, 0xFF808080)
            ThemeMode.MIDNIGHT_BLUE -> look(mode, accent, 0xFF0A0A3D, 0xFF00008B, 0xFF1A1A6E, 0x44F8F8FF, 0xFFF8F8FF, 0xFFB8BCD8, 0xFF7880A8)
            ThemeMode.CHERRY_RED -> look(mode, accent, 0xFF000000, 0xFF2A0000, 0xFF8B0000, 0x44FFFFFF, 0xFFFFFFFF, 0xFFFFD6D6, 0xFF9E5B5B)
            ThemeMode.LAVENDER_DREAM -> look(mode, accent, 0xFFFFF8FF, 0xFFE6E6FA, 0xFFC8A2C8, 0xFFC8A2C8, 0xFF2E1A3A, 0xFF5E4A6B, 0xFF8E7AA0)
            ThemeMode.MONOCHROME -> look(mode, accent, 0xFF000000, 0xFF1A1A1A, 0xFF2E2E2E, 0x66808080, 0xFFFFFFFF, 0xFFBFBFBF, 0xFF808080)
            ThemeMode.HIGH_CONTRAST -> look(mode, accent, 0xFF000000, 0xFF111111, 0xFF1A1A1A, 0xFFFFD400, 0xFFFFFFFF, 0xFFFFD400, 0xFFFFD400)
            ThemeMode.SAKURA_PINK -> look(mode, accent, 0xFFFFFFFF, 0xFFFFE4EC, 0xFFFFB7C5, 0x66DE3163, 0xFF3A0F1E, 0xFF6B3A4B, 0xFFA0687A)
            ThemeMode.ARCTIC_FROST -> look(mode, accent, 0xFFF0F8FF, 0xFFFFFFFF, 0xFFC0C0C0, 0xFFC0C0C0, 0xFF0B1F2E, 0xFF3E5566, 0xFF7D93A3)
            ThemeMode.COFFEE_BROWN -> look(mode, accent, 0xFF1C1210, 0xFF2E1E16, 0xFF4A3228, 0x55FFFDD0, 0xFFFFFDD0, 0xFFD8C3A5, 0xFF8C6A4F)
            ThemeMode.EMERALD_LUXE -> look(mode, accent, 0xFF02140D, 0xFF0B2E20, 0x3350C878, 0x88D4AF37, 0xFFFFFFFF, 0xFFD4AF37, 0xFF50C878)
            ThemeMode.NOTHING_OS -> look(mode, accent, 0xFF000000, 0xFF0D0D0D, 0xFF171717, 0xFF232323, 0xFFFFFFFF, 0xFF8A8A8A, 0xFF555555)
            ThemeMode.RETRO_ARCADE -> look(mode, accent, 0xFF120A2E, 0xFF1D1245, 0xFF2A1A5E, 0x66FFD700, 0xFFF5F0FF, 0xFFBFA8F0, 0xFF7A68B8)
            ThemeMode.RAINBOW -> look(mode, accent, 0xFFFFFDF7, 0xFFF5F0FF, 0xFFEAF7FF, 0xFFFFD6E7, 0xFF1A1033, 0xFF6E5C8A, 0xFF9A8FB0)
            ThemeMode.PAPER_CUT -> look(mode, accent, 0xFFFBF6E9, 0xFFF3EAD3, 0xFFE9DCBE, 0xFFC9B98F, 0xFF4A3B2A, 0xFF7A6A52, 0xFFA39074)
            ThemeMode.GLOSSY_LIGHT -> look(mode, accent, 0xFFFFFFFF, 0xFFF2F4F8, 0xFFE4E9F0, 0xFFC9D2DE, 0xFF0B0E14, 0xFF4E5663, 0xFF8B93A1)
            ThemeMode.TOKYO_NIGHT -> look(mode, accent, 0xFF1A1B26, 0xFF24283B, 0xFF2F354D, 0xFF3B4261, 0xFFC0CAF5, 0xFF7A82AA, 0xFF565F89)
            ThemeMode.SYNTHWAVE -> look(mode, accent, 0xFF1B0E2E, 0xFF2A1448, 0xFF3A1F60, 0xFFFF6EC7, 0xFFF0E6FF, 0xFFC9A6E0, 0xFF8E6BA8)
            ThemeMode.CANDY_POP -> look(mode, accent, 0xFFFFF6FA, 0xFFFFE9F3, 0xFFFFD6EA, 0xFFFFB1D9, 0xFF3D1226, 0xFF8A4A66, 0xFFB57A96)
            ThemeMode.VOLCANO_RED -> look(mode, accent, 0xFF1A0A08, 0xFF2E120D, 0xFF431B13, 0xFFFF6B4A, 0xFFFFE8DC, 0xFFD8A79A, 0xFF96685C)
            ThemeMode.GOLD_RUSH -> look(mode, accent, 0xFF0C0B09, 0xFF1C1812, 0xFF2A241A, 0xFFD4AF37, 0xFFFFF7DC, 0xFFCBB98A, 0xFF8F7F55)
            // ── v1.10 Premium themes ──
            ThemeMode.RETRO_PIXEL_ART -> lookDesign(mode, accent, DesignKind.RETRO, 0xFF080B2B, 0xFF1A1F55, 0xFF35216D, 0xFFFF7628, 0xFFF5E6C5, 0xFFB9A9D9, 0xFF8E7FC0)
            ThemeMode.Y2K_3D -> lookDesign(mode, accent, DesignKind.Y2K, 0xFF11121A, 0xFF1B1D2A, 0xFF282B3E, 0xFF884CFF, 0xFFF5F7FF, 0xFFC7B5FF, 0xFF7E84A8)
            // ── v2.12: branded + classic dev-console looks ──
            ThemeMode.SPOTIFY_GREEN -> lookDesign(mode, accent, DesignKind.SPOTIFY, 0xFF121212, 0xFF181818, 0xFF242424, 0xFF333333, 0xFFFFFFFF, 0xFFB3B3B3, 0xFF7A7A7A)
            ThemeMode.DISCORD_DARK -> look(mode, accent, 0xFF1E1F22, 0xFF2B2D31, 0xFF313338, 0xFF404249, 0xFFF2F3F5, 0xFF949BA4, 0xFF6D7278)
            ThemeMode.WHATSAPP_GREEN -> look(mode, accent, 0xFF111B21, 0xFF1F2C33, 0xFF2A3942, 0xFF3D4F5A, 0xFFE9EDEF, 0xFF8696A0, 0xFF667781)
            ThemeMode.NETFLIX_RED -> lookDesign(mode, accent, DesignKind.NETFLIX, 0xFF141414, 0xFF1F1F1F, 0xFF2A2A2A, 0xFF3A3A3A, 0xFFFFFFFF, 0xFFA8A8A8, 0xFF6D6D6D)
            ThemeMode.YOUTUBE_DARK -> lookDesign(mode, accent, DesignKind.YOUTUBE, 0xFF0F0F0F, 0xFF181818, 0xFF272727, 0xFF3F3F3F, 0xFFF1F1F1, 0xFFAAAAAA, 0xFF717171)
            ThemeMode.MATRIX_GREEN -> look(mode, accent, 0xFF000000, 0xFF0A120A, 0xFF122012, 0xFF1E3B1E, 0xFFD6FFE0, 0xFF2E7D32, 0xFF1B5E20)
            ThemeMode.TWITCH_PURPLE -> look(mode, accent, 0xFF0E0E10, 0xFF18181B, 0xFF1F1F23, 0xFF2E2E35, 0xFFEFEFF1, 0xFFADADB8, 0xFF80808D)
            ThemeMode.INSTAGRAM_POP -> look(mode, accent, 0xFF0B0B0F, 0xFF15151A, 0xFF1F1F26, 0xFF2F2F3A, 0xFFFAFAFA, 0xFFA8A8B3, 0xFF6E6E78)
            ThemeMode.GTA_V_STYLE -> look(mode, accent, 0xFF0A0A0A, 0xFF161616, 0xFF202020, 0xFF303030, 0xFFFFFFFF, 0xFFBFBFBF, 0xFF808080)
            ThemeMode.PLAYSTATION_BLUE -> look(mode, accent, 0xFF0A1526, 0xFF12203A, 0xFF1A2D4F, 0xFF24406E, 0xFFF0F4FF, 0xFF93A5C6, 0xFF60718F)
            ThemeMode.XBOX_GREEN -> look(mode, accent, 0xFF0A0A0A, 0xFF141414, 0xFF1F1F1F, 0xFF2E2E2E, 0xFFE8F5E9, 0xFF90A890, 0xFF5F735F)
            ThemeMode.GITHUB_DARK -> look(mode, accent, 0xFF0D1117, 0xFF161B22, 0xFF21262D, 0xFF30363D, 0xFFC9D1D9, 0xFF8B949E, 0xFF6E7681)
            ThemeMode.SOLARIZED_DARK -> look(mode, accent, 0xFF002B36, 0xFF073642, 0xFF0F4A58, 0xFF27535E, 0xFF93A1A1, 0xFF657B83, 0xFF4A5C66)
            ThemeMode.SOLARIZED_LIGHT -> look(mode, accent, 0xFFFDF6E3, 0xFFEEE8D5, 0xFFE0D9C4, 0xFFB7AC91, 0xFF073642, 0xFF657B83, 0xFF839496)
            ThemeMode.NORD_DARK -> look(mode, accent, 0xFF2E3440, 0xFF3B4252, 0xFF434C5E, 0xFF4C566A, 0xFFECEFF4, 0xFFD8DEE9, 0xFF9AA4B8)
            ThemeMode.GRUVBOX_DARK -> look(mode, accent, 0xFF282828, 0xFF3C3836, 0xFF504945, 0xFF665C54, 0xFFEBDBB2, 0xFFA89984, 0xFF7C6F64)
            ThemeMode.DRACULA -> look(mode, accent, 0xFF282A36, 0xFF343746, 0xFF3E4150, 0xFF4A4D5E, 0xFFF8F8F2, 0xFF8E93A5, 0xFF6A6E80)
            ThemeMode.WINDOWS_11 -> look(mode, accent, 0xFFF3F3F3, 0xFFFFFFFF, 0xFFE5E5E5, 0xFFCCCCCC, 0xFF1B1B1B, 0xFF707070, 0xFF9E9E9E)
            ThemeMode.BLOOM_PAPER -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFF5F0E6, 0xFFFAF7EF, 0xFFFFFDF7, 0xFFDED6C8, 0xFF242323, 0xFF756F64, 0xFFA69F91)
            ThemeMode.BOTANICAL_JOURNAL -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFF3F0E6, 0xFFFAF7EF, 0xFFE9EEE4, 0xFFD8D9C9, 0xFF242323, 0xFF657465, 0xFF9B9A88)
            ThemeMode.ROSE_EDITORIAL -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFF7EFE9, 0xFFFCF7F0, 0xFFF8E4E8, 0xFFE5D5CE, 0xFF242323, 0xFF786F69, 0xFFA69F91)
            ThemeMode.MINIMAL_IVORY -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFFAF7EF, 0xFFFFFDF7, 0xFFF1EEE5, 0xFFE4DED2, 0xFF242323, 0xFF77736B, 0xFFA69F91)
            ThemeMode.VINTAGE_NOTEBOOK -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFF0E8D8, 0xFFF8F1E3, 0xFFEAE0CE, 0xFFD5C8B4, 0xFF302923, 0xFF766B5E, 0xFFA69A88)
            ThemeMode.FOREST_JOURNAL -> lookDesign(mode, accent, DesignKind.EDITORIAL, 0xFFEBF0E8, 0xFFF5F3E8, 0xFFE0E8DC, 0xFFCED8C9, 0xFF242923, 0xFF647367, 0xFF8F9A8C)
        }
    }
}

/** Saare screens ye tokens use karte hain (purane naam rakhe: Black = background, White = text). */
object Tk {
    var palette by mutableStateOf(Palette.of(ThemeMode.AMOLED, Palette.LIME))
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

/** Accent presets in the same six-colour editorial family as the theme gallery. */
val AccentPresets: List<Pair<String, Long>> = listOf(
    "Bloom pink" to 0xFFE98BB0, "Botanical sage" to 0xFF78977F, "Rose" to 0xFFE65B91,
    "Ivory grey" to 0xFFA69F91, "Notebook umber" to 0xFF9A715B, "Forest" to 0xFF405F4C,
)
