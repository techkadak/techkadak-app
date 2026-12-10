package com.techkadak.app

import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.uiStudio.NavRegistry
import com.techkadak.app.ui.UiAuto
import com.techkadak.app.ui.DesignKind
import com.techkadak.app.ui.Palette
import com.techkadak.app.data.ThemeMode
import com.techkadak.app.data.UserSettings
import com.techkadak.app.data.uiStudio.UiStudioConfig
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiThemeWiringTest {
    @Test
    fun allGalleryThemesResolveToDistinctRealPalettes() {
        val themes = HomeRegistry.presets
        assertEquals(32, themes.size)
        assertEquals(32, themes.map { it.name }.distinct().size)
        assertEquals(32, themes.map { UiAuto.themeAccent(it.name) }.distinct().size)
        themes.forEach { preset ->
            assertNotNull("${preset.name} must have a visible accent", UiAuto.themeAccent(preset.name))
        }
    }

    @Test
    fun allNavigationChoicesPersistAsKnownDistinctPresets() {
        val styles = NavRegistry.presets
        assertEquals(32, styles.size)
        assertEquals(32, styles.map { it.name }.distinct().size)
        assertTrue(styles.all { it.height in 64..100 })
        assertTrue(styles.any { !it.labels })
        assertTrue(styles.any { it.bubble })
        assertTrue(styles.any { it.glow })
    }

    @Test
    fun brandedSelectionsChangeTheGlobalDesignLanguageNotOnlyTheAccent() {
        assertEquals(ThemeMode.SPOTIFY_GREEN, UiAuto.themeMode("09. Spotify-style"))
        assertEquals(ThemeMode.YOUTUBE_DARK, UiAuto.themeMode("10. YouTube-style"))
        assertEquals(ThemeMode.IOS_LIGHT, UiAuto.themeMode("02. Apple App Store"))
        assertEquals(DesignKind.SPOTIFY, Palette.of(ThemeMode.SPOTIFY_GREEN, Color(0xFF1DB954)).design)
        assertEquals(DesignKind.YOUTUBE, Palette.of(ThemeMode.YOUTUBE_DARK, Color(0xFFFF0033)).design)
        assertEquals(DesignKind.APP_STORE, Palette.of(ThemeMode.IOS_LIGHT, Color(0xFF007AFF)).design)
        assertEquals(DesignKind.NETFLIX, Palette.of(ThemeMode.NETFLIX_RED, Color(0xFFE50914)).design)
    }

    @Test
    fun newInstallAndLegacyDefaultUseTheMintStorefrontAndRaisedDock() {
        val defaults = UiStudioConfig()
        assertEquals("19. Mint Fresh", defaults.homePreset)
        assertEquals("2. Raised Circular Navigation", defaults.navPreset)
        assertEquals(ThemeMode.MINT_FRESH, UserSettings().theme)
        assertEquals(DesignKind.STOREFRONT, Palette.of(ThemeMode.MINT_FRESH, Color(0xFF2E9E7B)).design)
    }
}
