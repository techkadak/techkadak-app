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
        appearanceToTheme(cfg.appearance)?.let { mode ->
            if (vm.settings?.theme != mode) vm.setTheme(mode)
        }
        paletteAccent(cfg.palette)?.let { accent ->
            if (vm.settings?.accent != accent) vm.setAccent(accent)
        }
        val style = cardToStyle(cfg.card)
        if (vm.settings?.cardStyle != style) vm.setCardStyle(style)
        val anim = motionToDownloadAnim(cfg.motion)
        if (vm.settings?.downloadAnim != anim) vm.setDownloadAnim(anim)
    }
}
