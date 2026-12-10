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

    /** Bloom palette accents are part of the global theme tokens. */
    fun themeAccent(homePreset: String): Long? = when (homePreset) {
        "Bloom Paper" -> 0xFFE98BB0
        "Botanical Journal" -> 0xFF78977F
        "Rose Editorial" -> 0xFFE65B91
        "Minimal Ivory" -> 0xFFA69F91
        "Vintage Notebook" -> 0xFF9A715B
        "Forest Journal" -> 0xFF405F4C
        else -> null
    }

    /**
     * A Home preset is a complete theme choice, not just a layout name. Map it
     * to a real app palette so backgrounds, surfaces, text contrast and accent
     * all update together. These modes are kept internal; Settings exposes the
      * curated six-theme Bloom collection instead of the legacy palette list.
     */
    fun themeMode(homePreset: String): ThemeMode = when (homePreset) {
        "Botanical Journal" -> ThemeMode.BOTANICAL_JOURNAL
        "Rose Editorial" -> ThemeMode.ROSE_EDITORIAL
        "Minimal Ivory" -> ThemeMode.MINIMAL_IVORY
        "Vintage Notebook" -> ThemeMode.VINTAGE_NOTEBOOK
        "Forest Journal" -> ThemeMode.FOREST_JOURNAL
        else -> ThemeMode.BLOOM_PAPER
    }

    /** Ensures list/grid/compact presets also change the real app-card renderer. */
    fun themeCardStyle(homePreset: String): com.techkadak.app.data.CardStyle = when (homePreset) {
        "Minimal Ivory", "Vintage Notebook" -> com.techkadak.app.data.CardStyle.LIST
        "Forest Journal" -> com.techkadak.app.data.CardStyle.GRID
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
        // The six curated journal themes are the source of truth app-wide.
        // Appearance remains available as a preview preference, not a palette override.
        val mode = themeMode(cfg.homePreset)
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
