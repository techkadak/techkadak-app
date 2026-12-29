package com.techkadak.app

import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.uiStudio.NavRegistry
import com.techkadak.app.ui.UiAuto
import com.techkadak.app.ui.DesignKind
import com.techkadak.app.ui.Palette
import com.techkadak.app.data.ThemeMode
import com.techkadak.app.data.UserSettings
import com.techkadak.app.data.calx.CalxThemePrefs
import com.techkadak.app.data.uiStudio.UiStudioConfig
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiThemeWiringTest {
    @Test
    fun exactlyTenProfessionalThemesResolveToDistinctRealPalettes() {
        val themes = HomeRegistry.presets
        assertEquals(10, themes.size)
        assertEquals(10, ThemeMode.entries.size)
        assertEquals(10, themes.map { it.name }.distinct().size)
        assertEquals(10, themes.map { UiAuto.themeAccent(it.name) }.distinct().size)
        assertEquals(10, themes.map { UiAuto.themeMode(it.name) }.distinct().size)
        themes.forEach { preset ->
            assertNotNull("${preset.name} must have a visible accent", UiAuto.themeAccent(preset.name))
            // Home preset ka naam ThemeMode ke naam se match kare (Settings sync ke liye)
            assertEquals(preset.name, UiAuto.themeMode(preset.name).en)
        }
    }

    @Test
    fun exactlyTenGlassNavigationBarsPersistAsKnownDistinctPresets() {
        val styles = NavRegistry.presets
        assertEquals(10, styles.size)
        assertEquals(10, styles.map { it.name }.distinct().size)
        assertTrue(styles.all { it.height in 64..104 })
        assertTrue(styles.all { it.alpha in 0.3f..0.75f })
        assertTrue(styles.any { !it.labels })
        assertTrue(styles.any { it.bubble })
        assertTrue(styles.any { it.glow })
        assertTrue(styles.any { it.centerSearch })
        assertTrue(styles.any { it.duo })
        assertTrue(styles.any { it.fullWidth })
        assertTrue(styles.any { it.selectedLabelOnly })
        assertEquals(
            setOf("pill", "bubble", "dot", "expand"),
            styles.map { it.indicator }.toSet(),
        )
        // Purana naam save ho toh default par fallback
        assertEquals(styles.first(), NavRegistry.byName("13. Dynamic Sliding Indicator"))
        assertEquals(HomeRegistry.presets.first(), HomeRegistry.byName("Bloom Paper"))
    }

    @Test
    fun brandedSelectionsChangeTheGlobalDesignLanguageNotOnlyTheAccent() {
        assertEquals(ThemeMode.APP_STORE_LIGHT, UiAuto.themeMode("App Store Light"))
        assertEquals(ThemeMode.NETFLIX_DARK, UiAuto.themeMode("Netflix Dark"))
        assertEquals(ThemeMode.PLAY_STORE_CLEAN, UiAuto.themeMode("Play Store Clean"))
        assertEquals(ThemeMode.IOS_GLASS, UiAuto.themeMode("iOS Glass"))
        assertEquals(ThemeMode.SPOTIFY_BLACK_GREEN, UiAuto.themeMode("Spotify Black-Green"))
        assertEquals(ThemeMode.YOUTUBE_DARK, UiAuto.themeMode("YouTube Dark"))
        assertEquals(ThemeMode.PRIME_VIDEO, UiAuto.themeMode("Prime Video"))
        assertEquals(ThemeMode.DISNEY_HOTSTAR, UiAuto.themeMode("Disney Hotstar"))
        assertEquals(ThemeMode.APPLE_MUSIC, UiAuto.themeMode("Apple Music"))
        assertEquals(ThemeMode.MATERIAL_YOU, UiAuto.themeMode("Material You"))
        assertEquals(DesignKind.APP_STORE, Palette.of(ThemeMode.APP_STORE_LIGHT, Color(0xFF007AFF)).design)
        assertEquals(DesignKind.NETFLIX, Palette.of(ThemeMode.NETFLIX_DARK, Color(0xFFE50914)).design)
        assertEquals(DesignKind.SPOTIFY, Palette.of(ThemeMode.SPOTIFY_BLACK_GREEN, Color(0xFF1ED760)).design)
        assertEquals(DesignKind.YOUTUBE, Palette.of(ThemeMode.YOUTUBE_DARK, Color(0xFFFF0033)).design)
        assertTrue(Palette.of(ThemeMode.APP_STORE_LIGHT, Color(0xFF007AFF)).isLight)
        assertTrue(Palette.of(ThemeMode.IOS_GLASS, Color(0xFF0A84FF)).isGlass)
        assertTrue(!Palette.of(ThemeMode.NETFLIX_DARK, Color(0xFFE50914)).isLight)
    }

    @Test
    fun newInstallDefaultsToAppStoreLightAndFrostedCapsule() {
        val defaults = UiStudioConfig()
        assertEquals("App Store Light", defaults.homePreset)
        assertEquals("1. Frosted Capsule", defaults.navPreset)
        assertEquals(ThemeMode.APP_STORE_LIGHT, UserSettings().theme)
        assertEquals(false, CalxThemePrefs().useDark)
        assertEquals(0xFFE98BB0, CalxThemePrefs().accentHex)
    }
}
