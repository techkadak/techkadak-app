package com.techkadak.app.ui

import com.techkadak.app.data.CardStyle
import com.techkadak.app.data.ThemeMode
import com.techkadak.app.data.uiStudio.AppearanceKind
import com.techkadak.app.data.uiStudio.CardLook
import com.techkadak.app.data.uiStudio.MotionStyle
import com.techkadak.app.data.uiStudio.PalettePreset
import com.techkadak.app.data.uiStudio.UiStudioConfig

/**
 * Central apply pipeline: translates UI Studio config into REAL app changes.
 * v2.14.0: sirf 10 professional themes — home preset ka naam hi theme hai.
 */
object UiAuto {

    fun appearanceToTheme(id: String): ThemeMode? = when (id) {
        AppearanceKind.LIGHT_MIN.id, AppearanceKind.PASTEL.id, AppearanceKind.SOFT_SHADOW.id -> ThemeMode.APP_STORE_LIGHT
        AppearanceKind.AMOLED.id, AppearanceKind.DARK_CINE.id, AppearanceKind.MONO.id -> ThemeMode.NETFLIX_DARK
        AppearanceKind.FROSTED.id, AppearanceKind.LIQUID.id, AppearanceKind.HOLO.id, AppearanceKind.AURORA.id -> ThemeMode.IOS_GLASS
        AppearanceKind.NEON_FUT.id, AppearanceKind.CYBER_TECH.id -> ThemeMode.SPOTIFY_BLACK_GREEN
        AppearanceKind.METALLIC.id -> ThemeMode.YOUTUBE_DARK
        AppearanceKind.MATERIAL_DYN.id -> ThemeMode.MATERIAL_YOU
        else -> null
    }

    fun paletteAccent(id: String): Long? =
        PalettePreset.entries.firstOrNull { it.id == id }?.accent

    /** Har theme ka apna accent (Palette.defaultAccentFor se match). */
    fun themeAccent(homePreset: String): Long? = when (homePreset) {
        "App Store Light" -> 0xFF007AFF
        "Netflix Dark" -> 0xFFE50914
        "Play Store Clean" -> 0xFF01875F
        "iOS Glass" -> 0xFF0A84FF
        "Spotify Black-Green" -> 0xFF1ED760
        "YouTube Dark" -> 0xFFFF0033
        "Prime Video" -> 0xFF00A8E1
        "Disney Hotstar" -> 0xFF2D8CFF
        "Apple Music" -> 0xFFFA2C55
        "Material You" -> 0xFF6750A4
        else -> null
    }

    /** Home preset = poora theme. Naam ThemeMode ke naam se match karta hai. */
    fun themeMode(homePreset: String): ThemeMode =
        ThemeMode.entries.firstOrNull { it.en == homePreset } ?: ThemeMode.APP_STORE_LIGHT

    /** Theme ke hisaab se card renderer (store = list/grid, video = compact poster). */
    fun themeCardStyle(homePreset: String): CardStyle = when (homePreset) {
        "App Store Light", "Apple Music", "YouTube Dark" -> CardStyle.LIST
        "Netflix Dark", "Spotify Black-Green", "Prime Video", "Disney Hotstar" -> CardStyle.COMPACT
        else -> CardStyle.GRID
    }

    fun cardToStyle(id: String): CardStyle = when (id) {
        CardLook.SHARP.id -> CardStyle.LIST
        CardLook.GLASS.id, CardLook.FLOATING.id, CardLook.GRADIENT.id -> CardStyle.COMPACT
        else -> CardStyle.GRID
    }

    fun motionReduced(id: String): Boolean = id == MotionStyle.MINIMAL_MOTION.id

    fun motionToDownloadAnim(id: String): String = when (id) {
        MotionStyle.SPRING.id -> "circular_ring"
        MotionStyle.ELASTIC.id -> "radar_sweep"
        MotionStyle.FADE_SLIDE.id -> "gradient_bar"
        MotionStyle.LIQUID_MORPH.id -> "liquid_wave"
        MotionStyle.BOUNCE.id -> "battery_style"
        MotionStyle.GLASS_TRANSITION.id -> "morph_success"
        MotionStyle.SCALE_REVEAL.id -> "icon_fill"
        MotionStyle.PARALLAX.id -> "particle_trail"
        MotionStyle.FLUID.id -> "orbiting_particles"
        else -> "tilt_3d"
    }

    /** Applies theme/colors/cards to the real app using the ViewModel's setters. */
    fun apply(vm: MainViewModel, cfg: UiStudioConfig) {
        val mode = themeMode(cfg.homePreset)
        if (vm.settings?.theme != mode) vm.setTheme(mode)
        val accent = if (cfg.palette != PalettePreset.NEON_LIME.id) {
            paletteAccent(cfg.palette)
        } else {
            themeAccent(cfg.homePreset) ?: paletteAccent(cfg.palette)
        }
        accent?.let { if (vm.settings?.accent != it) vm.setAccent(it) }
        val style = if (cfg.card != CardLook.ROUNDED.id) cardToStyle(cfg.card) else themeCardStyle(cfg.homePreset)
        if (vm.settings?.cardStyle != style) vm.setCardStyle(style)
        val anim = motionToDownloadAnim(cfg.motion)
        if (vm.settings?.downloadAnim != anim) vm.setDownloadAnim(anim)
    }
}
