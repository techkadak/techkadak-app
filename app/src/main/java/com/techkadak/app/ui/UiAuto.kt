package com.techkadak.app.ui

import com.techkadak.app.data.ThemeMode
import com.techkadak.app.data.UserSettings
import com.techkadak.app.data.uiStudio.AppearanceKind
import com.techkadak.app.data.uiStudio.CardLook
import com.techkadak.app.data.uiStudio.MotionStyle
import com.techkadak.app.data.uiStudio.PalettePreset
import com.techkadak.app.data.uiStudio.UiStudioConfig

/**
 * Central apply pipeline: translates UI Studio config into REAL app changes.
 * Uses the same VM actions as the Settings screen so the actual UI updates
 * immediately and persists via the existing DataStore-backed user settings.
 */
object UiAuto {

    fun appearanceToTheme(id: String): ThemeMode? = when (id) {
        AppearanceKind.LIGHT_MIN.id -> ThemeMode.LIGHT
        AppearanceKind.AMOLED.id -> ThemeMode.AMOLED
        AppearanceKind.FROSTED.id -> ThemeMode.LIQUID_GLASS
        AppearanceKind.NEON_FUT.id -> ThemeMode.NEON_GLOW
        AppearanceKind.CYBER_TECH.id -> ThemeMode.CYBERPUNK
        AppearanceKind.HOLO.id -> ThemeMode.AURORA_GRADIENT
        AppearanceKind.MONO.id -> ThemeMode.MONOCHROME
        AppearanceKind.METALLIC.id -> ThemeMode.CARBON_FIBER
        AppearanceKind.DARK_CINE.id -> ThemeMode.DARK
        AppearanceKind.PASTEL.id -> ThemeMode.ROSE_PASTEL
        AppearanceKind.AURORA.id -> ThemeMode.AURORA_GRADIENT
        AppearanceKind.LIQUID.id -> ThemeMode.LIQUID_GLASS
        AppearanceKind.MATERIAL_DYN.id -> ThemeMode.DARK
        AppearanceKind.SOFT_SHADOW.id -> ThemeMode.DARK
        else -> null
    }

    fun paletteAccent(id: String): Long? =
        PalettePreset.entries.firstOrNull { it.id == id }?.accent

    /** Each full-UI theme brings its own accent so applying is visibly different. */
    fun themeAccent(homePreset: String): Long? = when {
        homePreset.contains("Aurora Flow") -> 0xFF58E6C5L
        homePreset.contains("Midnight Studio") -> 0xFF8B7CFFL
        homePreset.contains("Nordic Calm") -> 0xFF6E9FC5L
        homePreset.contains("Sunset Boulevard") -> 0xFFFF7959L
        homePreset.contains("Ocean Depths") -> 0xFF20C8D8L
        homePreset.contains("Forest Canopy") -> 0xFF53AD73L
        homePreset.contains("Sakura Bloom") -> 0xFFFF79AA
        homePreset.contains("Retro Terminal") -> 0xFF5CFF79
        homePreset.contains("Warm Espresso") -> 0xFFC58B58
        homePreset.contains("Arctic Glass") -> 0xFF84D9F2
        homePreset.contains("Pixel Arcade") -> 0xFFFFD52A
        homePreset.contains("Terracotta Paper") -> 0xFFB9674E
        homePreset.contains("Play Store") -> 0xFF1A73E8L
        homePreset.contains("App Store") -> 0xFF0A84FFL
        homePreset.contains("Samsung") -> 0xFF2D6CDFL
        homePreset.contains("Xiaomi") -> 0xFFFF6D00L
        homePreset.contains("F-Droid") -> 0xFF3D9C3D
        homePreset.contains("Microsoft") -> 0xFF0078D4L
        homePreset.contains("Amazon") -> 0xFFFF9900L
        homePreset.contains("Netflix") -> 0xFFE50914L
        homePreset.contains("Spotify") -> 0xFF1DB954L
        homePreset.contains("YouTube") -> 0xFFFF0033L
        homePreset.contains("Liquid Glass") -> 0xFF00CBA5L
        homePreset.contains("Neon") -> 0xFFFF2BD6L
        homePreset.contains("AMOLED") -> 0xFFA3A3A3L
        homePreset.contains("Holographic") -> 0xFFA66BFFL
        homePreset.contains("Gaming") -> 0xFFFFD400L
        homePreset.contains("Light Minimal") -> 0xFF111111L
        homePreset.contains("Pastel") -> 0xFFFFB7C5L
        homePreset.contains("Paper") -> 0xFF8B4513L
        homePreset.contains("Mint") -> 0xFF2E9E7BL
        homePreset.contains("Lavender") -> 0xFFB8A6FFL
        else -> null
    }

