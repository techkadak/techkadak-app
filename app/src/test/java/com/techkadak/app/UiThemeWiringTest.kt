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
    fun allGalleryThemesResolveToDistinctRealPalettes() {
        val themes = HomeRegistry.presets
        assertEquals(6, themes.size)
        assertEquals(6, themes.map { it.name }.distinct().size)
        assertEquals(6, themes.map { UiAuto.themeAccent(it.name) }.distinct().size)
        themes.forEach { preset ->
            assertNotNull("${preset.name} must have a visible accent", UiAuto.themeAccent(preset.name))
        }
    }

    @Test
    fun allNavigationChoicesPersistAsKnownDistinctPresets() {
        val styles = NavRegistry.presets
        assertEquals(32, styles.size)
        assertEquals(32, styles.map { it.name }.distinct().size)
        assertTrue(styles.all { it.height in 64..104 })
        assertTrue(styles.any { !it.labels })
        assertTrue(styles.any { it.bubble })
        assertTrue(styles.any { it.glow })
    }

    @Test
    fun brandedSelectionsChangeTheGlobalDesignLanguageNotOnlyTheAccent() {
        val themes = HomeRegistry.presets
        assertEquals(ThemeMode.BLOOM_PAPER, UiAuto.themeMode("Bloom Paper"))
        assertEquals(ThemeMode.BOTANICAL_JOURNAL, UiAuto.themeMode("Botanical Journal"))
        assertEquals(ThemeMode.ROSE_EDITORIAL, UiAuto.themeMode("Rose Editorial"))
        assertEquals(ThemeMode.MINIMAL_IVORY, UiAuto.themeMode("Minimal Ivory"))
        assertEquals(ThemeMode.VINTAGE_NOTEBOOK, UiAuto.themeMode("Vintage Notebook"))
        assertEquals(ThemeMode.FOREST_JOURNAL, UiAuto.themeMode("Forest Journal"))
        assertEquals(6, themes.map { UiAuto.themeMode(it.name) }.distinct().size)
        assertEquals(6, ThemeMode.JOURNAL_THEMES.size)
        themes.forEach { preset ->
            val palette = Palette.of(UiAuto.themeMode(preset.name), Color(UiAuto.themeAccent(preset.name)!!.toInt()))
            assertEquals(DesignKind.EDITORIAL, palette.design)
            assertTrue(palette.isLight)
        }
        assertEquals(DesignKind.EDITORIAL, Palette.of(ThemeMode.BLOOM_PAPER, Color(0xFFE98BB0)).design)
    }

    @Test
    fun newInstallDefaultsToBloomPaperAndEditorialNavigation() {
        val defaults = UiStudioConfig()
        assertEquals("Bloom Paper", defaults.homePreset)
        assertEquals("13. Dynamic Sliding Indicator", defaults.navPreset)
        assertEquals(ThemeMode.BLOOM_PAPER, UserSettings().theme)
        assertEquals(DesignKind.EDITORIAL, Palette.of(ThemeMode.BLOOM_PAPER, Color(0xFFE98BB0)).design)
        assertEquals(false, CalxThemePrefs().useDark)
        assertEquals(0xFFE98BB0, CalxThemePrefs().accentHex)
    }
}