    /**
     * A Home preset is a complete theme choice, not just a layout name. Map it
     * to a real app palette so backgrounds, surfaces, text contrast and accent
     * all update together. These modes are kept internal; Settings exposes the
      * curated 32-theme gallery instead of the legacy palette list.
     */
    fun themeMode(homePreset: String): ThemeMode = when {
        homePreset.contains("Aurora Flow") -> ThemeMode.AURORA_GRADIENT
        homePreset.contains("Midnight Studio") -> ThemeMode.TOKYO_NIGHT
        homePreset.contains("Nordic Calm") -> ThemeMode.NORD_DARK
        homePreset.contains("Sunset Boulevard") -> ThemeMode.SUNSET_GRADIENT
        homePreset.contains("Ocean Depths") -> ThemeMode.OCEAN_BLUE
        homePreset.contains("Forest Canopy") -> ThemeMode.FOREST_GREEN
        homePreset.contains("Sakura Bloom") -> ThemeMode.SAKURA_PINK
        homePreset.contains("Retro Terminal") -> ThemeMode.RETRO_TERMINAL
        homePreset.contains("Warm Espresso") -> ThemeMode.COFFEE_BROWN
        homePreset.contains("Arctic Glass") -> ThemeMode.ARCTIC_FROST
        homePreset.contains("Pixel Arcade") -> ThemeMode.RETRO_ARCADE
        homePreset.contains("Terracotta Paper") -> ThemeMode.PAPER_CUT
        homePreset.contains("Google Play") -> ThemeMode.OCEAN_BLUE
        homePreset.contains("Apple App Store") -> ThemeMode.IOS_LIGHT
        homePreset.contains("Samsung") -> ThemeMode.NOTHING_OS
        homePreset.contains("Xiaomi") -> ThemeMode.SUNSET_GRADIENT
        homePreset.contains("F-Droid") -> ThemeMode.FOREST_GREEN
        homePreset.contains("Microsoft") -> ThemeMode.WINDOWS_11
        homePreset.contains("Amazon") -> ThemeMode.GOLD_RUSH
        homePreset.contains("Netflix") -> ThemeMode.NETFLIX_RED
        homePreset.contains("Spotify") -> ThemeMode.SPOTIFY_GREEN
        homePreset.contains("YouTube") -> ThemeMode.YOUTUBE_DARK
        homePreset.contains("Liquid Glass") -> ThemeMode.LIQUID_GLASS
        homePreset.contains("Neon") -> ThemeMode.CYBERPUNK
        homePreset.contains("AMOLED") -> ThemeMode.AMOLED
        homePreset.contains("Holographic") -> ThemeMode.AURORA_GRADIENT
        homePreset.contains("Gaming") -> ThemeMode.RETRO_ARCADE
        homePreset.contains("Light Minimal") -> ThemeMode.LIGHT
        homePreset.contains("Pastel") -> ThemeMode.CANDY_POP
        homePreset.contains("Paper") -> ThemeMode.PAPER_INK
        homePreset.contains("Mint") -> ThemeMode.MINT_FRESH
        homePreset.contains("Lavender") -> ThemeMode.LAVENDER_DREAM
        else -> ThemeMode.AMOLED
    }

    /** Ensures list/grid/compact presets also change the real app-card renderer. */
    fun themeCardStyle(homePreset: String): com.techkadak.app.data.CardStyle = when {
        homePreset.contains("F-Droid") ||
            homePreset.contains("Microsoft") ||
            homePreset.contains("YouTube") -> com.techkadak.app.data.CardStyle.LIST
        homePreset.contains("Google Play") ||
            homePreset.contains("Xiaomi") ||
            homePreset.contains("Gaming") -> com.techkadak.app.data.CardStyle.GRID
        else -> com.techkadak.app.data.CardStyle.COMPACT
    }

    fun cardToStyle(id: String): com.techkadak.app.data.CardStyle = when (id) {
        CardLook.SHARP.id -> com.techkadak.app.data.CardStyle.LIST
        CardLook.GLASS.id, CardLook.FLOATING.id, CardLook.GRADIENT.id -> com.techkadak.app.data.CardStyle.COMPACT
        else -> com.techkadak.app.data.CardStyle.GRID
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

    /** Applies appearance/colors/cards to the real app using the ViewModel's setters. */
    fun apply(vm: MainViewModel, cfg: UiStudioConfig) {
        // Apply the selected full theme last, so a stale legacy Appearance
        // value cannot silently override the selected gallery preset.
        val mode = appearanceToTheme(cfg.appearance) ?: themeMode(cfg.homePreset)
        if (vm.settings?.theme != mode) vm.setTheme(mode)
        // A manually chosen palette/card in the optional studio remains
        // respected; the curated gallery supplies defaults when untouched.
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
